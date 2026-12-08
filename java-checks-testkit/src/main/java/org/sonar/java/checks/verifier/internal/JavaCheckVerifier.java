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
package org.sonar.java.checks.verifier.internal;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.batch.sensor.cache.ReadCache;
import org.sonar.api.batch.sensor.cache.WriteCache;
import org.sonar.java.SonarComponents;
import org.sonar.java.annotations.VisibleForTesting;
import org.sonar.java.ast.JavaAstScanner;
import org.sonar.java.ast.visitors.CommentLinesVisitor;
import org.sonar.java.caching.DummyCache;
import org.sonar.java.caching.JavaReadCacheImpl;
import org.sonar.java.caching.JavaWriteCacheImpl;
import org.sonar.java.checks.verifier.CheckVerifier;
import org.sonar.java.model.JavaVersionImpl;
import org.sonar.java.reporting.AnalyzerMessage;
import org.sonar.java.reporting.JavaQuickFix;
import org.sonar.java.telemetry.NoOpTelemetry;
import org.sonar.java.telemetry.TelemetryKey;
import org.sonar.java.test.classpath.TestClasspathUtils;
import org.sonar.java.testing.JavaFileScannerContextForTests;
import org.sonar.java.testing.VisitorsBridgeForTests;
import org.sonar.plugins.java.api.JavaFileScanner;
import org.sonar.plugins.java.api.JavaVersion;
import org.sonar.plugins.java.api.caching.CacheContext;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonarsource.analyzer.commons.checks.verifier.MultiFileVerifier;
import org.sonarsource.analyzer.commons.checks.verifier.quickfix.QuickFix;
import org.sonarsource.analyzer.commons.checks.verifier.quickfix.TextEdit;
import org.sonarsource.analyzer.commons.checks.verifier.quickfix.TextSpan;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.sonar.java.checks.verifier.internal.CheckVerifierUtils.CHECK_OR_CHECKS;
import static org.sonar.java.checks.verifier.internal.CheckVerifierUtils.FILE_OR_FILES;
import static org.sonar.java.checks.verifier.internal.CheckVerifierUtils.requiresNonEmpty;
import static org.sonar.java.checks.verifier.internal.CheckVerifierUtils.requiresNonNull;
import static org.sonar.java.checks.verifier.internal.CheckVerifierUtils.requiresNull;

public class JavaCheckVerifier implements CheckVerifier {

  private static final JavaVersion DEFAULT_JAVA_VERSION = new JavaVersionImpl();
  private static final int COMMENT_PREFIX_LENGTH = 2;
  private static final int COMMENT_SUFFIX_LENGTH = 0;

  private JavaCheckVerifier() {
  }

  public static JavaCheckVerifier newInstance() {
    return new JavaCheckVerifier();
  }

  private List<JavaFileScanner> checks = null;
  private List<File> classpath = null;
  private final List<String> jarsToAdd = new ArrayList<>();
  private final List<String> jarsToRemove = new ArrayList<>();
  @VisibleForTesting
  List<File> actualClasspath = null;
  private JavaVersion javaVersion = null;
  private boolean inAndroidContext = false;
  private List<InputFile> files = null;
  private boolean withoutSemantic = false;
  private boolean isCacheEnabled = false;
  private Consumer<CompilationUnitTree> compilationUnitModifier = unused -> {
  };

  @VisibleForTesting
  CacheContext cacheContext = null;
  private ReadCache readCache;
  private WriteCache writeCache;
  private File rootDirectory;

  private VisitorsBridgeForTests scanFiles(List<JavaFileScanner> visitors) {
    JavaVersion actualVersion = javaVersion == null ? DEFAULT_JAVA_VERSION : javaVersion;

    SonarComponents sonarComponents = CheckVerifierUtils.sonarComponents(isCacheEnabled, readCache, writeCache, rootDirectory);
    VisitorsBridgeForTests.Builder visitorsBridgeBuilder = new VisitorsBridgeForTests.Builder(visitors)
      .withJavaVersion(actualVersion)
      .withSonarComponents(sonarComponents)
      .withAndroidContext(inAndroidContext);
    if (!withoutSemantic) {
      setActualClasspath();
      visitorsBridgeBuilder.enableSemanticWithProjectClasspath(actualClasspath);
    }

    JavaAstScanner astScanner = new JavaAstScanner(sonarComponents, new NoOpTelemetry(), TelemetryKey.JAVA_ANALYSIS_MAIN);
    VisitorsBridgeForTests visitorsBridge = visitorsBridgeBuilder.build();
    astScanner.setVisitorBridge(visitorsBridge);

    List<InputFile> filesToParse = files;
    if (isCacheEnabled) {
      visitorsBridge.setCacheContext(cacheContext);
      filesToParse = astScanner.scanWithoutParsing(files).get(false);
    }
    astScanner.scanForTesting(filesToParse, compilationUnitModifier);

    return visitorsBridge;
  }

