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
package org.sonar.java.checks;

import org.junit.jupiter.api.Test;
import org.sonar.java.checks.verifier.CheckVerifier;

import static org.sonar.java.checks.verifier.TestUtils.mainCodeSourcesPath;
import static org.sonar.java.checks.verifier.TestUtils.nonCompilingTestSourcesPath;

class DateAndTimesCheckTest {

  private static final String SAMPLE = mainCodeSourcesPath("checks/DateAndTimesCheckSample.java");
  private static final String UNRESOLVED_SAMPLE = nonCompilingTestSourcesPath("checks/DateAndTimesCheckUnresolvedSample.java");
  private static final DateAndTimesCheck CHECK = new DateAndTimesCheck();

  @Test
  void test() {
    CheckVerifier.newVerifier()
      .onFile(SAMPLE)
      .withCheck(CHECK)
      .withJavaVersion(11)
      .verifyIssues();
  }

  @Test
  void test_unresolved_calls() {
    CheckVerifier.newVerifier()
      .onFile(UNRESOLVED_SAMPLE)
      .withCheck(CHECK)
      .verifyNoIssues();
  }

  @Test
  void test_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(SAMPLE)
      .withCheck(CHECK)
      .withoutSemantic()
      .verifyNoIssues();
  }

  @Test
  void test_before_java_8() {
    CheckVerifier.newVerifier()
      .onFile(SAMPLE)
      .withCheck(CHECK)
      .withJavaVersion(7)
      .verifyNoIssues();
  }
}
