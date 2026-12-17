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
import com.sonarsource.scanner.integrationtester.dsl.Log;
import com.sonarsource.scanner.integrationtester.dsl.ScannerResult;
import com.sonarsource.scanner.integrationtester.dsl.issue.Issue;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * SONARJAVA-160
 */
class JavaClasspathPropertiesTest {

  private static final String PROJECT = "dit-check";

  @TempDir
  Path tempDir;

  @BeforeAll
  static void buildDitProject() {
    MavenProjectBuild.run(PROJECT, "clean", "package");
  }

  @Test
  void should_use_new_java_binaries_property() {
    assertThat(analyze("sonar.java.binaries", "target/classes")).hasSize(1);
  }

  @Test
  void invalid_binaries_dir_should_not_fail_analysis() {
    ScannerResult result = ditAnalysis().withProperty("sonar.java.binaries", "target/dummy__Dir").run();

    assertThat(result.exitCode()).isZero();
    assertThat(result.logOutput())
      .anyMatch(log -> log.level() == Log.Level.WARN
        && log.message().contains("Invalid value for 'sonar.java.binaries', no files nor directories matching 'target/dummy__Dir'."));
  }

  @Test
  void relative_path_and_wildcard_for_binaries_should_be_supported() {
    assertThat(analyze("sonar.java.binaries", "target/../target/clas**, ")).hasSize(1);
  }

  @Test
  void should_use_new_java_libraries_property() throws IOException {
    assertThat(analyze("sonar.java.binaries", "target/classes", "sonar.java.libraries", guavaJarInFolderWithComma())).hasSize(2);
  }

  @Test
  void should_keep_order_libs() throws IOException {
    String guava = guavaJarInFolderWithComma();
    String fakeGuava = new File(new File(TestUtils.projectDir(PROJECT), "lib"), "fake-guava-1.0.jar").getAbsolutePath();

    assertThat(analyze("sonar.java.binaries", "target/classes", "sonar.java.libraries", guava + "," + fakeGuava)).hasSize(2);
    assertThat(analyze("sonar.java.binaries", "target/classes", "sonar.java.libraries", fakeGuava + "," + guava)).hasSize(1);
  }

  @Test
  void should_log_warnings_if_libraries_missing() {
    ScannerResult result = ditAnalysis().run();

    assertThat(result.exitCode()).isZero();
    assertThat(result.logOutput())
      .anyMatch(log -> log.level() == Log.Level.WARN
        && log.message().matches("Missing .*'sonar\\.java\\.libraries' propert(y|ies)\\. You might end up with less precise analysis results\\."));
  }

  @Test
  void directory_of_classes_in_library_should_be_supported() {
    assertThat(analyze("sonar.java.binaries", "target", "sonar.java.libraries", "target/classes")).hasSize(1);
  }

  private JavaAnalysis ditAnalysis() {
    return JavaAnalysis.of(PROJECT, tempDir).withRules("S110");
  }

  private List<Issue> analyze(String... propertyKeysAndValues) {
    JavaAnalysis analysis = ditAnalysis();
    for (int i = 0; i < propertyKeysAndValues.length; i += 2) {
      analysis.withProperty(propertyKeysAndValues[i], propertyKeysAndValues[i + 1]);
    }
    return analysis.runSuccessfully().getProject().getAllIssues();
  }

  /**
   * A folder with a comma checks that the libraries property is parsed properly.
   */
  private String guavaJarInFolderWithComma() throws IOException {
    Path guava = new File(TestUtils.homeDir(), "tests/target/test-libraries/guava-10.0.1.jar").toPath();
    Path folder = Files.createDirectories(tempDir.resolve("subFolder").resolve("sub,SubFolder"));
    Path copy = Files.copy(guava, folder.resolve(guava.getFileName()));
    return "\"" + copy.toAbsolutePath() + "\"";
  }
}
