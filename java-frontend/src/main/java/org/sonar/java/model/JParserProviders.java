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
import java.util.ServiceLoader;
import java.util.stream.Collectors;
import org.sonar.api.config.Configuration;
import org.sonar.plugins.java.api.JavaVersion;

/**
 * Chooses the frontend that parses the files: the one enabled {@link JParserProvider}, or the default provider when
 * none is enabled. Several enabled providers fail the analysis, since the discovery order is not a priority. The
 * frontends are independent: a provider that fails to load, to configure or to create its parser fails the analysis
 * instead of handing the files to another frontend.
 */
public final class JParserProviders {

  private static List<JParserProvider> configured;

  private JParserProviders() {
  }

  /** Loads and configures fresh providers for the current analysis. Nothing is loaded where no analysis configures them. */
  public static void configure(Configuration configuration) {
    List<JParserProvider> discovered = discover();
    discovered.forEach(provider -> provider.configure(configuration));
    configured = discovered;
  }

  static void reset() {
    configured = null;
  }

  private static List<JParserProvider> discover() {
    return ServiceLoader.load(JParserProvider.class, JParserProviders.class.getClassLoader())
      .stream().map(ServiceLoader.Provider::get).toList();
  }

  static JParser create(JParser.Mode mode, JavaVersion javaVersion, List<File> classpath, boolean shouldIgnoreUnnamedModuleForSplitPackage,
    boolean shouldUseJdkReleaseOption) {
    if (configured == null) {
      return selectDefault(discover()).create(mode, javaVersion, classpath, shouldIgnoreUnnamedModuleForSplitPackage, shouldUseJdkReleaseOption);
    }
    return create(configured, mode, javaVersion, classpath, shouldIgnoreUnnamedModuleForSplitPackage, shouldUseJdkReleaseOption);
  }

  private static JParser create(List<JParserProvider> providers, JParser.Mode mode, JavaVersion javaVersion, List<File> classpath,
    boolean shouldIgnoreUnnamedModuleForSplitPackage, boolean shouldUseJdkReleaseOption) {
    List<JParserProvider> enabled = providers.stream()
      .filter(provider -> !provider.isDefault())
      .filter(JParserProvider::isEnabled)
      .toList();
    if (enabled.size() > 1) {
      String names = enabled.stream().map(provider -> provider.getClass().getName()).collect(Collectors.joining(", "));
      throw new IllegalStateException("Several parser providers are enabled but at most one is allowed: " + names);
    }
    JParserProvider chosen = enabled.isEmpty() ? selectDefault(providers) : enabled.getFirst();
    return chosen.create(mode, javaVersion, classpath, shouldIgnoreUnnamedModuleForSplitPackage, shouldUseJdkReleaseOption);
  }

  static JParserProvider selectDefault(List<JParserProvider> providers) {
    List<JParserProvider> defaults = providers.stream().filter(JParserProvider::isDefault).toList();
    if (defaults.isEmpty()) {
      throw new IllegalStateException("No default parser provider is available.");
    }
    if (defaults.size() > 1) {
      String names = defaults.stream().map(provider -> provider.getClass().getName()).collect(Collectors.joining(", "));
      throw new IllegalStateException("Several default parser providers are registered: " + names);
    }
    return defaults.getFirst();
  }
}
