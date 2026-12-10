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

  private static final DateAndTimesCheck CHECK = new DateAndTimesCheck();
  private static final String CONVERSION_MISUSES = "ConversionMisuses.java";
  private static final String DATE_FORMATTERS = "DateFormatters.java";
  private static final String LEGACY_API_CONVERSIONS = "LegacyApiConversions.java";
  private static final String IMPORTS = "Imports.java";

  @Test
  void test_declaration_boundaries() {
    verifier("DeclarationBoundaries.java", 11).verifyIssues();
  }

  @Test
  void test_expression_uses() {
    verifier(CONVERSION_MISUSES, 17).verifyIssues();
  }

  @Test
  void test_conversions_for_legacy_apis() {
    verifier(LEGACY_API_CONVERSIONS).verifyIssues();
  }

  @Test
  void test_date_formatters() {
    verifier(DATE_FORMATTERS).verifyIssues();
  }

  @Test
  void test_date_formatters_without_dependencies() {
    verifier(DATE_FORMATTERS).withoutSemantic().verifyIssues();
  }

  @Test
  void test_conversions_for_legacy_varargs() {
    verifier("LegacyVarargsConversions.java").verifyNoIssues();
  }

  @Test
  void test_composite_legacy_types() {
    verifier("CompositeLegacyTypes.java").verifyIssues();
  }

  @Test
  void test_other_composite_types() {
    verifier("OtherCompositeTypes.java").verifyNoIssues();
  }

  @Test
  void test_unresolved_api_boundaries() {
    verifier("UnresolvedConversionTargets.java").verifyIssues();
  }

  @Test
  void test_mixed_legacy_uses() {
    verifier("MixedLegacyUses.java").verifyIssues();
  }

  @Test
  void test_jdk_conversions_without_dependencies() {
    verifier(LEGACY_API_CONVERSIONS).withoutSemantic().verifyIssues();
  }

  @Test
  void test_before_java_8() {
    verifier(IMPORTS, 7).verifyNoIssues();
  }

  @ParameterizedTest
  @ValueSource(strings = {"ExcludedTypes.java", "JdbcConversions.java"})
  void test_excluded_uses(String fileName) {
    verifier(fileName).verifyNoIssues();
  }

  @Test
  void test_imports() {
    verifier(IMPORTS).verifyIssues();
  }

  @Test
  void test_without_semantic() {
    verifier(CONVERSION_MISUSES, 17)
      .withoutSemantic()
      .verifyIssues();
  }

  private static CheckVerifier verifier(String fileName) {
    return verifier(fileName, 8);
  }

  private static CheckVerifier verifier(String fileName, int javaVersion) {
    return CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/" + fileName))
      .withCheck(CHECK)
      .withJavaVersion(javaVersion);
  }
}
