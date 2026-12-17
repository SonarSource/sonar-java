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
import com.sonarsource.scanner.integrationtester.dsl.issue.FileIssue;
import com.sonarsource.scanner.integrationtester.dsl.issue.Issue;
import com.sonarsource.scanner.integrationtester.dsl.issue.TextRangeIssue;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * SONARJAVA-160
 */
class JavaClasspathPropertiesTest {

  private static final String PROJECT = "dit-check";

  @TempDir
  Path tempDir;

  @BeforeAll
  static void buildDitProject() {
    MavenProjectBuild.compile(PROJECT);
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

  @Test
  void analyze_java8_project_using_a_modular_runtime_placing_jar_in_libraries() {
    testJdk8ProjectWithModularRuntime(analysis -> analysis.withProperty("sonar.java.libraries", jdk8().resolve("lib/rt.jar").toAbsolutePath().toString()));
  }

  @Test
  void analyze_java8_project_using_a_modular_runtime_and_dedicated_jdkHome_property() {
    testJdk8ProjectWithModularRuntime(analysis -> analysis.withProperty("sonar.java.jdkHome", jdk8().toAbsolutePath().toString()));
  }

  private void testJdk8ProjectWithModularRuntime(UnaryOperator<JavaAnalysis> jdk8Configuration) {
    JavaAnalysis analysis = JavaAnalysis.of("use-jdk8-only-api", tempDir)
      .withRules("S1481", "S4551")
      .withProperty("sonar.java.binaries", "fakeoutput")
      .withProperty("sonar.java.source", "8");

    var issues = jdk8Configuration.apply(analysis).runSuccessfully().getProject().getAllIssues();

    String componentPath = "src/main/java/foo/Main.java";
    String issueMessage = "Use \"==\" to perform this enum comparison instead of using \"equals\"";
    assertThat(issues).extracting(issue -> ((FileIssue) issue).componentPath(), Issue::ruleKey, Issue::message, issue -> ((TextRangeIssue) issue).line())
      .containsOnly(
        tuple(componentPath, "java:S4551", issueMessage, 11),
        tuple(componentPath, "java:S4551", issueMessage, 16),
        tuple(componentPath, "java:S4551", issueMessage, 21));
  }

  private static Path jdk8() {
    Path jre8Home = Paths.get("target/jre/jdk8u265-b01-jre");
    return System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("mac") ? jre8Home.resolve("Contents/Home") : jre8Home;
  }

  private static List<Path> mavenClasspath() throws IOException {
    String classpath = Files.readString(TestUtils.projectDir(PROJECT).toPath().resolve(MavenProjectBuild.CLASSPATH_FILE)).trim();
    return Arrays.stream(classpath.split(File.pathSeparator)).map(Path::of).toList();
  }

  @Disabled("new semantic analysis does not use aar files")
  @Test
  void should_use_aar_library() {
    Path aar = new File(new File(TestUtils.projectDir("using-aar-dep"), "lib"), "cache-1.3.0.aar").toPath();

    var issues = JavaAnalysis.of("using-aar-dep", tempDir).withAnyRule().withProperty("sonar.java.libraries", aar.toAbsolutePath().toString())
      .runSuccessfully().getProject().getAllIssues();

    assertThat(issues).hasSize(1);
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
    Path guava = mavenClasspath().stream().filter(jar -> jar.getFileName().toString().equals("guava-10.0.1.jar")).findFirst().orElseThrow();
    Path folder = Files.createDirectories(tempDir.resolve("subFolder").resolve("sub,SubFolder"));
    Path copy = Files.copy(guava, folder.resolve(guava.getFileName()));
    return "\"" + copy.toAbsolutePath() + "\"";
  }
}