  private MultiFileVerifier createVerifier() {
    MultiFileVerifier verifier = MultiFileVerifier.create(Paths.get(files.get(0).uri()), UTF_8);

    List<JavaFileScanner> visitors = new ArrayList<>(checks);
    CommentLinesVisitor commentLinesVisitor = new CommentLinesVisitor();
    visitors.add(commentLinesVisitor);

    VisitorsBridgeForTests visitorsBridge = scanFiles(visitors);

    addComments(verifier, commentLinesVisitor);

    for (var fileScannerContext : visitorsBridge.testContexts()) {
      addIssues(fileScannerContext, verifier);
    }

    JavaFileScannerContextForTests testModuleScannerContext = visitorsBridge.lastCreatedModuleContext();
    if (testModuleScannerContext != null) {
      addIssues(testModuleScannerContext, verifier);
    }

    return verifier;
  }

  private void setActualClasspath() {
    List<File> newClasspath = classpath == null ? new ArrayList<>(TestClasspathUtils.DEFAULT_MODULE.getClassPath()) : classpath;
    jarsToRemove.forEach(f -> newClasspath.removeIf(file -> file.getName().contains(f)));
    newClasspath.addAll(TestClasspathUtils.getTestJars(jarsToAdd));
    actualClasspath = Collections.unmodifiableList(newClasspath);
  }

  private static void addIssues(JavaFileScannerContextForTests scannerContext, MultiFileVerifier verifier) {
    scannerContext.getIssues().forEach(issue -> {
      if (!issue.getInputComponent().isFile()) {
        return;
      }
      Path path = ((InternalInputFile) issue.getInputComponent()).path();
      String issueMessage = issue.getMessage();
      AnalyzerMessage.TextSpan textSpan = issue.primaryLocation();
      MultiFileVerifier.Issue verifierIssue;
      if (textSpan != null) {
        verifierIssue = getIssueForTextSpan(verifier, textSpan, path, issueMessage);
      } else if (issue.getLine() != null) {
        verifierIssue = verifier.reportIssue(path, issueMessage).onLine(issue.getLine());
      } else {
        verifierIssue = verifier.reportIssue(path, issueMessage).onFile();
      }

      var quickfixes = scannerContext.getQuickFixes().get(textSpan);
      if (quickfixes != null) {
        for (var qf : quickfixes) {
          verifierIssue = verifierIssue.addQuickFix(convertQuickFix(qf));
        }
      }

      List<AnalyzerMessage> secondaries = issue.flows.stream().map(l -> l.isEmpty() ? null : l.get(0)).filter(Objects::nonNull).toList();
      MultiFileVerifier.Issue finalVerifierIssue = verifierIssue;
      secondaries.forEach(secondary -> addSecondary(path, finalVerifierIssue, secondary));
    });
  }

  private static MultiFileVerifier.Issue getIssueForTextSpan(MultiFileVerifier verifier, AnalyzerMessage.TextSpan textSpan, Path path, String issueMessage) {
    MultiFileVerifier.Issue verifierIssue;
    if (textSpan.endCharacter < 0) {
      // Sometimes we create a textspan with endCharacter < 0 to raise an issue on the line.
      verifierIssue = verifier.reportIssue(path, issueMessage).onLine(textSpan.startLine);
    } else {
      verifierIssue = verifier.reportIssue(path, issueMessage)
        .onRange(textSpan.startLine, textSpan.startCharacter + 1, textSpan.endLine, textSpan.endCharacter);
    }
    return verifierIssue;
  }

  private static QuickFix convertQuickFix(JavaQuickFix javaQuickFix) {
    return QuickFix.newQuickFix(javaQuickFix.getDescription())
      .addTextEdits(javaQuickFix.getTextEdits().stream()
        .map(te -> TextEdit.replaceTextSpan(convertTextSpan(te.getTextSpan()), convertReplacement(te.getReplacement()))).toList())
      .build();
  }

  private static TextSpan convertTextSpan(AnalyzerMessage.TextSpan textSpan) {
    return new TextSpan(textSpan.startLine, textSpan.startCharacter + 1, textSpan.endLine, textSpan.endCharacter + 1);
  }

  private static String convertReplacement(String replacement) {
    return replacement.replace("\n", "\\n");
  }

  private static void addSecondary(Path path, MultiFileVerifier.Issue issue, AnalyzerMessage secondary) {
    AnalyzerMessage.TextSpan textSpan = secondary.primaryLocation();
    issue.addSecondary(path, textSpan.startLine, textSpan.startCharacter + 1, textSpan.endLine, textSpan.endCharacter, secondary.getMessage());
  }

