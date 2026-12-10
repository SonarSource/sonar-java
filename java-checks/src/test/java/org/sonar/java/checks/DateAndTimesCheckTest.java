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

import static org.sonar.java.checks.verifier.TestUtils.nonCompilingTestSourcesPath;

class DateAndTimesCheckTest {

  private static final String ISSUE_MESSAGE = "Use the \"java.time\" API for date and time.";
  private static final String LEGACY_API_CONVERSIONS = "LegacyApiConversions.java";

  @Test
  void test_conversions_for_legacy_apis() {
    verifier(LEGACY_API_CONVERSIONS).verifyNoIssues();
  }

  @Test
  void test_conversions_for_legacy_varargs() {
    verifier("LegacyVarargsConversions.java").verifyNoIssues();
  }

  @ParameterizedTest
  @ValueSource(strings = {"LegacyArrayReturn.java", "LegacyMultidimensionalArrayReturn.java", "LegacyGenericReturn.java",
    "LegacyNestedGenericField.java", "LegacyUpperBoundField.java", "LegacyLowerBoundField.java"})
  void test_composite_legacy_types(String fileName) {
    verifier(fileName).verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @Test
  void test_other_composite_types() {
    verifier("OtherCompositeTypes.java").verifyNoIssues();
  }

  @ParameterizedTest
  @ValueSource(strings = {"MixedLegacyUses.java", "JdbcDateStringConversion.java", "JdbcTimeStringConversion.java",
    "ObjectParameter.java", "InferredParameter.java", "UnresolvedLegacyApi.java", "StoredConversion.java", "ReturnedConversion.java",
    "ExpressionQualifiedConversion.java", "AnnotationArgument.java", "WrongArityLegacyCall.java"})
  void test_conversions_outside_legacy_api_boundaries(String fileName) {
    verifier(fileName).verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @Test
  void test_jdk_conversions_without_dependencies() {
    verifier(LEGACY_API_CONVERSIONS).withoutSemantic().verifyNoIssues();
  }

  @Test
  void test_before_java_8() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/WildcardImport.java"))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(7)
      .verifyNoIssues();
  }

  @Test
  void test_multiple_imports() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/MultipleImports.java"))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8)
      .verifyIssueOnFile("Use the \"java.time\" API for date and time.");
  }

  @Test
  void test_legacy_nested_type_import() {
    verifier("LegacyNestedTypeImport.java").verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @Test
  void test_joda_time() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/JodaTime.java"))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8)
      .verifyNoIssues();
  }

  @Test
  void test_wildcard_import() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/WildcardImport.java"))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8)
      .verifyIssueOnFile("Use the \"java.time\" API for date and time.");
  }

  @Test
  void test_static_import() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/StaticImport.java"))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8)
      .verifyIssueOnFile("Use the \"java.time\" API for date and time.");
  }

  @Test
  void test_sql_timestamp() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/SqlTimestamp.java"))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8)
      .verifyNoIssues();
  }

  @Test
  void test_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/MultipleImports.java"))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8)
      .withoutSemantic()
      .verifyIssueOnFile("Use the \"java.time\" API for date and time.");
  }

  private static CheckVerifier verifier(String fileName) {
    return CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/" + fileName))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8);
  }
}
