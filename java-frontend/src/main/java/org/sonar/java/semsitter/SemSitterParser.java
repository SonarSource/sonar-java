/*
 * SonarQube Java
 * Copyright (C) SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * You can redistribute and/or modify this program under the terms of
 * the Sonar Source-Available License Version 1, as published by SonarSource Sàrl.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the Sonar Source-Available License for more details.
 *
 * You should have received a copy of the Sonar Source-Available License
 * along with this program; if not, see https://sonarsource.com/license/ssal/
 */
package org.sonar.java.semsitter;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.sonar.sslr.api.RecognitionException;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sonar.api.SonarRuntime;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.config.Configuration;
import org.sonar.java.AnalysisProgress;
import org.sonar.java.ExecutionTimeReport;
import org.sonar.java.model.JParseResult;
import org.sonar.java.model.JParser;
import org.sonar.java.model.JParserFactory;
import org.sonar.java.semsitter.converter.SemSitterAstConverter;
import org.sonar.plugins.java.api.JavaVersion;
import org.sonarsource.semsitter.wire.Document;

/**
 * The {@link JParser} backed by a SemSitter server. One server serves one call of {@link #parse}: it is started on the
 * common directory of the files, scans them all, and answers one document per file, which the {@link DocumentConverter}
 * turns into the tree the checks run on. This frontend never hands files to another one: a server that cannot start
 * fails the analysis, and a file the converter does not support yet is reported as a parse error.
 */
public final class SemSitterParser implements JParser {

  /** Starts a server on a project root. */
  @FunctionalInterface
  public interface Launcher {
    SemSitterApi start(Path projectRoot) throws IOException;
  }

  public static final String EXECUTABLE_PROPERTY = "sonar.java.semsitter.executable";
  public static final String EXECUTABLE_ENVIRONMENT = "SEMSITTER_ANALYZER";

  private static final Logger LOG = LoggerFactory.getLogger(SemSitterParser.class);

  static final int FILES_AHEAD = 64;

  public static JParserFactory factory(Configuration configuration) {
    return factory(configuration, System::getenv, SemSitterAstConverter::convert);
  }

  /** The factory of the SemSitter frontend when the analysis uses it: the flag is on, or a {@link BundledServer} is expected. */
  public static Optional<JParserFactory> factoryFor(Configuration configuration, SonarRuntime runtime) {
    if (SemSitterFlag.isEnabled(configuration) || BundledServer.isExpected(runtime)) {
      return Optional.of(factory(configuration, runtime));
    }
    return Optional.empty();
  }

  /** Like {@link #factory(Configuration)}, and falls back to the {@link BundledServer} where one is expected. */
  public static JParserFactory factory(Configuration configuration, SonarRuntime runtime) {
    return factory(configuration, System::getenv, SemSitterAstConverter::convert, BundledServer::extract, runtime);
  }

  static JParserFactory factory(Configuration configuration, UnaryOperator<String> environment, DocumentConverter converter) {
    return factory(configuration, environment, converter, bundledRuntime -> Optional.empty(), null);
  }

  static JParserFactory factory(Configuration configuration, UnaryOperator<String> environment, DocumentConverter converter,
    Function<SonarRuntime, Optional<Path>> bundledServer, @Nullable SonarRuntime runtime) {
    String path = configuration.get(EXECUTABLE_PROPERTY)
      .filter(value -> !value.isBlank())
      .or(() -> Optional.ofNullable(environment.apply(EXECUTABLE_ENVIRONMENT)).filter(value -> !value.isBlank()))
      .or(() -> runtime == null ? Optional.empty() : bundledServer.apply(runtime).map(Path::toString))
      .orElseThrow(() -> new IllegalStateException(
        "The SemSitter frontend is turned on by " + SemSitterFlag.ENABLED_PROPERTY + " but no SemSitter executable is known: set "
          + EXECUTABLE_PROPERTY + " or the environment variable " + EXECUTABLE_ENVIRONMENT));
    Path executable = Path.of(path);
    LOG.info("The Java analyzer will use the SemSitter frontend with the server {}.", path);
    return (mode, javaVersion, classpath, ignoreUnnamedModule, useJdkRelease) ->
      new SemSitterParser(mode, javaVersion, classpath, root -> SemSitterClient.start(executable, root), converter)
        .withJdkRelease(useJdkRelease);
  }

  private final Mode mode;
  private final JavaVersion javaVersion;
  private final List<File> classpath;
  private final Launcher launcher;
  private final DocumentConverter converter;
  private final Path javaHome;
  private boolean useRelease = true;

  public SemSitterParser(Mode mode, JavaVersion javaVersion, List<File> classpath, Launcher launcher, DocumentConverter converter) {
    this(mode, javaVersion, classpath, launcher, converter, Path.of(System.getProperty("java.home")));
  }

  SemSitterParser(Mode mode, JavaVersion javaVersion, List<File> classpath, Launcher launcher, DocumentConverter converter, Path javaHome) {
    this.mode = mode;
    this.javaVersion = javaVersion;
    this.classpath = classpath;
    this.launcher = launcher;
    this.converter = converter;
    this.javaHome = javaHome;
  }

