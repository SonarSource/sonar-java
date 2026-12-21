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
package com.sonar.it.java.suite;

import com.sonar.orchestrator.build.MavenBuild;
import com.sonar.orchestrator.junit4.OrchestratorRule;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.sonarqube.ws.Common.Severity;
import org.sonarqube.ws.Issues.Issue;

import static com.sonar.it.java.suite.JavaTestSuite.getMeasureAsDouble;
import static com.sonar.it.java.suite.JavaTestSuite.getMeasureAsInteger;
import static org.assertj.core.api.Assertions.assertThat;

public class DuplicationTest {

  private static final String DUPLICATION_PROJECT_KEY = "org.sonarsource.it.projects:test-duplications";

  @ClassRule
  public static OrchestratorRule orchestrator = JavaTestSuite.ORCHESTRATOR;

  @BeforeClass
  public static void analyzeProject() {
    MavenBuild build = TestUtils.createMavenBuild()
      .setPom(TestUtils.projectPom("test-duplications")).setCleanPackageSonarGoals();

    TestUtils.provisionProject(orchestrator, DUPLICATION_PROJECT_KEY, "test-duplications", "java", "duplications");
    orchestrator.executeBuild(build);
  }

  @Test
  public void duplication_should_be_computed_by_SQ() {
    assertThat(getMeasureAsDouble(DUPLICATION_PROJECT_KEY, "duplicated_lines_density")).isEqualTo(39.6);
    assertThat(getMeasureAsInteger(DUPLICATION_PROJECT_KEY, "duplicated_lines")).isEqualTo(36);
    assertThat(getMeasureAsInteger(DUPLICATION_PROJECT_KEY, "duplicated_files")).isEqualTo(2);
    assertThat(getMeasureAsInteger(DUPLICATION_PROJECT_KEY, "duplicated_blocks")).isEqualTo(2);
  }

  /**
   * The only analysis on a real server: the scanner tests cannot see what SonarQube computes from the rule metadata and from the report.
   */
  @Test
  public void debt_of_the_issues_should_be_computed_by_SQ() {
    List<Issue> allIssues = TestUtils.issuesForComponent(orchestrator, DUPLICATION_PROJECT_KEY);
    assertThat(allIssues).extracting(Issue::getRule).contains("java:S106");

    List<Issue> issues = allIssues.stream()
      .filter(issue -> issue.getRule().equals("java:S106"))
      .toList();

    assertThat(issues).allSatisfy(issue -> {
      assertThat(issue.getDebt()).isEqualTo("10min");
      assertThat(issue.getSeverity()).isEqualTo(Severity.MAJOR);
    });
  }

  @Test
  public void number_of_lines_should_be_computed_by_SQ() {
    // 36 duplicated lines are 39.6% of the lines
    assertThat(getMeasureAsInteger(DUPLICATION_PROJECT_KEY, "lines")).isEqualTo(91);
  }
}
