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
package com.sonar.it.java.scanner;

import com.sonar.it.java.suite.TestUtils;
import com.sonar.orchestrator.locator.FileLocation;
import com.sonarsource.scanner.integrationtester.dsl.ActiveRule;
import com.sonarsource.scanner.integrationtester.dsl.EngineVersion;
import com.sonarsource.scanner.integrationtester.dsl.ScannerInput;
import com.sonarsource.scanner.integrationtester.dsl.ScannerOutputReader;
import com.sonarsource.scanner.integrationtester.dsl.ScannerResult;
import com.sonarsource.scanner.integrationtester.dsl.SonarProjectContext;
import com.sonarsource.scanner.integrationtester.dsl.SonarServerContext;
import com.sonarsource.scanner.integrationtester.runner.ScannerRunner;
import com.sonarsource.scanner.integrationtester.runner.ScannerRunnerConfig;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.sonar.java.test.classpath.TestClasspathUtils;

/**
 * Analyzes a project of {@code its/plugin/projects} with the scanner engine and the sonar-java plugin, without any SonarQube server.
 * As for the Maven scanner, {@code src/main/java} and {@code src/test/java} are the default source and test directories when they exist.
 */
final class JavaAnalysis {

  private static final FileLocation JAVA_PLUGIN_LOCATION = FileLocation.of(TestClasspathUtils.findModuleJarPath("../../../sonar-java-plugin").toFile());
  private static final ScannerRunnerConfig RUNNER_CONFIG = ScannerRunnerConfig.builder().withLogsPrintedToStdOut(false).build();
  private static final String DEFAULT_JAVA_SUFFIXES = ".java,.jav";

  private final String projectName;
  private final Path tempDir;
  private final List<ActiveRule> rules = new ArrayList<>();
  private final List<File> customRulesPlugins = new ArrayList<>();
  private final Map<String, String[]> extraLanguages = new LinkedHashMap<>();
  private final Map<String, String> properties = new LinkedHashMap<>();
  private String projectKey;
  private List<String> modules = List.of();
  private boolean mavenOutputs;

  private JavaAnalysis(String projectName, Path tempDir) {
    this.projectName = projectName;
    this.projectKey = projectName;
    this.tempDir = tempDir;
  }

  static JavaAnalysis of(String projectName, Path tempDir) {
    return new JavaAnalysis(projectName, tempDir);
  }

  JavaAnalysis withRules(String... ruleKeys) {
    for (String ruleKey : ruleKeys) {
      withRule(ruleKey, Map.of());
    }
    return this;
  }

  /**
   * The scanner requires at least one active rule, even when the test only reads measures.
   */
  JavaAnalysis withAnyRule() {
    return withRules("S1481");
  }

  JavaAnalysis withRule(String ruleKey, Map<String, String> parameters) {
    return withRule("java", ruleKey, parameters);
  }

  JavaAnalysis withRule(String repositoryKey, String ruleKey, Map<String, String> parameters) {
    ActiveRule.Builder rule = ActiveRule.builder()
      .withKey(repositoryKey, ruleKey)
      .withName(ruleKey)
      .withLanguageKey("java")
      .withSeverity(ActiveRule.Severity.MAJOR);
    parameters.forEach(rule::withParameter);
    rules.add(rule.build());
    return this;
  }

  JavaAnalysis withCustomRulesPlugin(File pluginJar) {
    customRulesPlugins.add(pluginJar);
    return this;
  }

  JavaAnalysis withLanguage(String key, String name, String suffixes) {
    extraLanguages.put(key, new String[] {name, suffixes});
    return this;
  }

  JavaAnalysis withProperty(String key, String value) {
    properties.put(key, value);
    return this;
  }

  JavaAnalysis withProjectKey(String key) {
    this.projectKey = key;
    return this;
  }

  /**
   * Uses the classes and the classpath built by {@link MavenProjectBuild#compile(String)}, as the Maven scanner does.
   */
  JavaAnalysis withMavenOutputs() {
    this.mavenOutputs = true;
    return this;
  }