  /** Whether a language level older than the JDK sees the API of that release only. */
  public SemSitterParser withJdkRelease(boolean enabled) {
    this.useRelease = enabled;
    return this;
  }

  @Override
  public void parse(Iterable<InputFile> inputFiles, BooleanSupplier isCanceled, AnalysisProgress analysisProgress, BiConsumer<InputFile, JParseResult> action) {
    List<InputFile> files = new ArrayList<>();
    inputFiles.forEach(files::add);
    if (files.isEmpty()) {
      return;
    }
    Path root = ProjectRoot.commonAncestor(files.stream().map(InputFile::path).toList())
      .orElseThrow(() -> new IllegalStateException("The files share no directory to start the SemSitter server on."));
    scan(open(root, files), files, isCanceled, analysisProgress, action);
  }

  private void scan(Session session, List<InputFile> files, BooleanSupplier isCanceled, AnalysisProgress analysisProgress,
    BiConsumer<InputFile, JParseResult> action) {
    ExecutionTimeReport executionTimeReport = new ExecutionTimeReport();
    ParseProgress progress = ParseProgress.start(mode, files, analysisProgress);
    boolean completed = false;
    try (session) {
      for (InputFile file : files) {
        if (isCanceled.getAsBoolean()) {
          if (mode == Mode.BATCH) {
            throw new CancellationException("Analysis cancelled");
          }
          return;
        }
        executionTimeReport.start(file);
        action.accept(file, convert(session, file));
        executionTimeReport.end();
        progress.nextFile();
      }
      completed = true;
    } finally {
      progress.end(completed);
      if (mode == Mode.BATCH) {
        executionTimeReport.reportAsBatch();
      } else {
        executionTimeReport.report();
      }
    }
  }

  private static JParseResult convert(Session session, InputFile file) {
    try {
      return session.parse(file);
    } catch (UnsupportedConstructException unsupported) {
      return JParseResult.failure(new RecognitionException(0, unsupported.getMessage(), unsupported));
    }
  }

  private Session open(Path root, List<InputFile> files) {
    SemSitterApi api = null;
    try {
      api = launcher.start(root);
      api.setSettings(SemSitterSettings.of(javaVersion, classpath, javaHome, useRelease));
      api.fullGen(files.stream().map(file -> ProjectRoot.relative(root, file.path())).toList());
      return new Session(api, root, javaVersion.isNotSet() ? Integer.MAX_VALUE : javaVersion.asInt(), classpath.isEmpty(), converter);
    } catch (IOException | RuntimeException e) {
      if (api != null) {
        api.close();
      }
      throw new IllegalStateException("The SemSitter server could not start: " + e.getMessage(), e);
    }
  }

  /** The open server and what parsing one file against it needs. */
  private static final class Session implements AutoCloseable, DocumentConverter.ServerLoaders {
    private final SemSitterApi api;
    private final Path root;
    private final int javaVersion;
    private final boolean noLibraries;
    private final DocumentConverter converter;
    private final SessionTypes types;
    private boolean open = true;

    private Session(SemSitterApi api, Path root, int javaVersion, boolean noLibraries, DocumentConverter converter) {
      this.api = api;
      this.root = root;
      this.javaVersion = javaVersion;
      this.noLibraries = noLibraries;
      this.converter = converter;
      this.types = new SessionTypes(this::serverTypes);
    }

    private JParseResult parse(InputFile file) {
      if (!file.filename().endsWith(".java")) {
        return JParseResult.failure(new RecognitionException(1, "Parse error: unsupported file suffix for " + file.filename()));
      }
      try {
        Document document = api.getFile(ProjectRoot.relative(root, file.path()), FILES_AHEAD);
        return converter.convert(document, this, noLibraries, javaVersion);
      } catch (UnsupportedConstructException unsupported) {
        throw unsupported;
      } catch (RecognitionException syntaxError) {
        return JParseResult.failure(syntaxError);
      } catch (IOException | RuntimeException failure) {
        LOG.error("SemSitter: unable to parse file {}", file, failure);
        return JParseResult.failure(new RecognitionException(-1, "SemSitter: unable to parse file.", failure));
      }
    }

    @Nullable
    @Override
    public JsonObject types(Set<String> names) {
      if (!open) {
        return null;
      }
      return types.get(names);
    }

    private JsonObject serverTypes(Set<String> names) {
      try {
        JsonReader reader = new JsonReader(new InputStreamReader(new ByteArrayInputStream(api.getTypes(names)), StandardCharsets.UTF_8));
        reader.setNestingLimit(Integer.MAX_VALUE);
        return JsonParser.parseReader(reader).getAsJsonObject();
      } catch (IOException failure) {
        throw new UncheckedIOException(failure);
      }
    }

    @Nullable
    @Override
    public Boolean hasPackage(String name) {
      if (!open) {
        return null;
      }
      try {
        return api.hasPackage(List.of(name)).get(name);
      } catch (IOException failure) {
        throw new UncheckedIOException(failure);
      }
    }

    @Override
    public void close() {
      open = false;
      api.close();
    }
  }
}
