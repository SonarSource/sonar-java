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

import static org.sonar.java.checks.verifier.TestUtils.nonCompilingTestSourcesPath;
import static org.sonar.java.checks.verifier.TestUtils.mainCodeSourcesPath;

class UnreachableCatchCheckTest {

  @Test
  void test() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UnreachableCatchCheck.java"))
      .withCheck(new UnreachableCatchCheck())
      .verifyIssues();
  }

  @Test
  void test_unknown_symbol() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/UnreachableCatchCheck.java"))
      .withCheck(new UnreachableCatchCheck())
      .verifyNoIssues();
  }

  @Test
  void test_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UnreachableCatchCheck.java"))
      .withCheck(new UnreachableCatchCheck())
      .withoutSemantic()
      .verifyNoIssues();
  }

  @Test
  void test_unknown_symbol_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/UnreachableCatchCheck.java"))
      .withCheck(new UnreachableCatchCheck())
      .withoutSemantic()
      .verifyNoIssues();
  }
}
