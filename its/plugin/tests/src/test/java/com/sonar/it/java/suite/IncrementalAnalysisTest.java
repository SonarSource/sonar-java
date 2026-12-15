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

import com.sonar.orchestrator.build.BuildResult;
import com.sonar.orchestrator.build.MavenBuild;
import com.sonar.orchestrator.junit4.OrchestratorRule;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.ClassRule;
import org.junit.Test;
import org.sonarqube.ws.Issues.Issue;
import org.sonarqube.ws.client.issues.SearchRequest;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class IncrementalAnalysisTest {

  private static final String PROJECT_KEY_PREFIX = "org.sonarsource.it.projects:incremental-analysis-";
  private static final String MAIN_BRANCH = "main";
  private static final String CAN_SKIP_UNCHANGED_FILES_LOG = "The Java analyzer is running in a context where unchanged files can be skipped.";
  private static final Pattern FILES_LEVERAGED_FROM_CACHE = Pattern.compile(
    "The Java analyzer was able to leverage cached data from previous analyses for (\\d+) out of (\\d+) files\\.");

  @ClassRule
  public static OrchestratorRule orchestrator = JavaTestSuite.ORCHESTRATOR;

  @Test
  public void unchanged_files_are_leveraged_from_cache_in_pull_requests() {
    String projectKey = provisionProject("cache");
    BuildResult mainResult = orchestrator.executeBuild(mainBranchBuild(projectKey, "main"));
    assertThat(cacheUsage(mainResult).fromCache())
      .as("The first analysis of the main branch has no previous analysis to leverage")
      .isZero();

    BuildResult prResult = orchestrator.executeBuild(pullRequestBuild(projectKey, "pr-one-file-changed", "one-file-changed"));

    assertThat(prResult.getLogs()).contains(CAN_SKIP_UNCHANGED_FILES_LOG);
    CacheUsage usage = cacheUsage(prResult);
    assertThat(usage.total()).isEqualTo(5);
    assertThat(usage.fromCache()).isEqualTo(4);
  }

  @Test
  public void project_level_rule_reports_issues_on_cached_files_once_the_threshold_is_crossed() {
    String projectKey = provisionProject("project-level-rule");
    orchestrator.executeBuild(mainBranchBuild(projectKey, "main"));
    assertThat(issuesOnMainBranch(projectKey)).as("S8694 is suppressed: more than 80% of usages are int literals").isEmpty();

    BuildResult result = orchestrator.executeBuild(mainBranchBuild(projectKey, "below-threshold-two-files-changed"));

    assertThat(cacheUsage(result).fromCache()).as("Only the 2 changed files are analyzed again").isEqualTo(3);
    List<Issue> issues = issuesOnMainBranch(projectKey);
    assertThat(issues).extracting(Issue::getRule).isNotEmpty().containsOnly("java:S8694");
    assertThat(issues)
      .as("Issues are also reported in the 3 files restored from the cache")
      .extracting(Issue::getComponent)
      .containsOnly(
        projectKey + ":src/main/java/example/AppointmentService.java",
        projectKey + ":src/main/java/example/CalendarUtils.java",
        projectKey + ":src/main/java/example/EventScheduler.java",
        projectKey + ":src/main/java/example/HolidayChecker.java",
        projectKey + ":src/main/java/example/ReportGenerator.java");
  }

  private static String provisionProject(String name) {
    String projectKey = PROJECT_KEY_PREFIX + name;
    TestUtils.provisionProject(orchestrator, projectKey, projectKey, "java", "incremental-analysis");
    return projectKey;
  }

  private static MavenBuild mainBranchBuild(String projectKey, String projectDir) {
    return incrementalBuild(projectKey, projectDir)
      .setProperty("sonar.branch.name", MAIN_BRANCH);
  }

  private static MavenBuild pullRequestBuild(String projectKey, String projectDir, String pullRequestKey) {
    return incrementalBuild(projectKey, projectDir)
      .setProperty("sonar.pullrequest.key", pullRequestKey)
      .setProperty("sonar.pullrequest.branch", pullRequestKey)
      .setProperty("sonar.pullrequest.base", MAIN_BRANCH);
  }

  private static MavenBuild incrementalBuild(String projectKey, String projectDir) {
    return TestUtils.createMavenBuild()
      .setPom(TestUtils.projectPom("incremental-analysis/" + projectDir))
      .setCleanPackageSonarGoals()
      .setProperty("sonar.projectKey", projectKey)
      .setProperty("sonar.scm.provider", "git")
      .setProperty("sonar.scm.disabled", "false")
      .setProperty("sonar.java.skipUnchanged", "true")
      .setProperty("sonar.analysisCache.enabled", "true");
  }

  private static List<Issue> issuesOnMainBranch(String projectKey) {
    return TestUtils.newWsClient(orchestrator).issues()
      .search(new SearchRequest().setComponentKeys(singletonList(projectKey)).setBranch(MAIN_BRANCH))
      .getIssuesList();
  }

  private static CacheUsage cacheUsage(BuildResult result) {
    Matcher matcher = FILES_LEVERAGED_FROM_CACHE.matcher(result.getLogs());
    int fromCache = 0;
    int total = 0;
    while (matcher.find()) {
      fromCache += Integer.parseInt(matcher.group(1));
      total += Integer.parseInt(matcher.group(2));
    }
    return new CacheUsage(fromCache, total);
  }

  private record CacheUsage(int fromCache, int total) {
  }
}
