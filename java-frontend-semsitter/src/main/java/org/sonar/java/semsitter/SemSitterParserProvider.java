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

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sonar.api.SonarRuntime;
import org.sonar.api.config.Configuration;
import org.sonar.java.model.JParser;
import org.sonar.java.model.JParserProvider;
import org.sonar.plugins.java.api.JavaVersion;

/**
 * Offers the SemSitter frontend when {@link SemSitterFlag} is on, that is when SonarQube Cloud sent
 * {@value SemSitterFlag#ENABLED_PROPERTY}, or when the analysis runs where a {@link BundledServer} is expected: the
 * performance validation and SonarQube Cloud, where the frontend is always on. An analysis that asks for the SemSitter frontend
 * gets it or fails: it fails when no SemSitter executable is known, and never falls back to another frontend. So does
 * {@value SemSitterFullSources#PROPERTY} when the frontend is not in use. Once chosen, the SemSitter frontend never hands files
 * to another frontend.
 */
public final class SemSitterParserProvider implements JParserProvider {

  public static final String EXECUTABLE_PROPERTY = "sonar.java.semsitter.executable";
  public static final String EXECUTABLE_ENVIRONMENT = "SEMSITTER_ANALYZER";

  private static final Logger LOG = LoggerFactory.getLogger(SemSitterParserProvider.class);

  private final UnaryOperator<String> environment;
  private final DocumentTranslator translator;
  private final Function<SonarRuntime, Optional<Path>> bundledServer;
  private volatile boolean enabled;
  private final AtomicReference<List<String>> fullSources = new AtomicReference<>(List.of());
  private final AtomicReference<Path> executable = new AtomicReference<>();

  public SemSitterParserProvider() {
    this(System::getenv, SemSitterTranslator::translate, BundledServer::extract);
  }

  SemSitterParserProvider(UnaryOperator<String> environment, DocumentTranslator translator, Function<SonarRuntime, Optional<Path>> bundledServer) {
    this.environment = environment;
    this.translator = translator;
    this.bundledServer = bundledServer;
  }

  @Override
  public void configure(Configuration configuration) {
    start(configuration, null);
  }

  @Override
  public void configure(Configuration configuration, SonarRuntime runtime) {
    start(configuration, runtime);
  }

  /** A configured executable is used as is. The bundled server is the one of a runtime where it is expected, and is used even if the flag is off. */
  private void start(Configuration configuration, @Nullable SonarRuntime runtime) {
    enabled = false;
    executable.set(null);
    fullSources.set(List.of());
    List<String> entries = SemSitterFullSources.entries(configuration);
    Optional<Path> configured = configuredExecutable(configuration).map(Path::of);
    Optional<Path> bundled = configured.isPresent() || runtime == null ? Optional.empty() : bundledServer.apply(runtime);
    if (bundled.isEmpty() && !SemSitterFlag.isEnabled(configuration)) {
      rejectFullSources(entries);
      return;
    }
    Path server = configured.or(() -> bundled).orElseThrow(() -> new IllegalStateException(
      "The SemSitter frontend is turned on by " + SemSitterFlag.ENABLED_PROPERTY + " but no SemSitter executable is known: set "
        + EXECUTABLE_PROPERTY + " or the environment variable " + EXECUTABLE_ENVIRONMENT));
    executable.set(server);
    fullSources.set(entries);
    enabled = true;
    LOG.info("The Java analyzer will use the SemSitter frontend with the {} server {}.", bundled.isPresent() ? "bundled" : "configured", server);
  }

  List<String> fullSources() {
    return fullSources.get();
  }

  private static void rejectFullSources(List<String> entries) {
    if (!entries.isEmpty()) {
      throw new IllegalStateException(SemSitterFullSources.PROPERTY + " is set but the SemSitter frontend is not in use: only the SemSitter frontend "
        + "can build its graph from sources other than the analyzed files.");
    }
  }

  /** The non-blank {@value #EXECUTABLE_PROPERTY}, or else the non-blank environment variable {@value #EXECUTABLE_ENVIRONMENT}. */
  private Optional<String> configuredExecutable(Configuration configuration) {
    Optional<String> fromVariable = Optional.ofNullable(environment.apply(EXECUTABLE_ENVIRONMENT)).filter(value -> !value.isBlank());
    return configuration.get(EXECUTABLE_PROPERTY).filter(value -> !value.isBlank()).or(() -> fromVariable);
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }

  @Override
  public JParser create(JParser.Mode mode, JavaVersion javaVersion, List<File> classpath, boolean shouldIgnoreUnnamedModuleForSplitPackage,
    boolean shouldUseJdkReleaseOption) {
    Path server = executable.get();
    return new SemSitterParser(mode, javaVersion, classpath, root -> SemSitterClient.start(server, root), translator, fullSources.get())
      .withJdkRelease(shouldUseJdkReleaseOption);
  }
}
