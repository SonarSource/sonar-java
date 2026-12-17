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

import com.sonarsource.scanner.integrationtester.dsl.issue.FileLevelIssue;
import com.sonarsource.scanner.integrationtester.dsl.issue.Issue;
import com.sonarsource.scanner.integrationtester.dsl.issue.TextRangeIssue;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class PackageInfoTest {

  @TempDir
  Path tempDir;

  @Test
  void should_detect_package_info_issues() {
    var output = JavaAnalysis.of("package-info", tempDir)
      .withRules("S1228", "S4032")
      .withProperty("sonar.sources", "src/main/java,src/main/other-src")
      .runSuccessfully();

    List<Issue> issues = output.getProject().getAllIssues();
    assertThat(issues).hasSize(3).noneMatch(TextRangeIssue.class::isInstance);

    assertThat(issues).filteredOn(issue -> issue.ruleKey().equals("java:S1228"))
      .hasSize(2)
      .extracting(Issue::message)
      .allMatch(message -> message.matches(".*'org\\.package[12]'.*"));

    assertThat(issues).filteredOn(issue -> issue.ruleKey().equals("java:S4032"))
      .singleElement()
      .isInstanceOf(FileLevelIssue.class)
      .satisfies(issue -> {
        assertThat(issue.message()).isEqualTo("Remove this package.");
        assertThat(((FileLevelIssue) issue).componentPath()).isEqualTo("src/main/other-src/org/package4/package-info.java");
      });
  }
}
