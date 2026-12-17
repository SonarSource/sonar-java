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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.sonar.java.test.classpath.TestClasspathUtils;

/**
 * Analyzes a project of {@code its/plugin/projects} with the scanner engine and the sonar-java plugin, without any SonarQube server.
 * As for the Maven scanner, {@code src/main/java} and {@code src/test/java} are the default source and test directories when they exist.
 */
final class JavaAnalysis {

  private static final FileLocation JAVA_PLUGIN_LOCATION = FileLocation.of(TestClasspathUtils.findModuleJarPath("../../../sonar-java-plugin").toFile());
  private static final ScannerRunnerConfig RUNNER_CONFIG = ScannerRunnerConfig.builder().withLogsPrintedToStdOut(false).build();

  private final String projectName;
  private final Path tempDir;
  private final List<ActiveRule> rules = new ArrayList<>();
  private final List<File> customRulesPlugins = new ArrayList<>();
  private final Map<String, String> properties = new LinkedHashMap<>();

  private JavaAnalysis(String projectName, Path tempDir) {
    this.projectName = projectName;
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

  JavaAnalysis withProperty(String key, String value) {
    properties.put(key, value);
    return this;
  }

  /**
   * Runs the analysis and returns its result, whether the scanner succeeded or not.
   */
  ScannerResult run() {
    Path projectDir = TestUtils.projectDir(projectName).toPath();
    ScannerInput.Builder input = ScannerInput.create(projectName, projectDir)
      .withWorkDir(createWorkDir())
      .withScmDisabled()
      .withScannerProperties(properties);
    defaultDirectory(projectDir, "src/main/java", "sonar.sources", input::withSourceDirs);
    defaultDirectory(projectDir, "src/test/java", "sonar.tests", input::withTestDirs);

    SonarServerContext.Builder server = SonarServerContext.builder()
      .withProduct(SonarServerContext.Product.SERVER)
      .withEngineVersion(EngineVersion.latestRelease())
      .withLanguage("java", "Java", ".java")
      .withPlugin(JAVA_PLUGIN_LOCATION)
      .withProjectContext(SonarProjectContext.builder().withActiveRules(rules).build());
    customRulesPlugins.forEach(jar -> server.withPlugin(jar.getName(), FileLocation.of(jar), "java"));
    return ScannerRunner.run(server.build(), input.build(), RUNNER_CONFIG);
  }

  private Path createWorkDir() {
    try {
      return Files.createTempDirectory(tempDir, "scanner-work");
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to create the scanner work directory", e);
    }
  }

  ScannerOutputReader runSuccessfully() {
    ScannerResult result = run();
    if (result.exitCode() != 0) {
      throw new AssertionError("Analysis of " + projectName + " failed with exit code " + result.exitCode() + ":\n" + result.logOutput());
    }
    return result.scannerOutputReader();
  }

  private void defaultDirectory(Path projectDir, String directory, String property, Consumer<String[]> setter) {
    if (!properties.containsKey(property) && Files.isDirectory(projectDir.resolve(directory))) {
      setter.accept(new String[] {directory});
    }
  }
}
