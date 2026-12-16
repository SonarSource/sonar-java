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

class PrintfMisuseCheckTest {

  @Test
  void test() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/PrintfMisuseCheckSample.java"))
      .withCheck(new PrintfMisuseCheck())
      .verifyIssues();
  }

  @Test
  void test_lambda_in_unknown_method_invocation() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/PrintfMisuseCheckLambda.java"))
      .withCheck(new PrintfMisuseCheck())
      .verifyNoIssues();
  }

  @Test
  void test_unknown_union_types() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/PrintfMisuseCheckUnionType.java"))
      .withCheck(new PrintfMisuseCheck())
      .verifyIssues();
  }

  @Test
  void test_enums() {
    // see SONARJAVA-5759
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/PrintfMisuseCheckEnumsSample.java"))
      .withCheck(new PrintfMisuseCheck())
      .verifyIssues();
  }

  @Test
  void test_logstash_structured_arguments() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/PrintfMisuseCheckStructuredArgumentsSample.java"))
      .withCheck(new PrintfMisuseCheck())
      .verifyIssues();
  }

  @Test
  void test_logstash_structured_arguments_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/PrintfMisuseCheckStructuredArgumentsSample.java"))
      .withCheck(new PrintfMisuseCheck())
      .withoutSemantic()
      .verifyNoIssues();
  }

  @Test
  void test_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/PrintfMisuseCheckSampleWithoutSemantic.java"))
      .withCheck(new PrintfMisuseCheck())
      .withoutSemantic()
      .verifyIssues();
  }
}
