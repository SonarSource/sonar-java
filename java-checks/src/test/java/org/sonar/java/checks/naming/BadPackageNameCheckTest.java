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
package org.sonar.java.checks.naming;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.batch.sensor.cache.ReadCache;
import org.sonar.java.checks.helpers.ParsingRequiredScanner;
import org.sonar.java.checks.verifier.CheckVerifier;
import org.sonar.java.checks.verifier.internal.InternalReadCache;
import org.sonar.java.checks.verifier.internal.InternalWriteCache;
import org.sonar.java.reporting.AnalyzerMessage;
import org.sonar.java.testing.JavaFileScannerContextForTests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.sonar.java.checks.verifier.TestUtils.mainCodeSourcesPath;

class BadPackageNameCheckTest {

  private static final String DEFAULT_FORMAT = "^[a-z_]+(\\.[a-z_][a-z0-9_]*)*$";
  private static final String NONCOMPLIANT_FILE = "src/test/files/checks/PACKAGE/BadPackageNameNoncompliant.java";

  private ReadCache readCache;
  private InternalWriteCache writeCache;

  @BeforeEach
  void initCaches() {
    this.readCache = new InternalReadCache();
    this.writeCache = new InternalWriteCache().bind(readCache);
  }

  @Test
  void test() {
    CheckVerifier.newVerifier()
      .onFile(NONCOMPLIANT_FILE)
      .withCheck(new BadPackageNameCheck())
      .verifyIssueOnProject(wholePackageMessage("PACKAGE", DEFAULT_FORMAT));
  }

  @Test
  void test2() {
    BadPackageNameCheck check = new BadPackageNameCheck();
    check.format = "^[a-zA-Z0-9]*$";
    CheckVerifier.newVerifier()
      .onFile("src/test/files/checks/PACKAGE/BadPackageName.java")
      .withCheck(check)
      .verifyNoIssues();
  }

  @Test
  void test3() {
    CheckVerifier.newVerifier()
      .onFile("src/test/files/checks/PACKAGE/BadQualifiedIdentifierPackageName.java")
      .withCheck(new BadPackageNameCheck())
      .verifyIssueOnProject(expectedMessage("com.foo.PACKAGE", "PACKAGE"));
  }

  @Test
  void test_without_semantic() {
    CheckVerifier.newVerifier()
      .onFile(NONCOMPLIANT_FILE)
      .withCheck(new BadPackageNameCheck())
      .withoutSemantic()
      .verifyIssueOnProject(wholePackageMessage("PACKAGE", DEFAULT_FORMAT));
  }

  @Test
  void reports_a_declared_ancestor_once_even_when_descendants_inherit_the_violation() {
    CheckVerifier.newVerifier()
      .addFiles(InputFile.Status.ADDED, attributionSample("Ancestor.java"), attributionSample("LowercaseSegment.java"), attributionSample("SegmentWithDigit.java"))
      .withCheck(new BadPackageNameCheck())
      .verifyIssueOnProject(expectedMessage("a.B", "B"));
  }

  @Test
  void reports_a_descendant_with_its_own_violation_and_its_undeclared_ancestor() {
    var check = spy(new BadPackageNameCheck());
    CheckVerifier.newVerifier()
      .onFile(attributionSample("UppercaseSegment.java"))
      .withCheck(check)
      .verifyAnalysisSucceeds();

    assertProjectIssues(check, expectedMessage("a.B", "B"), expectedMessage("a.B.C", "C"));
  }

  @Test
  void reports_an_inherited_violation_from_an_undeclared_ancestor() {
    CheckVerifier.newVerifier()
      .onFile(attributionSample("UndeclaredAncestor.java"))
      .withCheck(new BadPackageNameCheck())
      .verifyIssueOnProject(expectedMessage("com.Example", "Example"));
  }

  @Test
  void finds_the_longest_matching_prefix_even_when_a_shorter_prefix_does_not_match() {
    var check = new BadPackageNameCheck();
    check.format = "^a(?:\\.B\\.C(?:\\.utils2)?)?$";
    CheckVerifier.newVerifier()
      .onFile(attributionSample("CustomFormat.java"))
      .withCheck(check)
      .verifyIssueOnProject(expectedMessage("a.B.C.D", "D", check.format));
  }

  @Test
  void reports_the_whole_package_when_no_prefix_matches() {
    var check = new BadPackageNameCheck();
    check.format = "^com\\.acme\\.[a-z]+(\\.[a-z0-9]+)*$";
    CheckVerifier.newVerifier()
      .onFile(attributionSample("CompanyPrefix.java"))
      .withCheck(check)
      .verifyIssueOnProject(wholePackageMessage("com.acme.Bad.util", check.format));
  }

  @Test
  void reports_only_the_longest_prefix_with_its_own_violation() {
    CheckVerifier.newVerifier()
      .onFile(attributionSample("InvalidRootUtil.java"))
      .withCheck(new BadPackageNameCheck())
      .verifyIssueOnProject(expectedMessage("Com.Acme", "Acme"));
  }