  private static void addComments(MultiFileVerifier singleFileVerifier, CommentLinesVisitor commentLinesVisitor) {
    commentLinesVisitor.getSyntaxTrivia().keySet()
      .forEach(path -> commentLinesVisitor.getSyntaxTrivia().get(path).stream()
        .sorted(Comparator.comparingInt(t -> t.range().start().line()))
        .forEach(trivia -> singleFileVerifier.addComment(
          path,
          trivia.range().start().line(),
          trivia.range().start().column(),
          trivia.comment(),
          COMMENT_PREFIX_LENGTH,
          COMMENT_SUFFIX_LENGTH)));
  }

  @Override
  public CheckVerifier withCheck(JavaFileScanner check) {
    requiresNull(checks, CHECK_OR_CHECKS);
    this.checks = Collections.singletonList(check);
    return this;
  }

  @Override
  public CheckVerifier withChecks(JavaFileScanner... checks) {
    requiresNull(this.checks, CHECK_OR_CHECKS);
    requiresNonEmpty(Arrays.asList(checks), "check");
    this.checks = Arrays.asList(checks);
    return this;
  }

  @Override
  public CheckVerifier withClassPath(Collection<File> classpath) {
    requiresNull(this.classpath, "classpath");
    this.classpath = new ArrayList<>(classpath);
    return this;
  }

  @Override
  public CheckVerifier addJarsToClasspath(String... jarsToAdd) {
    this.jarsToAdd.addAll(Arrays.asList(jarsToAdd));
    return this;
  }

  @Override
  public CheckVerifier removeJarsFromClasspath(String... jarsToRemove) {
    this.jarsToRemove.addAll(Arrays.asList(jarsToRemove));
    return this;
  }

  @Override
  public CheckVerifier withJavaVersion(int javaVersionAsInt) {
    requiresNull(javaVersion, "java version");
    return withJavaVersion(javaVersionAsInt, false);
  }

  @Override
  public CheckVerifier withJavaVersion(int javaVersionAsInt, boolean enablePreviewFeatures) {
    requiresNull(javaVersion, "java version");
    if (enablePreviewFeatures && javaVersionAsInt != JavaVersionImpl.MAX_SUPPORTED) {
      var message = String.format(
        "Preview features can only be enabled when the version == latest supported Java version (%d != %d)",
        javaVersionAsInt,
        JavaVersionImpl.MAX_SUPPORTED);
      throw new IllegalArgumentException(message);
    }
    this.javaVersion = new JavaVersionImpl(javaVersionAsInt, enablePreviewFeatures);
    return this;
  }

  @Override
  public CheckVerifier withinAndroidContext(boolean inAndroidContext) {
    this.inAndroidContext = inAndroidContext;
    return this;
  }

  @Override
  public CheckVerifier onFile(String filename) {
    requiresNull(files, FILE_OR_FILES);
    return onFiles(Collections.singletonList(filename));
  }

  @Override
  public CheckVerifier onFiles(String... filenames) {
    List<String> asList = Arrays.asList(filenames);
    requiresNonEmpty(asList, "file");
    return onFiles(asList);
  }

  @Override
  public CheckVerifier onFiles(Collection<String> filenames) {
    requiresNull(files, FILE_OR_FILES);
    requiresNonEmpty(filenames, "file");
    this.files = new ArrayList<>();
    return addFiles(InputFile.Status.SAME, filenames);
  }

  @Override
  public CheckVerifier addFiles(InputFile.Status status, String... filenames) {
    return addFiles(status, Arrays.asList(filenames));
  }

  @Override
  public CheckVerifier addFiles(InputFile.Status status, Collection<String> filenames) {
    requiresNonEmpty(filenames, "file");
    if (this.files == null) {
      this.files = new ArrayList<>(filenames.size());
    }

    var filesToAdd = filenames.stream()
      .map(name -> InternalInputFile.inputFile("", new File(name), status))
      .toList();

    var filesToAddStrings = filesToAdd.stream().map(Object::toString).toList();

    this.files.forEach(inputFile -> {
      if (filesToAddStrings.contains(inputFile.toString())) {
        throw new IllegalArgumentException("File " + inputFile + " was already added.");
      }
    });

    this.files.addAll(filesToAdd);

    return this;
  }

  @Override
  public CheckVerifier withoutSemantic() {
    this.withoutSemantic = true;
    return this;
  }

