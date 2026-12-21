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
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class SuppressWarningTest {

  @TempDir
  Path tempDir;

  @Test
  void suppressWarnings_nosonar() {
    var output = JavaAnalysis.of("suppress-warnings", tempDir)
      .withRules("S1197", "S3518")
      .withRule("java-extension", "example", Map.of())
      .withCustomRulesPlugin(TestUtils.pluginJar("java-extension-plugin"))
      .runSuccessfully();

    assertThat(output.getProject().getAllIssues()).hasSize(5);
  }

  // NOTE: This test is currently disabled due to SONARJAVA-4553.
  // Even when SONARJAVA-4553 is fixed, we cannot simply re-enable the test, as it will fail for other reasons:
  //   - PMD does not seem to support Java 17 (to be confirmed)
  //   - The PMD plugin is not compatible with on-demand plugin downloading
  // It may be easier to rely on a simple internal plugin for testing suppression of issues from other analyzers.
  @Test
  @Disabled("temporarily ignored until SONARJAVA-4553 is fixed")
  void suppressWarnings_also_supress_issues_of_other_analyzers() {
    var output = JavaAnalysis.of("suppress-warnings-pmd", tempDir)
      .withAnyRule()
      .runSuccessfully();

    assertThat(output.getProject().getAllIssues()).hasSize(3);
  }
}
