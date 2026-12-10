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

import static org.sonar.java.checks.verifier.TestUtils.mainCodeSourcesPath;
import static org.sonar.java.checks.verifier.TestUtils.nonCompilingTestSourcesPath;

class DateAndTimesCheckTest {

  private static final String ISSUE_MESSAGE = "Use the \"java.time\" API for date and time.";
  private static final String LEGACY_API_CONVERSIONS = "LegacyApiConversions.java";
  private static final String MULTIPLE_IMPORTS = "MultipleImports.java";

  @Test
  void test_conversions_for_legacy_apis() {
    verifier(LEGACY_API_CONVERSIONS).verifyNoIssues();
  }

  @Test
  void test_conversions_for_legacy_varargs() {
    verifier("LegacyVarargsConversions.java").verifyNoIssues();
  }

  @Test
  void test_legacy_values_returned_by_dependencies() {
    verifier("DependencyLegacyReturns.java").verifyNoIssues();
  }

  @Test
  void test_legacy_values_returned_by_project_methods() {
    verifier("ProjectLegacyDateCaller.java").verifyNoIssues();
  }

  @Test
  void test_legacy_subtype_values_from_external_api() {
    verifier("ExternalLegacySubtype.java").verifyNoIssues();
  }

  @Test
  void test_date_format_values_from_external_api() {
    verifier("ExternalDateFormat.java").verifyNoIssues();
  }

  @ParameterizedTest
  @ValueSource(strings = {"DateFormatDeclaration.java", "DateFormatFactory.java", "DateFormatSubtypeConstructor.java", "SimpleDateFormatConstructor.java"})
  void test_legacy_date_formats(String fileName) {
    verifier(fileName).verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"LegacyDateApi.java", "LegacyDateFields.java"})
  void test_project_declarations_of_legacy_types(String fileName) {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/" + fileName))
      .withCheck(new DateAndTimesCheck())
      .verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"LegacyCreationInApiCall.java", "CalendarFactory.java", "OtherLegacyCreation.java", "LegacyCreationForObjectField.java",
    "LegacySubtypeConstructor.java", "LegacySubtypeStaticMethod.java", "LegacySubtypeStaticField.java"})
  void test_legacy_creation(String fileName) {
    verifier(fileName).verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"LegacyNestedGenericField.java", "LegacyUpperBoundField.java", "LegacyLowerBoundField.java"})
  void test_reads_of_legacy_fields_from_dependencies(String fileName) {
    verifier(fileName).verifyNoIssues();
  }

  @ParameterizedTest
  @ValueSource(strings = {"LegacyFieldAssignment.java", "LegacyFactoryFieldAssignment.java"})
  void test_legacy_field_assignment(String fileName) {
    verifier(fileName).verifyNoIssues();
  }

  @Test
  void test_legacy_field_declaration() {
    verifier("LegacyFieldDeclaration.java").verifyIssueOnFile(ISSUE_MESSAGE);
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
    verifier(MULTIPLE_IMPORTS).verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @Test
  void test_legacy_nested_type_import() {
    verifier("LegacyNestedTypeImport.java").verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @Test
  void test_joda_time() {
    verifier("JodaTime.java").verifyNoIssues();
  }

  @Test
  void test_wildcard_import() {
    verifier("WildcardImport.java").verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @Test
  void test_static_import() {
    verifier("StaticImport.java").verifyIssueOnFile(ISSUE_MESSAGE);
  }

  @Test
  void test_sql_timestamp() {
    verifier("SqlTimestamp.java").verifyNoIssues();
  }

  @Test
  void test_without_semantic() {
    verifier(MULTIPLE_IMPORTS)
      .withoutSemantic()
      .verifyIssueOnFile(ISSUE_MESSAGE);
  }

  private static CheckVerifier verifier(String fileName) {
    return CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/" + fileName))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(8);
  }
}
