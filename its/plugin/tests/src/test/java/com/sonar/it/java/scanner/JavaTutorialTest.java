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
package com.sonar.it.java.scanner;

import com.sonarsource.scanner.integrationtester.dsl.ScannerOutputReader;
import com.sonarsource.scanner.integrationtester.dsl.issue.Issue;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.java.test.classpath.TestClasspathUtils;

import static com.sonar.it.java.scanner.Telemetry.javaEntries;
import static com.sonar.it.java.suite.TestUtils.patternWithLiteralDot;
import static org.assertj.core.api.Assertions.assertThat;

class JavaTutorialTest {

  private static final String PROJECT = "java-tutorial";
  private static final List<String> TUTORIAL_RULES = List.of("AvoidAnnotation", "AvoidBrandInMethodNames", "AvoidMethodDeclaration", "AvoidSuperClass", "AvoidTreeList",
    "MyCustomSubscriptionRule", "SpringControllerRequestMappingEntity");

  @TempDir
  Path tempDir;

  @BeforeAll
  static void compileProject() {
    MavenProjectBuild.compile(PROJECT);
  }

  @Test
  void test() {
    executeAndAssertAnalysis(tutorialAnalysis());
  }

  @Test
  void test_as_batch_mode() {
    executeAndAssertAnalysis(tutorialAnalysis().withProperty("sonar.java.experimental.batchModeSizeInKB", "8000"));
  }

  private JavaAnalysis tutorialAnalysis() {
    JavaAnalysis analysis = JavaAnalysis.of(PROJECT, tempDir)
      .withMavenOutputs()
      .withProperty("sonar.java.source", "17")
      .withCustomRulesPlugin(TestClasspathUtils.findModuleJarPath("../../../docs/java-custom-rules-example").toFile());
    TUTORIAL_RULES.forEach(rule -> analysis.withRule("mycompany-java", rule, Map.of()));
    // the default value of a rule parameter is set by the server, not by the rule
    analysis.withRule("mycompany-java", "SecurityAnnotationMandatory", Map.of("name", "MySecurityAnnotation"));
    return analysis;
  }

  private static void executeAndAssertAnalysis(JavaAnalysis analysis) {
    ScannerOutputReader output = analysis.runSuccessfully();

    List<Issue> issues = output.getProject().getAllIssues();
    assertThat(issues).hasSize(31);

    assertThat(issuesForRule(issues, "mycompany-java:AvoidTreeList")).hasSize(2);
    assertThat(issuesForRule(issues, "mycompany-java:AvoidMethodDeclaration")).hasSize(24);
    assertThat(issuesForRule(issues, "mycompany-java:AvoidBrandInMethodNames")).hasSize(2);
    assertThat(issuesForRule(issues, "mycompany-java:SecurityAnnotationMandatory")).hasSize(2);
    assertThat(issuesForRule(issues, "mycompany-java:SpringControllerRequestMappingEntity")).hasSize(1);

    assertThat(javaEntries(output))
      .matches(patternWithLiteralDot("""
        java.analysis.main.success.size_chars: \\d{4}
        java.analysis.main.success.time_ms: \\d+
        java.analysis.main.success.type_error_count: 0
        java.dependency.lombok: absent
        java.dependency.spring-boot: absent
        java.dependency.spring-web: 5.3.18
        java.is_autoscan: false
        java.language.version: 17
        java.module_count: 1
        java.spring.bean_count: \\d+
        java.spring.bean_name_count: \\d+
        java.spring.component_scan_package_count: \\d+
        java.spring.context_checks_time_ms: \\d+
        java.spring.context_model_gathering_time_ms: \\d+
        java.spring.context_model_size_bytes: \\d+
        java.spring.injection_point_count: \\d+
        """));
  }

  private static List<Issue> issuesForRule(List<Issue> issues, String key) {
    return issues.stream().filter(issue -> issue.ruleKey().equals(key)).toList();
  }
}
