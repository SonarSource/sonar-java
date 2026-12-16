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
package org.sonar.java.it.naming;

import com.sonarsource.scanner.integrationtester.dsl.issue.ProjectIssue;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.sonar.java.it.ScannerIntegrationAbstractTest;

import static org.assertj.core.api.Assertions.assertThat;

class BadPackageNameCrossModuleTest extends ScannerIntegrationAbstractTest {

  private static final Path PROJECT = Path.of("bad-package-names");
  private static final String RULE_KEY = "S120";
  private static final String DEFAULT_FORMAT = "^[a-z_]+(\\.[a-z_][a-z0-9_]*)*$";

  @Test
  void reports_each_offending_package_once_per_module() {
    var ancestorIssue = issue("a.B", "B", DEFAULT_FORMAT);
    assertThat(analyzeProjectIssues(PROJECT, RULE_KEY, Map.of()))
      .containsExactlyInAnyOrder(ancestorIssue, ancestorIssue, issue("a.B.C", "C", DEFAULT_FORMAT), issue("com.Example", "Example", DEFAULT_FORMAT));
  }

  @Test
  void applies_the_configured_format() {
    String format = "^[a-z_]+(\\.[a-zB_][a-z0-9_]*)*$";
    assertThat(analyzeProjectIssues(PROJECT, RULE_KEY, Map.of("format", format)))
      .containsExactlyInAnyOrder(issue("a.B.C", "C", format), issue("com.Example", "Example", format));
  }

  private static ProjectIssue issue(String packageName, String segment, String format) {
    return new ProjectIssue("java:" + RULE_KEY,
      "Rename package \"" + packageName + "\": segment \"" + segment + "\" does not match the regular expression '" + format + "'.");
  }
}