  /**
   * Analyzes the given sub-directories of the project as modules, each with its own Maven outputs.
   */
  JavaAnalysis withModules(String... moduleNames) {
    this.modules = List.of(moduleNames);
    return this.withMavenOutputs();
  }

  /**
   * Runs the analysis and returns its result, whether the scanner succeeded or not.
   */
  ScannerResult run() {
    Path projectDir = TestUtils.projectDir(projectName).toPath();
    ScannerInput input = ScannerInput.create(projectKey, projectDir)
      .withWorkDir(createWorkDir())
      .withScmDisabled()
      .withScannerProperties(effectiveProperties(projectDir))
      .build();

    SonarServerContext.Builder server = SonarServerContext.builder()
      .withProduct(SonarServerContext.Product.SERVER)
      .withServerEdition(SonarServerContext.ServerEdition.ENTERPRISE)
      .withEngineVersion(engineVersion())
      .withLanguage("java", "Java", "sonar.java.file.suffixes", DEFAULT_JAVA_SUFFIXES)
      .withPlugin(JAVA_PLUGIN_LOCATION)
      .withProjectContext(SonarProjectContext.builder().withActiveRules(rules).build());
    extraLanguages.forEach((key, language) -> server.withLanguage(key, language[0], language[1]));
    customRulesPlugins.forEach(jar -> server.withPlugin(jar.getName(), FileLocation.of(jar), "java"));
    return ScannerRunner.run(server.build(), input, RUNNER_CONFIG);
  }

  ScannerOutputReader runSuccessfully() {
    ScannerResult result = run();
    if (result.exitCode() != 0) {
      throw new AssertionError("Analysis of " + projectName + " failed with exit code " + result.exitCode() + ":\n" + result.logOutput());
    }
    return result.scannerOutputReader();
  }

  private static EngineVersion.Version engineVersion() {
    return "DEV".equals(System.getProperty("sonar.runtimeVersion")) ? EngineVersion.latestMasterBuild() : EngineVersion.latestRelease();
  }

  private Map<String, String> effectiveProperties(Path projectDir) {
    Map<String, String> effective = new LinkedHashMap<>();
    if (modules.isEmpty()) {
      configureModule(effective, "", projectDir);
    } else {
      effective.put("sonar.modules", String.join(",", modules));
      modules.forEach(module -> configureModule(effective, module + ".", projectDir.resolve(module)));
    }
    effective.putAll(properties);
    return effective;
  }

  private void configureModule(Map<String, String> effective, String prefix, Path moduleDir) {
    putIfDirectoryExists(effective, prefix + "sonar.sources", moduleDir, "src/main/java");
    putIfDirectoryExists(effective, prefix + "sonar.tests", moduleDir, "src/test/java");
    if (mavenOutputs) {
      putIfDirectoryExists(effective, prefix + "sonar.java.binaries", moduleDir, "target/classes");
      putIfDirectoryExists(effective, prefix + "sonar.java.test.binaries", moduleDir, "target/test-classes");
      String libraries = mavenLibraries(moduleDir);
      effective.put(prefix + "sonar.java.libraries", libraries);
      effective.put(prefix + "sonar.java.test.libraries", libraries);
    }
  }

  private static void putIfDirectoryExists(Map<String, String> effective, String property, Path moduleDir, String directory) {
    if (Files.isDirectory(moduleDir.resolve(directory))) {
      effective.put(property, directory);
    }
  }

  private static String mavenLibraries(Path moduleDir) {
    try {
      String classpath = Files.readString(moduleDir.resolve(MavenProjectBuild.CLASSPATH_FILE)).trim();
      return String.join(",", Arrays.asList(classpath.split(File.pathSeparator)));
    } catch (IOException e) {
      throw new UncheckedIOException("Missing the Maven classpath of " + moduleDir + ": was MavenProjectBuild.compile called?", e);
    }
  }

  private Path createWorkDir() {
    try {
      return Files.createTempDirectory(tempDir, "scanner-work");
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to create the scanner work directory", e);
    }
  }
}
