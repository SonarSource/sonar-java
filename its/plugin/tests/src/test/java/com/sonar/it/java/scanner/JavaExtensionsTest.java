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

import com.sonar.it.java.suite.TestUtils;
import com.sonarsource.scanner.integrationtester.dsl.issue.Issue;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class JavaExtensionsTest {

  @TempDir
  Path tempDir;

  @Test
  void test() {
    var output = JavaAnalysis.of("java-extension", tempDir)
      .withCustomRulesPlugin(TestUtils.pluginJar("java-extension-plugin"))
      .withRule("java-extension", "example", Map.of())
      .withRule("java-extension", "subscriptionexamplecheck", Map.of())
      .withRule("java-extension", "subscriptionexampletestcheck", Map.of())
      .runSuccessfully();

    // We found issues so the extension rule was properly set.
    List<Issue> issues = output.getProject().getAllIssues();
    assertThat(issues).filteredOn(issue -> issue.ruleKey().equals("java-extension:example")).hasSize(4);
    assertThat(issues).filteredOn(issue -> issue.ruleKey().equals("java-extension:subscriptionexamplecheck")).hasSize(3);
    assertThat(issues).filteredOn(issue -> issue.ruleKey().equals("java-extension:subscriptionexampletestcheck")).hasSize(1);
  }
}
