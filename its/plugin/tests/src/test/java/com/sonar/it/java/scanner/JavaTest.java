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

import com.sonarsource.scanner.integrationtester.dsl.Log;
import com.sonarsource.scanner.integrationtester.dsl.ScannerOutputReader;
import com.sonarsource.scanner.integrationtester.dsl.ScannerResult;
import com.sonarsource.scanner.integrationtester.dsl.issue.Issue;
import com.sonarsource.scanner.integrationtester.dsl.issue.TextRangeIssue;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static com.sonar.it.java.scanner.Measures.sum;
import static org.assertj.core.api.Assertions.assertThat;

class JavaTest {

  @TempDir
  Path tempDir;

  private JavaAnalysis analysis(String project) {
    return JavaAnalysis.of(project, tempDir);
  }

  /**
   * See SONAR-1865
   */
  @Test
  void shouldAcceptFilenamesWithDollar() {
    ScannerOutputReader output = analysis("dollar-in-names").withAnyRule().runSuccessfully();

    assertThat(output.getFile("src/main/java/dollars/FilenameWith$Dollar.java")).isNotNull();
  }

  /**
   * SONARJAVA-444
   */
  @Test
  void shouldNotFailIfInvalidJavaPackage() {
    assertThat(analysis("invalid-java-package").withAnyRule().run().exitCode()).isZero();
  }

  @Test
  void measures_on_directory() {
    // since sonar-java 2.1 does not fail if multiple package in same directory.
    assertThat(analysis("measures-on-directory").withAnyRule().run().exitCode()).isZero();
  }

  @Test
  void multiple_package_in_directory_should_not_fail() {
    assertThat(analysis("multiple-packages-in-directory").withAnyRule().run().exitCode()).isZero();
  }

  /**
   * SONARJAVA-1615
   */
  @Test
  void filtered_issues() {
    MavenProjectBuild.compile("filtered-issues");

    ScannerOutputReader output = analysis("filtered-issues").withRules("S1444", "S1104").withMavenOutputs().runSuccessfully();

    List<Issue> issues = output.getProject().getAllIssues();
    assertThat(issues).hasSize(2);
    assertThat(issues).extracting(Issue::ruleKey).containsExactlyInAnyOrder("java:S1444", "java:S1104");
    assertThat(issues).allSatisfy(issue -> assertThat(((TextRangeIssue) issue).line()).isEqualTo(17));
  }

  /**
   * SONAR-4768
   */
  @Test
  void support_jav_file_extension() {
    ScannerOutputReader output = analysis("jav-file-extension").withAnyRule().withProperty("sonar.sources", "src").runSuccessfully();

    assertThat(output.getFiles()).hasSize(1);
    assertThat(sum(output, "ncloc")).isPositive();
  }

  @Test
  void support_change_of_extension_property() {
    ScannerOutputReader output = analysis("jav-file-extension").withAnyRule()
      .withProperty("sonar.sources", "src")
      .withProperty("sonar.java.file.suffixes", ".txt,.foo")
      .withProperty("sonar.java.binaries", "src")
      .runSuccessfully();

    assertThat(output.getFiles()).hasSize(2);
    assertThat(sum(output, "ncloc")).isPositive();
  }

  @Test
  void should_execute_rule_on_test() {
    MavenProjectBuild.compile("java-inner-classes");

    ScannerOutputReader output = analysis("java-inner-classes").withRules("S1607").withMavenOutputs().runSuccessfully();

    assertThat(output.getProject().getAllIssues()).hasSize(1);
  }

  @Test
  void java_aware_visitor_rely_on_java_version() {
    // if not specifying java version, the analyzer uses its default one
    assertThat(versionAwareIssueCount(null)).isIn(0, 1);

    // invalid java version. got issue on java 6 code
    ScannerResult invalidVersion = versionAwareAnalysis("jdk_1.6").run();
    assertThat(invalidVersion.exitCode()).isZero();
    assertThat(invalidVersion.logOutput()).anyMatch(log -> log.level() == Log.Level.WARN && log.message().contains("Invalid java version"));
    assertThat(invalidVersion.scannerOutputReader().getProject().getAllIssues()).hasSize(1);

    // upper version. got issue on java 8 code
    assertThat(versionAwareIssueCount("1.8")).isEqualTo(1);

    // lower version. no issue on java 6 code
    assertThat(versionAwareIssueCount("1.6")).isZero();
  }

  private int versionAwareIssueCount(String javaVersion) {
    ScannerResult result = versionAwareAnalysis(javaVersion).run();
    assertThat(result.exitCode()).isZero();
    return result.scannerOutputReader().getProject().getAllIssues().size();
  }

  private JavaAnalysis versionAwareAnalysis(String javaVersion) {
    JavaAnalysis analysis = analysis("java-version-aware-visitor").withRules("S2293");
    return javaVersion == null ? analysis : analysis.withProperty("sonar.java.source", javaVersion);
  }
}