  @Test
  void caching() {
    String[] files = {attributionSample("InvalidRootUtil.java"), attributionSample("InvalidRootUtil2.java"), attributionSample("InvalidRootWrong.java")};
    String[] expectedMessages = {wholePackageMessage("Com", DEFAULT_FORMAT), expectedMessage("Com.Acme", "Acme"), expectedMessage("Com.acme.Wrong", "Wrong")};

    var firstCheck = spy(new BadPackageNameCheck());
    CheckVerifier.newVerifier()
      .addFiles(InputFile.Status.ADDED, files)
      .withCheck(firstCheck)
      .withCache(readCache, writeCache)
      .verifyAnalysisSucceeds();
    assertProjectIssues(firstCheck, expectedMessages);

    var check = spy(new BadPackageNameCheck());
    var populatedReadCache = new InternalReadCache().putAll(writeCache);
    var writeCache2 = new InternalWriteCache().bind(populatedReadCache);
    CheckVerifier.newVerifier()
      .withCache(populatedReadCache, writeCache2)
      .addFiles(InputFile.Status.SAME, files)
      .withCheck(check)
      .verifyAnalysisSucceeds();

    assertProjectIssues(check, expectedMessages);
    verify(check, times(0)).scanFile(any());
    verify(check, times(files.length)).scanWithoutParsing(any());
    assertThat(writeCache2.getData()).containsExactlyInAnyOrderEntriesOf(writeCache.getData());
  }

  @Test
  void caching_default_package() {
    String defaultPackageFile = mainCodeSourcesPath("DefaultPackage.java");

    CheckVerifier.newVerifier()
      .onFile(defaultPackageFile)
      .withCheck(new BadPackageNameCheck())
      .withCache(readCache, writeCache)
      .verifyNoIssues();

    var check = spy(new BadPackageNameCheck());
    var populatedReadCache = new InternalReadCache().putAll(writeCache);
    var writeCache2 = new InternalWriteCache().bind(populatedReadCache);
    CheckVerifier.newVerifier()
      .withCache(populatedReadCache, writeCache2)
      .addFiles(InputFile.Status.SAME, defaultPackageFile)
      .withCheck(check)
      .verifyNoIssues();

    verify(check, times(0)).scanFile(any());
    verify(check, times(1)).scanWithoutParsing(any());
    assertThat(writeCache2.getData()).containsExactlyInAnyOrderEntriesOf(writeCache.getData());
  }

  @Test
  void caching_no_issue_on_compliant_package() {
    BadPackageNameCheck check1 = new BadPackageNameCheck();
    check1.format = "^[a-zA-Z0-9]*$";
    CheckVerifier.newVerifier()
      .onFile("src/test/files/checks/PACKAGE/BadPackageName.java")
      .withCheck(check1)
      .withCache(readCache, writeCache)
      .verifyNoIssues();

    var check = spy(new BadPackageNameCheck());
    check.format = "^[a-zA-Z0-9]*$";
    var populatedReadCache = new InternalReadCache().putAll(writeCache);
    var writeCache2 = new InternalWriteCache().bind(populatedReadCache);
    CheckVerifier.newVerifier()
      .withCache(populatedReadCache, writeCache2)
      .addFiles(InputFile.Status.SAME, "src/test/files/checks/PACKAGE/BadPackageName.java")
      .withCheck(check)
      .verifyNoIssues();

    verify(check, times(0)).scanFile(any());
    verify(check, times(1)).scanWithoutParsing(any());
  }

  @Test
  void cached_file_can_be_parsed_when_another_scanner_requires_it() {
    String expectedMessage = wholePackageMessage("PACKAGE", DEFAULT_FORMAT);
    CheckVerifier.newVerifier()
      .onFile(NONCOMPLIANT_FILE)
      .withCheck(new BadPackageNameCheck())
      .withCache(readCache, writeCache)
      .verifyIssueOnProject(expectedMessage);

    var check = spy(new BadPackageNameCheck());
    var populatedReadCache = new InternalReadCache().putAll(writeCache);
    var nextWriteCache = new InternalWriteCache().bind(populatedReadCache);
    CheckVerifier.newVerifier()
      .withCache(populatedReadCache, nextWriteCache)
      .addFiles(InputFile.Status.SAME, NONCOMPLIANT_FILE)
      .withChecks(check, new ParsingRequiredScanner())
      .verifyIssueOnProject(expectedMessage);

    verify(check).scanWithoutParsing(any());
    verify(check).scanFile(any());
    assertThat(nextWriteCache.getData()).containsExactlyInAnyOrderEntriesOf(writeCache.getData());
  }

  private static String attributionSample(String fileName) {
    return mainCodeSourcesPath("checks/badpackagename/" + fileName);
  }

  private static void assertProjectIssues(BadPackageNameCheck check, String... expectedMessages) {
    var context = ArgumentCaptor.forClass(JavaFileScannerContextForTests.class);
    verify(check).endOfAnalysis(context.capture());
    assertThat(context.getValue().getIssues())
      .extracting(AnalyzerMessage::getMessage)
      .containsExactlyInAnyOrder(expectedMessages);
  }

  private static String expectedMessage(String packageName, String segment) {
    return expectedMessage(packageName, segment, DEFAULT_FORMAT);
  }

  private static String expectedMessage(String packageName, String segment, String format) {
    return "Rename package \"" + packageName + "\": segment \"" + segment + "\" does not match the regular expression '" + format + "'.";
  }

  private static String wholePackageMessage(String packageName, String format) {
    return "Rename package \"" + packageName + "\" to match the regular expression '" + format + "'.";
  }
}
