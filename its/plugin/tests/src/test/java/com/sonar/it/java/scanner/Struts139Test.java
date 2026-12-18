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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static com.sonar.it.java.scanner.Measures.sum;
import static org.assertj.core.api.Assertions.assertThat;

class Struts139Test {

  private static final String PROJECT = "struts-1.3.9-lite";
  private static final String CORE_ACTION_DIRECTORY = "core/src/main/java/org/apache/struts/action/";

  private static ScannerOutputReader output;

  @BeforeAll
  static void analyzeProject(@TempDir Path tempDir) {
    MavenProjectBuild.run(PROJECT, "clean", "verify", "dependency:build-classpath", "-Dmdep.outputFile=" + MavenProjectBuild.CLASSPATH_FILE);
    output = JavaAnalysis.of(PROJECT, tempDir)
      .withModules("core", "taglib", "tiles")
      .withProperty("sonar.exclusions", "**/pom.xml")
      .withAnyRule()
      .runSuccessfully();
  }

  @Test
  void size_metrics() {
    assertThat(mainFiles("")).isEqualTo(320);
    assertThat(mainFiles("core/")).isEqualTo(134);
    long actionFiles = output.getFiles().stream().filter(file -> file.relativePath().startsWith(CORE_ACTION_DIRECTORY) && file.relativePath().indexOf('/', CORE_ACTION_DIRECTORY.length()) < 0).count();
    assertThat(actionFiles).isEqualTo(21);
    assertThat(sum(output, "ncloc")).isEqualTo(33231);
    // 208 getter/setter
    assertThat(sum(output, "functions")).isEqualTo(2730 + 208);
    assertThat(sum(output, "classes")).isEqualTo(337);
  }

  @Test
  void unit_test_metrics() {
    assertThat(sum(output, "tests")).isEqualTo(307);
    assertThat(sum(output, "test_execution_time")).isGreaterThan(200);
    assertThat(sum(output, "test_errors")).isZero();
    assertThat(sum(output, "test_failures")).isZero();
    assertThat(sum(output, "skipped_tests")).isZero();
  }

  @Test
  void complexity_metrics() {
    assertThat(sum(output, "complexity")).isEqualTo(5589);

    int expectedStatements = 12103;
    expectedStatements += 3; // empty statements in type declaration or member of classes in struts-1.3.9
    assertThat(sum(output, "statements")).isEqualTo(expectedStatements);
  }

  private static long mainFiles(String pathPrefix) {
    return output.getFiles().stream().filter(file -> file.relativePath().startsWith(pathPrefix) && file.relativePath().contains("/src/main/java/")).count();
  }
}
