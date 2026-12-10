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

  private static final String LEGACY_API_CONVERSIONS = "LegacyApiConversions.java";
  private static final String MULTIPLE_IMPORTS = "MultipleImports.java";
  private static final String WILDCARD_IMPORT = "WildcardImport.java";

  @Test
  void test_conversions_for_legacy_apis() {
    verifier(LEGACY_API_CONVERSIONS).verifyNoIssues();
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

  @ParameterizedTest
  @ValueSource(strings = {"ConversionMisuses.java", "JdbcConversions.java", "UnresolvedConversionTargets.java"})
  void test_conversions_outside_legacy_api_boundaries(String fileName) {
    verifier(fileName).verifyIssues();
  }

  @Test
  void test_mixed_legacy_uses() {
    verifier("MixedLegacyUses.java").verifyIssues();
  }

  @Test
  void test_jdk_conversions_without_dependencies() {
    verifier(LEGACY_API_CONVERSIONS).withoutSemantic().verifyNoIssues();
  }

  @Test
  void test_before_java_8() {
    verifier(WILDCARD_IMPORT, 7).verifyNoIssues();
  }

  @Test
  void test_multiple_imports() {
    verifier(MULTIPLE_IMPORTS).verifyIssues();
  }

  @Test
  void test_legacy_nested_type_import() {
    verifier("LegacyNestedTypeImport.java").verifyIssues();
  }

  @Test
  void test_excluded_types() {
    verifier("ExcludedTypes.java").verifyNoIssues();
  }

  @Test
  void test_wildcard_import() {
    verifier(WILDCARD_IMPORT).verifyIssues();
  }

  @Test
  void test_static_import() {
    verifier("StaticImport.java").verifyIssues();
  }

  @Test
  void test_without_semantic() {
    verifier(MULTIPLE_IMPORTS)
      .withoutSemantic()
      .verifyIssues();
  }

  private static CheckVerifier verifier(String fileName) {
    return verifier(fileName, 8);
  }

  private static CheckVerifier verifier(String fileName, int javaVersion) {
    return CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/DateAndTimesCheck/" + fileName))
      .withCheck(new DateAndTimesCheck())
      .withJavaVersion(javaVersion);
  }
}
