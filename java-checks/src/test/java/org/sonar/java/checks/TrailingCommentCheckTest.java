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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.sonar.java.checks.verifier.CheckVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.checks.verifier.TestUtils.mainCodeSourcesPath;
import static org.sonar.java.checks.verifier.TestUtils.nonCompilingTestSourcesPath;

class TrailingCommentCheckTest {

  @Test
  void detected() {
    TrailingCommentCheck check = new TrailingCommentCheck();
    assertThat(check.legalCommentPattern).isEqualTo("^\\s*+[^\\s]++$");
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/TrailingCommentCheckSample.java"))
      .withCheck(check)
      .verifyIssues();
    check.legalCommentPattern = "";
    // parameter has changed but regexp is not recompiled, so we find the same issues.
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/TrailingCommentCheckSample.java"))
      .withCheck(check)
      .verifyIssues();
  }

  @Test
  void custom() {
    TrailingCommentCheck check = new TrailingCommentCheck();
    check.legalCommentPattern = "";
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/TrailingCommentCheckCustom.java"))
      .withCheck(check)
      .verifyIssues();
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void documented_module(boolean withSemantic) {
    CheckVerifier verifier = CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("trailing-comment/module-info.java"))
      .withCheck(new TrailingCommentCheck());
    if (!withSemantic) {
      verifier.withoutSemantic();
    }
    verifier.verifyIssues();
  }

  @Test
  void test_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/TrailingCommentCheckSample.java"))
      .withCheck(new TrailingCommentCheck())
      .withoutSemantic()
      .verifyIssues();
  }
}
