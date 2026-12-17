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

import com.sonarsource.scanner.integrationtester.dsl.ScannerOutputReader;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static com.sonar.it.java.scanner.Measures.sum;
import static org.assertj.core.api.Assertions.assertThat;

class UnitTestsTest {

  @TempDir
  Path tempDir;

  @Test
  void tests_without_main_code() {
    MavenProjectBuild.run("tests-without-main-code", "clean", "test-compile", "surefire:test");

    ScannerOutputReader output = JavaAnalysis.of("tests-without-main-code", tempDir).withAnyRule().runSuccessfully();

    assertThat(sum(output, "tests")).isEqualTo(1);
    assertThat(sum(output, "test_errors")).isZero();
    assertThat(sum(output, "test_failures")).isZero();
    assertThat(sum(output, "skipped_tests")).isEqualTo(1);
    assertThat(sum(output, "test_execution_time")).isPositive();
  }

  @Test
  void tests_with_report_name_suffix() {
    MavenProjectBuild.run("tests-surefire-suffix", "clean", "test-compile", "surefire:test", "-Dsurefire.reportNameSuffix=Run1");
    MavenProjectBuild.run("tests-surefire-suffix", "test-compile", "surefire:test", "-Dsurefire.reportNameSuffix=Run2");

    ScannerOutputReader output = JavaAnalysis.of("tests-surefire-suffix", tempDir).withAnyRule().runSuccessfully();

    assertThat(sum(output, "tests")).isEqualTo(2);
    assertThat(sum(output, "test_errors")).isZero();
    assertThat(sum(output, "test_failures")).isZero();
    assertThat(sum(output, "skipped_tests")).isEqualTo(2);
    assertThat(sum(output, "test_execution_time")).isPositive();
  }
}
