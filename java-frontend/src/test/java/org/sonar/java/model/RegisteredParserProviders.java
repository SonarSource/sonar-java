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
package org.sonar.java.model;

import java.io.File;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.config.Configuration;
import org.sonar.java.AnalysisProgress;
import org.sonar.plugins.java.api.JavaVersion;

/**
 * Parser providers registered through {@code META-INF/services} for the tests of {@link JParserProviders}. A provider is
 * driven by the configuration: {@code <name>.enabled} turns it on and {@code <name>.fail} set to {@code configure},
 * {@code enabled} or {@code create} makes that step throw.
 */
public final class RegisteredParserProviders {

  static final AtomicInteger OPTIONAL_PROVIDER_INSTANTIATIONS = new AtomicInteger();

  private RegisteredParserProviders() {
  }

  public static final class Alpha extends Registered {
    public Alpha() {
      super("alpha");
    }
  }

  public static final class Beta extends Registered {
    public Beta() {
      super("beta");
    }
  }

  public static final class Default implements DefaultJParserProvider {
    @Override
    public JParser create(JParser.Mode mode, JavaVersion javaVersion, List<File> classpath, boolean shouldIgnoreUnnamedModuleForSplitPackage,
      boolean shouldUseJdkReleaseOption) {
      return new CreatedParser("default", mode, javaVersion, classpath, shouldIgnoreUnnamedModuleForSplitPackage);
    }
  }

  public record CreatedParser(String provider, JParser.Mode mode, JavaVersion javaVersion, List<File> classpath, boolean ignoreUnnamedModule) implements JParser {
    @Override
    public void parse(Iterable<InputFile> inputFiles, BooleanSupplier isCanceled, AnalysisProgress analysisProgress, BiConsumer<InputFile, JParseResult> action) {
      throw new UnsupportedOperationException();
    }
  }

  abstract static class Registered implements JParserProvider {
    private final String name;
    private boolean enabled;
    private String failure = "";

    Registered(String name) {
      OPTIONAL_PROVIDER_INSTANTIATIONS.incrementAndGet();
      this.name = name;
    }

    @Override
    public void configure(Configuration configuration) {
      enabled = configuration.getBoolean(name + ".enabled").orElse(false);
      failure = configuration.get(name + ".fail").orElse("");
      failAt("configure");
    }

    @Override
    public boolean isEnabled() {
      failAt("enabled");
      return enabled;
    }

    @Override
    public JParser create(JParser.Mode mode, JavaVersion javaVersion, List<File> classpath, boolean shouldIgnoreUnnamedModuleForSplitPackage,
      boolean shouldUseJdkReleaseOption) {
      failAt("create");
      return new CreatedParser(name, mode, javaVersion, classpath, shouldIgnoreUnnamedModuleForSplitPackage);
    }

    private void failAt(String step) {
      if (step.equals(failure)) {
        throw new IllegalStateException(name + " fails at " + step);
      }
    }
  }
}
