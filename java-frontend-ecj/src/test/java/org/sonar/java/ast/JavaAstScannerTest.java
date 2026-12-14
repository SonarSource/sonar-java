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
package org.sonar.java.ast;

import org.sonar.java.jdt.JDTParser;
import com.sonar.sslr.api.RecognitionException;
import com.sonarsource.scanner.engine.sensor.test.fixtures.SensorContextTester;
import com.sonarsource.scanner.engine.sensor.test.fixtures.TestFileSystem;
import com.sonarsource.scanner.engine.sensor.test.fixtures.TestInputFileBuilder;
import java.io.File;
import java.io.InterruptedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.event.Level;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.issue.NoSonarFilter;
import org.sonar.api.testfixtures.log.LogTesterJUnit5;
import org.sonar.java.AnalysisException;
import org.sonar.java.ExceptionHandler;
import org.sonar.java.Measurer;
import org.sonar.java.SonarComponents;
import org.sonar.java.TestUtils;
import org.sonar.java.checks.VisitorThatCanBeSkipped;
import org.sonar.java.classpath.ClasspathForMain;
import org.sonar.java.classpath.ClasspathForTest;
import org.sonar.java.exceptions.ApiMismatchException;
import org.sonar.java.model.JParseResult;
import org.sonar.java.model.JParserTestUtils;
import org.sonar.java.model.JavaTree;
import org.sonar.java.model.JavaVersionImpl;
import org.sonar.java.model.VisitorsBridge;
import org.sonar.java.model.declaration.ClassTreeImpl;
import org.sonar.java.model.expression.IdentifierTreeImpl;
import org.sonar.java.notchecks.VisitorNotInChecksPackage;
import org.sonar.java.telemetry.NoOpTelemetry;
import org.sonar.java.telemetry.Telemetry;
import org.sonar.java.telemetry.TelemetryKey;
import org.sonar.java.testing.ThreadLocalLogTester;
import org.sonar.plugins.java.api.JavaFileScanner;
import org.sonar.plugins.java.api.JavaFileScannerContext;
import org.sonar.plugins.java.api.ModuleScannerContext;
import org.sonar.plugins.java.api.internal.EndOfAnalysis;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.scanner.plugin.api.impl.config.MapSettings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class JavaAstScannerTest {

  public static final InputFile TRIVIAL_COMPILATION_UNIT = TestUtils.inputFile("src/test/resources/AstScannerNoParseError.txt");
  public static final JavaFileScanner PROBLEMATIC_VISITOR = ctx -> {
    throw new StackOverflowError();
  };

  @RegisterExtension
  public ThreadLocalLogTester logTester = new ThreadLocalLogTester().setLevel(Level.DEBUG);

  @RegisterExtension
  public LogTesterJUnit5 globalLogTester = new LogTesterJUnit5().setLevel(Level.DEBUG);

  private SensorContextTester context;

  @BeforeEach
  void setUp() {
    context = SensorContextTester.create(new File(""));
  }

  @Test
  void test_end_of_analysis_should_be_called_once() {
    EndOfAnalysisScanner endOfAnalysisScanner = spy(new EndOfAnalysisScanner());
    scanTwoFilesWithVisitor(endOfAnalysisScanner, false, false);

    verify(endOfAnalysisScanner, times(2)).scanFile(any());
    verify(endOfAnalysisScanner, times(1)).endOfAnalysis(any());
  }

  @Test
  void comments() {
    InputFile inputFile = TestUtils.inputFile("src/test/files/metrics/Comments.java");
    NoSonarFilter noSonarFilter = mock(NoSonarFilter.class);
    JavaAstScanner.scanSingleFileForTests(inputFile, new VisitorsBridge(new Measurer(context, noSonarFilter)), JDTParser::create);
    verify(noSonarFilter).noSonarInFile(inputFile, Collections.singleton(15));
  }

  @Test
  void noSonarLines() {
    InputFile inputFile = TestUtils.inputFile("src/test/files/metrics/NoSonar.java");
    NoSonarFilter noSonarFilter = mock(NoSonarFilter.class);
    JavaAstScanner.scanSingleFileForTests(inputFile, new VisitorsBridge(new Measurer(context, noSonarFilter)), JDTParser::create);
    verify(noSonarFilter).noSonarInFile(inputFile, Collections.singleton(8));
    //No Sonar on tests files
    NoSonarFilter noSonarFilterForTest = mock(NoSonarFilter.class);
    JavaAstScanner.scanSingleFileForTests(inputFile, new VisitorsBridge(new Measurer(context, noSonarFilterForTest).new TestFileMeasurer()), JDTParser::create);
    verify(noSonarFilterForTest).noSonarInFile(inputFile, Collections.singleton(8));
  }

  @Test
  void scan_single_file_with_dumb_file_should_not_fail() {
    InputFile inputFile = TestUtils.emptyInputFile("!!dummy");
    VisitorsBridge visitorsBridge = new VisitorsBridge(null);
    assertThatCode(() -> JavaAstScanner.scanSingleFileForTests(inputFile, visitorsBridge, JDTParser::create))
      .doesNotThrowAnyException();
  }

  @Test
  void scan_single_file_with_dumb_file_should_not_fail_when_not_fail_fast() {
    InputFile inputFile = TestUtils.emptyInputFile("!!dummy");
    assertThatCode(() -> scanSingleFile(inputFile, false))
      .doesNotThrowAnyException();
  }

  @Test
  void scan_single_file_with_dumb_file_should_fail_when_fail_fast() {
    InputFile inputFile = TestUtils.emptyInputFile("!!dummy");
    AnalysisException e = assertThrows(AnalysisException.class, () -> scanSingleFile(inputFile, true));
    assertThat(e).hasMessage("Unable to analyze file : '!!dummy'");
  }

  @Test
  void cleanup_failure_should_preserve_the_analysis_exception_and_telemetry() {
    var analysisFailure = new AnalysisException("Scan failed");
    var cleanupFailure = new IllegalStateException("Cleanup failed");
    var ast = mock(JavaTree.CompilationUnitTreeImpl.class);
    var visitor = mock(VisitorsBridge.class);
    doThrow(analysisFailure).when(visitor).visitFile(ast, false);
    var telemetry = mock(Telemetry.class);
    var scanner = new JavaAstScanner(null, telemetry, TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    scanner.setVisitorBridge(visitor);

    assertThatThrownBy(() -> scanner.simpleScan(TRIVIAL_COMPILATION_UNIT, JParseResult.success(ast), ignored -> {
      throw cleanupFailure;
    })).isSameAs(analysisFailure).hasSuppressedException(cleanupFailure);
    verify(telemetry).aggregateAsCounter(eq(TelemetryKey.JAVA_ANALYSIS_MAIN_EXCEPTIONS_SIZE_CHARS), anyLong());
    verify(telemetry).aggregateAsCounter(eq(TelemetryKey.JAVA_ANALYSIS_MAIN_EXCEPTIONS_TIME_MS), anyLong());
  }

  @Test
  void should_not_fail_whole_analysis_upon_parse_error_and_notify_audit_listeners() {
    FakeAuditListener listener = spy(new FakeAuditListener());
    JavaAstScanner scanner = new JavaAstScanner(null, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    scanner.setVisitorBridge(new VisitorsBridge(listener));

    scanner.scan(Collections.singletonList(TestUtils.inputFile("src/test/resources/AstScannerParseError.txt")));
    verify(listener).processRecognitionException(any(RecognitionException.class));
  }

  @Test
  void should_handle_analysis_cancellation() {
    JavaFileScanner visitor = spy(new JavaFileScanner() {
      @Override
      public void scanFile(JavaFileScannerContext context) {
        JavaAstScannerTest.this.context.setCancelled(true);
      }
    });

    scanTwoFilesWithVisitor(visitor, false, false);

    verify(visitor, times(1))
      .scanFile(any());
    verifyNoMoreInteractions(visitor);
  }

  @Test
  void test_should_use_java_version() {
    scanWithJavaVersion(16, Collections.singletonList(TestUtils.inputFile("src/test/files/metrics/Java15SwitchExpression.java")));
    assertThat(logTester.logs(Level.ERROR)).isEmpty();
  }

  @Test
  void test_do_not_log_fail_parsing_with_incorrect_version() {
    scanWithJavaVersion(8, Collections.singletonList(TestUtils.inputFile("src/test/files/metrics/Java15SwitchExpression.java")));
    assertThat(logTester.logs(Level.ERROR))
      .containsExactlyInAnyOrder(
        "Unable to parse source file : 'src/test/files/metrics/Java15SwitchExpression.java'",
        "Parse error at line 3 column 13: Switch Expressions are supported from Java 14 onwards only");
  }

  @Test
  void ecj_does_not_raise_problems_on_non_compiling_switch_expression() {
    var source = """
      public class File {
        void java15SwitchExpression() {
          int h = 24;
          int i = switch (1) {
            case 2 -> 1;
            default -> 2;
          };
          int j = 42;
        }
      }
      """;
    JavaVersionImpl oldJavaVersionThatDoesNotSupportSwitchExpressions = new JavaVersionImpl(8);

    // BUG in ECJ 3.41: When the Java source version is 8, ECJ incorrectly does not report errors for switch expressions (introduced in later Java versions).
    // But now the bug has been fixed in ECJ 3.42, so the following code throws a RecognitionException as expected.
    assertThatThrownBy(() -> JParserTestUtils.parse(source, oldJavaVersionThatDoesNotSupportSwitchExpressions))
      .isInstanceOf(RecognitionException.class)
      .hasMessage("Parse error at line 4 column 13: Switch Expressions are supported from Java 14 onwards only");
    // Affected tests:
    // - module_info_should_not_be_analyzed_or_change_the_version
    // - remove_info_ro_warning_log_related_to_module_info
    // - test_should_log_fail_parsing_with_incorrect_version
    // Once the ECJ bug is fixed, these tests should be updated to expect logging error.
  }

  @ParameterizedTest
  @ValueSource(classes = {
    InterruptedException.class,
    InterruptedIOException.class,
    CancellationException.class})
  void should_interrupt_analysis_when_specific_exception_are_thrown(Class<? extends Exception> exceptionClass) throws Exception {
    List<InputFile> inputFiles = Collections.singletonList(TestUtils.inputFile("src/test/files/metrics/NoSonar.java"));
    List<JavaFileScanner> visitors = Collections.singletonList(new CheckThrowingException(
      new RecognitionException(42, "interrupted", exceptionClass.getDeclaredConstructor().newInstance())));

    AnalysisException e = assertThrows(AnalysisException.class, () ->
      scanFilesWithVisitors(inputFiles, visitors, -1, false, false));

    assertThat(e)
      .hasMessage("Analysis cancelled")
      .hasCauseInstanceOf(RecognitionException.class);
  }

  @ParameterizedTest
  @ValueSource(classes = {
    InterruptedException.class,
    InterruptedIOException.class,
    CancellationException.class})
  void should_interrupt_analysis_when_specific_exception_are_thrown_as_batch(Class<? extends Exception> exceptionClass) throws Exception {
    List<InputFile> inputFiles = Collections.singletonList(TestUtils.inputFile("src/test/files/metrics/NoSonar.java"));
    List<JavaFileScanner> visitors = Collections.singletonList(new CheckThrowingException(
      new RecognitionException(42, "interrupted", exceptionClass.getDeclaredConstructor().newInstance())));

    AnalysisException e = assertThrows(AnalysisException.class, () ->
      scanFilesWithVisitors(inputFiles, visitors, -1, false, true));

    assertThat(e)
      .hasMessage("Analysis cancelled")
      .hasCauseInstanceOf(RecognitionException.class);
  }

  @Test
  void should_interrupt_analysis_when_is_cancelled() {
    List<InputFile> inputFiles = Collections.singletonList(TestUtils.inputFile("src/test/files/metrics/NoSonar.java"));
    List<JavaFileScanner> visitors = Collections.singletonList(new CheckCancellingAnalysis(context));

    AnalysisException e = assertThrows(AnalysisException.class,
      () -> scanFilesWithVisitors(inputFiles, visitors, -1, false, false));

    assertThat(e)
      .hasMessage("Analysis cancelled")
      .hasCauseInstanceOf(MyCancelException.class);
  }

  @Test
  void should_swallow_log_and_report_checks_exceptions() {
    JavaAstScanner scanner = new JavaAstScanner(null, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    SonarComponents sonarComponent = new SonarComponents(null, context.fileSystem(), null, null, null, null);
    sonarComponent.setSensorContext(context);
    scanner.setVisitorBridge(new VisitorsBridge(Collections.singleton(new CheckThrowingException(new NullPointerException("foo"))), new ArrayList<>(), sonarComponent));
    InputFile scannedFile = TestUtils.inputFile("src/test/resources/AstScannerNoParseError.txt");

    scanner.scan(Collections.singletonList(scannedFile));
    assertThat(logTester.logs(Level.ERROR)).hasSize(1).contains("Unable to run check class org.sonar.java.ast.JavaAstScannerTest$CheckThrowingException -  on file '"
      + scannedFile.toString()
      + "', To help improve the SonarSource Java Analyzer, please report this problem to SonarSource: see https://community.sonarsource.com/");
    logTester.clear();
    scanner.setVisitorBridge(new VisitorsBridge(new AnnotatedCheck(new NullPointerException("foo"))));
    scannedFile = TestUtils.inputFile("src/test/resources/AstScannerParseError.txt");
    scanner.scan(Collections.singletonList(scannedFile));
    assertThat(logTester.logs(Level.ERROR)).hasSize(3).contains("Unable to run check class org.sonar.java.ast.JavaAstScannerTest$AnnotatedCheck - AnnotatedCheck on file '"
      + scannedFile.toString()
      + "', To help improve the SonarSource Java Analyzer, please report this problem to SonarSource: see https://community.sonarsource.com/");
  }

  @Test
  void should_propagate_SOError() {
    JavaAstScanner scanner = new JavaAstScanner(null, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    scanner.setVisitorBridge(new VisitorsBridge(new CheckThrowingSOError()));
    List<InputFile> files = Collections.singletonList(TestUtils.inputFile("src/test/resources/AstScannerNoParseError.txt"));

    assertThatCode(() -> scanner.scan(files))
      .withFailMessage("Should have triggered a StackOverflowError and not reach this point.")
      .isInstanceOf(StackOverflowError.class)
      .hasMessage("boom");

    assertThat(logTester.logs(Level.ERROR))
      .hasSize(1)
      .first().asString()
      .startsWith("A stack overflow error occurred while analyzing file");
  }

  @Test
  void module_info_should_not_be_analyzed_or_change_the_version() {
    scanWithJavaVersion(8,
      Arrays.asList(
        TestUtils.inputFile("src/test/files/metrics/Java15SwitchExpression.java"),
        TestUtils.inputFile("src/test/resources/module-info.java")
      ));

    List<String> logs = globalLogTester.logs(Level.INFO);
    List<String> filteredLogs = TestUtils.filterOutAnalysisProgressLogLines(logs);
    assertThat(filteredLogs).contains("1/1 source file has been analyzed");
    assertThat(filteredLogs.size()).isBetween(3,4);
    assertThat(logTester.logs(Level.ERROR))
      .containsExactlyInAnyOrder(
        "Unable to parse source file : 'src/test/files/metrics/Java15SwitchExpression.java'",
        "Parse error at line 3 column 13: Switch Expressions are supported from Java 14 onwards only");
    assertThat(logTester.logs(Level.WARN))
      // two files, only one log
      .hasSize(1)
      // skipping start of logs which contains path, and depends of OS
      .allMatch(log -> log.endsWith("module-info.java' file with misconfigured Java version."
        + " Please check that property 'sonar.java.source' is correctly configured (currently set to: 8) or exclude 'module-info.java' files from analysis."
        + " Such files only exist in Java9+ projects."));
  }

  @Test
  void remove_info_ro_warning_log_related_to_module_info() {
    logTester.setLevel(Level.ERROR);
    scanWithJavaVersion(8,
      Arrays.asList(
        TestUtils.inputFile("src/test/files/metrics/Java15SwitchExpression.java"),
        TestUtils.inputFile("src/test/resources/module-info.java")
      ));
    assertThat(logTester.logs(Level.INFO)).isEmpty();
    assertThat(logTester.logs(Level.WARN)).isEmpty();
    assertThat(logTester.logs(Level.ERROR))
          .containsExactlyInAnyOrder(
            "Unable to parse source file : 'src/test/files/metrics/Java15SwitchExpression.java'",
            "Parse error at line 3 column 13: Switch Expressions are supported from Java 14 onwards only");
  }

  @Test
  void test_module_info_no_warning_with_recent_java_version() {
    scanWithJavaVersion(16,
      Arrays.asList(
        TestUtils.inputFile("src/test/files/metrics/Java15SwitchExpression.java"),
        TestUtils.inputFile("src/test/resources/module-info.java")
      ));
    assertThat(logTester.logs(Level.ERROR)).isEmpty();
    assertThat(logTester.logs(Level.WARN)).isEmpty();
  }

  @Test
  void test_module_info_no_warning_with_no_version_set() {
    scanWithJavaVersion(-1,
      Arrays.asList(
        TestUtils.inputFile("src/test/files/metrics/Java15SwitchExpression.java"),
        TestUtils.inputFile("src/test/resources/module-info.java")
      ));
    // When the java version is not set, we use the maximum version supported, able to parse module info.
    assertThat(logTester.logs(Level.ERROR)).isEmpty();
    assertThat(logTester.logs(Level.WARN)).isEmpty();
  }

  @Test
  void should_report_analysis_error_in_sonarLint_context_withSQ_6_0() {
    JavaAstScanner scanner = new JavaAstScanner(null, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    FakeAuditListener listener = spy(new FakeAuditListener());
    SonarComponents sonarComponents = mock(SonarComponents.class);
    when(sonarComponents.reportAnalysisError(any(RecognitionException.class), any(InputFile.class))).thenReturn(true);
    scanner.setVisitorBridge(new VisitorsBridge(Collections.singletonList(listener), new ArrayList<>(), sonarComponents));
    scanner.scan(Collections.singletonList(TestUtils.inputFile("src/test/resources/AstScannerParseError.txt")));
    verify(sonarComponents).reportAnalysisError(any(RecognitionException.class), any(InputFile.class));
    verifyNoInteractions(listener);
  }

  @Test
  void skippableVisitors_are_not_used_when_file_is_unchanged() throws ApiMismatchException {
    SonarComponents sonarComponents = mock(SonarComponents.class);
    doReturn(true).when(sonarComponents).canSkipUnchangedFiles();
    doReturn(true).when(sonarComponents).fileCanBeSkipped(any());
    JavaAstScanner jas = new JavaAstScanner(sonarComponents, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);

    VisitorThatCanBeSkipped skippable = spy(new VisitorThatCanBeSkipped());
    VisitorNotInChecksPackage unskippable = spy(new VisitorNotInChecksPackage());
    VisitorsBridge visitorsBridge = new VisitorsBridge(
      List.of(skippable, unskippable),
      Collections.emptyList(),
      sonarComponents
    );
    jas.setVisitorBridge(visitorsBridge);

    InputFile inputFile = new TestInputFileBuilder("class A {}", "file.java").build();
    jas.simpleScan(inputFile, mock(JParseResult.class), ignored -> {});

    verify(skippable, never()).visitNode(any());
    verify(unskippable, times(1)).visitNode(any());
  }

  @Test
  void scanWithoutParsing_returns_the_same_list_of_files_when_the_visitorsBridge_cannot_scan_without_parsing() {
    SonarComponents sonarComponents = mock(SonarComponents.class);
    VisitorsBridge visitorsBridge = mock(VisitorsBridge.class);
    doReturn(false).when(visitorsBridge).scanWithoutParsing(any());
    JavaAstScanner javaAstScanner = new JavaAstScanner(sonarComponents, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    javaAstScanner.setVisitorBridge(visitorsBridge);

    Map<Boolean, List<InputFile>> expectedEmpty = Map.of(
      true, Collections.emptyList(),
      false, Collections.emptyList()
    );
    assertThat(javaAstScanner.scanWithoutParsing(Collections.emptyList())).isEqualTo(expectedEmpty);

    InputFile unsuccessful = mock(InputFile.class);
    Map<Boolean, List<InputFile>> expectedSingle = Map.of(
      true, Collections.emptyList(),
      false, List.of(unsuccessful)
    );
    assertThat(javaAstScanner.scanWithoutParsing(List.of(unsuccessful))).isEqualTo(expectedSingle);
  }

  @Test
  void scanWithoutParsing_filters_out_the_files_that_could_be_successfully_scanned_without_parsing() {
    var successful = mock(InputFile.class);
    var unsuccessful = mock(InputFile.class);
    var files = List.of(successful, unsuccessful, successful);

    VisitorsBridge visitorsBridge = mock(VisitorsBridge.class);
    doReturn(true).when(visitorsBridge).scanWithoutParsing(any());
    doReturn(false).when(visitorsBridge).scanWithoutParsing(unsuccessful);

    JavaAstScanner javaAstScanner = new JavaAstScanner(mock(SonarComponents.class), new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    javaAstScanner.setVisitorBridge(visitorsBridge);

    Map<Boolean, List<InputFile>> actual = javaAstScanner.scanWithoutParsing(files);
    assertThat(actual).hasSize(2);
    assertThat(actual.get(false)).containsExactly(unsuccessful);
    assertThat(actual.get(true)).containsExactly(successful, successful);
  }

  @Test
  void test_modifyCompilationUnit_modify_ast() {

    var check = (JavaFileScanner) scannerContext -> {
      CompilationUnitTree tree = scannerContext.getTree();
      ClassTreeImpl classTree = (ClassTreeImpl) tree.types().get(0);
      assertThat(classTree.simpleName().symbol().isUnknown()).isTrue();
    };

    VisitorsBridge visitorsBridge = new VisitorsBridge(
      List.of(check),
      Collections.emptyList(),
      null);

    JavaAstScanner scanner = new JavaAstScanner(null, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    scanner.setVisitorBridge(visitorsBridge);
    scanner.scanForTesting(Collections.singletonList(TRIVIAL_COMPILATION_UNIT), compilationUnit -> {
      var clazz = (ClassTreeImpl) ((JavaTree.CompilationUnitTreeImpl) compilationUnit).types().get(0);
      assertThat(clazz.simpleName().name()).isEqualTo("C");
      assertThat(clazz.simpleName().symbol().isUnknown()).isFalse();
      IdentifierTreeImpl identifierTree = (IdentifierTreeImpl) clazz.simpleName();
      identifierTree.setSymbol(Symbol.UNKNOWN_SYMBOL);
    });

  }

  @Test
  void test_should_fail_on_stackoverflow_by_default() {
    var files = List.of(TRIVIAL_COMPILATION_UNIT);
    List<JavaFileScanner> visitors = List.of(PROBLEMATIC_VISITOR);

    // Assert that by default, StackOverflowError is propagated
    var emptySettings = new MapSettings();
    assertThrows(StackOverflowError.class, () -> scanFilesWithVisitorsAndContext(files, visitors, emptySettings));
  }

  @Test
  void test_should_not_fail_on_stackoverflow_when_set() {
    // Assert that when configured to not fail on exception, StackOverflowError is swallowed, but logged
    MapSettings settings = new MapSettings().setProperty(SonarComponents.SONAR_FAIL_ON_STACKOVERFLOW, false);
    assertDoesNotThrow(() -> scanFilesWithVisitorsAndContext(List.of(TRIVIAL_COMPILATION_UNIT), List.of(PROBLEMATIC_VISITOR), settings));
    assertThat(logTester.logs(Level.ERROR))
      .containsExactly("A stack overflow error occurred while analyzing file: 'src/test/resources/AstScannerNoParseError.txt'");
  }

  @ParameterizedTest
  @MethodSource("failFastAndFailOnStackOverflowCombinations")
  void assertFailFastWithFailOnStackOverflowInteraction(boolean failFast, boolean failOnSO, boolean shouldFail) {
    MapSettings settings = new MapSettings()
      .setProperty(SonarComponents.FAIL_ON_EXCEPTION_KEY, failFast)
      .setProperty(SonarComponents.SONAR_FAIL_ON_STACKOVERFLOW, failOnSO);
    var files = List.of(TRIVIAL_COMPILATION_UNIT);
    List<JavaFileScanner> visitors = List.of(PROBLEMATIC_VISITOR);

    if (shouldFail) {
      assertThrows(StackOverflowError.class, () -> scanFilesWithVisitorsAndContext(files, visitors, settings));
    } else {
      assertDoesNotThrow(() -> scanFilesWithVisitorsAndContext(files, visitors, settings));
    }
  }

  static List<Object[]> failFastAndFailOnStackOverflowCombinations() {
    return Arrays.asList(new Object[][]{
      {true, true, true},
      {true, false, false},
      {false, true, true},
      {false, false, false}
    });
  }

  @Test
  void test_should_fail_on_stackoverflow_when_sonar_components_null() {
    var files = List.of(TRIVIAL_COMPILATION_UNIT);
    JavaAstScanner scanner = new JavaAstScanner(null, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    VisitorsBridge visitorBridge = new VisitorsBridge(PROBLEMATIC_VISITOR);
    scanner.setVisitorBridge(visitorBridge);
    assertThrows(StackOverflowError.class, () -> scanner.scan(files));
  }

  private void scanSingleFile(InputFile file, boolean failOnException) {
    scanFilesWithVisitors(Collections.singletonList(file), Collections.emptyList(), -1, failOnException, false);
  }

  private void scanTwoFilesWithVisitor(JavaFileScanner visitor, boolean failOnException, boolean autoscanMode) {
    scanFilesWithVisitors(Arrays.asList(
      TestUtils.inputFile("src/test/files/metrics/Classes.java"),
      TestUtils.inputFile("src/test/files/metrics/Methods.java")
    ), Collections.singletonList(visitor),
      -1,
      failOnException,
      autoscanMode);
  }

  private void scanWithJavaVersion(int version, List<InputFile> inputFiles) {
    scanWithJavaVersion(version, inputFiles, Collections.emptyList());
  }

  private void scanWithJavaVersion(int version, List<InputFile> inputFiles, List<JavaFileScanner> visitors) {
    scanFilesWithVisitors(inputFiles, visitors, version, false, false);
  }

  private void scanFilesWithVisitors(List<InputFile> inputFiles, List<JavaFileScanner> visitors,
    int javaVersion, boolean failOnException, boolean autoscanMode) {
    MapSettings settings = new MapSettings()
      .setProperty(SonarComponents.FAIL_ON_EXCEPTION_KEY, failOnException)
      .setProperty(SonarComponents.SONAR_AUTOSCAN, autoscanMode);

    scanFilesWithVisitorsAndContext(inputFiles, visitors, settings, javaVersion);
  }

  private void scanFilesWithVisitorsAndContext(List<InputFile> inputFiles, List<JavaFileScanner> visitors, MapSettings contextMap) {
    scanFilesWithVisitorsAndContext(inputFiles, visitors, contextMap, JavaVersionImpl.MAX_SUPPORTED);
  }

  private void scanFilesWithVisitorsAndContext(List<InputFile> inputFiles, List<JavaFileScanner> visitors, MapSettings contextMap, int javaVersion) {
    context.setSettings(contextMap);
    TestFileSystem fileSystem = context.fileSystem();
    ClasspathForMain classpathForMain = new ClasspathForMain(context.config(), fileSystem);
    ClasspathForTest classpathForTest = new ClasspathForTest(context.config(), fileSystem);
    SonarComponents sonarComponents = new SonarComponents(null, fileSystem, classpathForMain, classpathForTest, null, null);
    sonarComponents.setSensorContext(context);
    JavaAstScanner scanner = new JavaAstScanner(sonarComponents, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN, JDTParser::create);
    VisitorsBridge visitorBridge = new VisitorsBridge(visitors, List.of(), sonarComponents, new JavaVersionImpl(javaVersion));
    scanner.setVisitorBridge(visitorBridge);
    scanner.scan(inputFiles);
  }

  private static class CheckThrowingSOError implements JavaFileScanner {

    @Override
    public void scanFile(JavaFileScannerContext context) {
      throw new StackOverflowError("boom");
    }
  }

  private static class CheckThrowingException implements JavaFileScanner {

    private final RuntimeException exception;

    public CheckThrowingException(RuntimeException e) {
      this.exception = e;
    }

    @Override
    public void scanFile(JavaFileScannerContext context) {
      throw exception;
    }
  }

  private static class CheckCancellingAnalysis implements JavaFileScanner {
    SensorContextTester sensorContext;

    public CheckCancellingAnalysis(SensorContextTester sensorContext) {
      this.sensorContext = sensorContext;
    }

    @Override
    public void scanFile(JavaFileScannerContext context) {
      sensorContext.setCancelled(true);
      throw new MyCancelException();
    }
  }

  @org.sonar.check.Rule(key = "AnnotatedCheck")
  private static class AnnotatedCheck extends CheckThrowingException {
    public AnnotatedCheck(RuntimeException e) {
      super(e);
    }
  }

  private static class MyCancelException extends RuntimeException {
  }

  private static class FakeAuditListener implements JavaFileScanner, ExceptionHandler {

    @Override
    public void processRecognitionException(RecognitionException e) {
      // empty implementation
    }

    @Override
    public void processException(Exception e) {
      // empty implementation
    }

    @Override
    public void scanFile(JavaFileScannerContext context) {
      // empty implementation
    }
  }

  private static class CollectorScanner implements JavaFileScanner {
    List<String> fileNames = new ArrayList<>();
    @Override
    public void scanFile(JavaFileScannerContext context) {
      fileNames.add(context.getInputFile().filename());
    }
  }

  private static class EndOfAnalysisScanner implements JavaFileScanner, EndOfAnalysis {
    @Override
    public void scanFile(JavaFileScannerContext context) {
      // Do nothing
    }

    @Override
    public void endOfAnalysis(ModuleScannerContext context) {
      // Do nothing
    }
  }
}