  @Override
  public CheckVerifier withCache(@Nullable ReadCache readCache, @Nullable WriteCache writeCache) {
    this.isCacheEnabled = true;
    this.readCache = readCache;
    this.writeCache = writeCache;
    this.cacheContext = new InternalCacheContext(
      true,
      readCache == null ? new DummyCache() : new JavaReadCacheImpl(readCache),
      writeCache == null ? new DummyCache() : new JavaWriteCacheImpl(writeCache));
    return this;
  }

  @Override
  public CheckVerifier withProjectLevelWorkDir(String rootDirectory) {
    this.rootDirectory = new File(rootDirectory);
    return this;
  }

  @Override
  public CheckVerifier withCompilationUnitModifier(Consumer<CompilationUnitTree> compilationUnitModifier) {
    this.compilationUnitModifier = compilationUnitModifier;
    return this;
  }

  @Override
  public void verifyIssues() {
    requiresNonNull(checks, CHECK_OR_CHECKS);
    requiresNonNull(files, FILE_OR_FILES);
    Path source = Paths.get(files.get(0).uri());
    Path sarif = sarifPath(source);
    if (Files.exists(sarif) || (Boolean.getBoolean("sonar.java.checks.generateSarif") && source.getFileName().toString().endsWith("Sample.java"))) {
      if (Boolean.getBoolean("sonar.java.checks.validateInline")) {
        createVerifier().assertOneOrMoreIssues();
      }
      SarifIssueVerifier.verify(sarif, source, scanFiles(new ArrayList<>(checks)));
      return;
    }
    createVerifier().assertOneOrMoreIssues();
  }

  @Override
  public void verifyIssueOnFile(String expectedIssueMessage) {
    requiresNonNull(checks, CHECK_OR_CHECKS);
    requiresNonNull(files, FILE_OR_FILES);
    createVerifier().assertOneOrMoreIssues();
  }

  @Override
  public void verifyIssueOnProject(String expectedIssueMessage) {
    requiresNonNull(checks, CHECK_OR_CHECKS);
    requiresNonNull(files, FILE_OR_FILES);

    VisitorsBridgeForTests visitorsBridge = scanFiles(new ArrayList<>(checks));

    var issues = new ArrayList<AnalyzerMessage>();
    for (var fileScannerContext : visitorsBridge.testContexts()) {
      issues.addAll(fileScannerContext.getIssues());
    }
    JavaFileScannerContextForTests testModuleScannerContext = visitorsBridge.lastCreatedModuleContext();
    if (testModuleScannerContext != null) {
      issues.addAll(testModuleScannerContext.getIssues());
    }

    if (issues.size() != 1) {
      String issueNumberMessage = issues.isEmpty() ? "none has been raised" : String.format("%d issues have been raised", issues.size());
      throw new AssertionError("A single issue is expected on the project, but " + issueNumberMessage);
    }
    AnalyzerMessage issue = issues.get(0);
    if (issue.getLine() != null) {
      throw new AssertionError(String.format("Expected an issue directly on project but was raised on line %d", issue.getLine()));
    }
    if (issue.getInputComponent().isFile()) {
      throw new AssertionError("Expected the issue to be raised at project level, not at file level");
    }
    if (!expectedIssueMessage.equals(issue.getMessage())) {
      throw new AssertionError(String.format("Expected the issue message to be:%n\t\"%s\"%nbut was:%n\t\"%s\"", expectedIssueMessage, issue.getMessage()));
    }
  }

  @Override
  public void verifyNoIssues() {
    requiresNonNull(checks, CHECK_OR_CHECKS);
    requiresNonNull(files, FILE_OR_FILES);
    createVerifier().assertNoIssuesRaised();
    Path source = Paths.get(files.get(0).uri());
    Path sarif = sarifPath(source);
    if (Files.exists(sarif) || (Boolean.getBoolean("sonar.java.checks.generateSarif") && source.getFileName().toString().endsWith("Sample.java"))) {
      SarifIssueVerifier.verify(sarif, source, scanFiles(new ArrayList<>(checks)));
    }
  }

  @Override
  public void verifyAnalysisSucceeds() {
    requiresNonNull(checks, CHECK_OR_CHECKS);
    requiresNonNull(files, FILE_OR_FILES);
    createVerifier();
  }

  private static Path sarifPath(Path source) {
    String test = StackWalker.getInstance().walk(frames -> frames
      .filter(frame -> frame.getClassName().endsWith("Test"))
      .map(frame -> frame.getClassName().substring(frame.getClassName().lastIndexOf('.') + 1) + "." + frame.getMethodName() + ".L" + frame.getLineNumber())
      .findFirst()
      .orElse("expected"));
    String name = source.getFileName().toString();
    String base = name.endsWith(".java") ? name.substring(0, name.length() - 5) : name;
    return source.resolveSibling(base + "." + test + ".sarif");
  }

}
