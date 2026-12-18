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
import org.sonar.plugins.java.api.JavaFileScanner;

import static org.sonar.java.checks.verifier.TestUtils.mainCodeSourcesPath;

class CommentsMustStartWithCorrectNumberOfSlashesCheckTest {
  private static final JavaFileScanner check = new CommentsMustStartWithCorrectNumberOfSlashesCheck();

  @Test
  void test_before_java17() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/CommentsMustStartWithCorrectNumberOfSlashesCheckSample.java"))
      .withCheck(check)
      .withJavaVersion(16)
      .verifyNoIssues();
  }

  @Test
  void test_before_java23() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/CommentsMustStartWithCorrectNumberOfSlashesCheckSample.java"))
      .withCheck(check)
      .withJavaVersion(22)
      .verifyIssues();
  }

  @Test
  void test_java23() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/CommentsMustStartWithCorrectNumberOfSlashesCheckJava23.java"))
      .withCheck(check)
      .withJavaVersion(23)
      .verifyIssues();
  }

  @Test
  void test_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/CommentsMustStartWithCorrectNumberOfSlashesCheckSample.java"))
      .withCheck(new CommentsMustStartWithCorrectNumberOfSlashesCheck())
      .withJavaVersion(16)
      .withoutSemantic()
      .verifyNoIssues();
  }

  @Test
  void test_without_semantic_java23() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/CommentsMustStartWithCorrectNumberOfSlashesCheckJava23.java"))
      .withCheck(new CommentsMustStartWithCorrectNumberOfSlashesCheck())
      .withJavaVersion(23)
      .withoutSemantic()
      .verifyIssues();
  }
}
