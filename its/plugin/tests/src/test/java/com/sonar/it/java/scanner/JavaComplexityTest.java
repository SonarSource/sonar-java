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
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static com.sonar.it.java.scanner.Measures.of;
import static com.sonar.it.java.scanner.Measures.sum;
import static org.assertj.core.api.Assertions.assertThat;

class JavaComplexityTest {

  private static final String SOURCES = "src/main/java/complexity/";

  private static ScannerOutputReader output;

  @BeforeAll
  static void analyzeProject(@TempDir Path tempDir) {
    output = JavaAnalysis.of("java-complexity", tempDir)
      .withRule("S1541", Map.of("Threshold", "1"))
      .runSuccessfully();
  }

  @Test
  void testNumberOfClasses() {
    assertThat(of(output, SOURCES + "AnonymousClass.java", "classes")).isEqualTo(1);
    assertThat(of(output, SOURCES + "ZeroComplexity.java", "classes")).isEqualTo(1);
    assertThat(sum(output, "classes")).isEqualTo(6);
  }

  @Test
  void testNumberMethods() {
    assertThat(of(output, SOURCES + "ZeroComplexity.java", "functions")).isZero();
    assertThat(of(output, SOURCES + "ContainsInnerClasses.java", "functions")).isEqualTo(4);
    assertThat(sum(output, "functions")).isEqualTo(10);
  }

  @Test
  void methodsInAnonymousClassesShouldBeIgnored() {
    assertThat(of(output, SOURCES + "AnonymousClass.java", "functions")).isEqualTo(2);
  }

  @Test
  void testFileComplexity() {
    assertThat(of(output, SOURCES + "Helloworld.java", "complexity")).isEqualTo(7);
    assertThat(of(output, SOURCES + "ContainsInnerClasses.java", "complexity")).isEqualTo(5);
  }

  @Test
  void testFileComplexityWithAnonymousClasses() {
    assertThat(of(output, SOURCES + "AnonymousClass.java", "complexity")).isEqualTo(3 + 1);
  }

  @Test
  void testProjectComplexity() {
    assertThat(sum(output, "complexity")).isEqualTo(16);
  }

  @Test
  void complexityRuleRaisesAnIssueOnEachMethodAboveTheThreshold() {
    assertThat(output.getProject().getAllIssues()).hasSize(3);
  }
}
