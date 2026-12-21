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
import com.sonarsource.scanner.integrationtester.dsl.ScannerOutputReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static com.sonar.it.java.scanner.Telemetry.javaEntries;
import static com.sonar.it.java.suite.TestUtils.patternWithLiteralDot;
import static org.assertj.core.api.Assertions.assertThat;

class JspTest {

  private static final String PROJECT = "servlet-jsp";

  @TempDir
  Path tempDir;

  @Test
  void should_transpile_jsp() throws IOException {
    MavenProjectBuild.compile(PROJECT);

    ScannerOutputReader output = JavaAnalysis.of(PROJECT, tempDir)
      .withMavenOutputs()
      .withLanguage("jsp", "JSP", ".jsp,.jspf,.jspx")
      .withCustomRulesPlugin(TestUtils.pluginJar("java-extension-plugin"))
      .withRule("java-extension", "jspcheck", Map.of())
      .withProperty("sonar.sources", "src/main/java,src/main/webapp")
      .withProperty("sonar.java.source", "8")
      .runSuccessfully();

    assertThat(Files.readAllLines(ruleOutput("visit.txt"))).containsExactlyInAnyOrder("GreetingServlet extends javax.servlet.http.HttpServlet",
      "org.apache.jsp.views.greeting_jsp extends org.apache.jasper.runtime.HttpJspBase",
      "org.apache.jsp.index_jsp extends org.apache.jasper.runtime.HttpJspBase",
      "org.apache.jsp.views.include_jsp extends org.apache.jasper.runtime.HttpJspBase",
      "org.apache.jsp.views.test_005finclude_jsp extends org.apache.jasper.runtime.HttpJspBase");
    assertThat(Files.readAllLines(ruleOutput("JspCodeCheck.txt"))).containsExactlyInAnyOrder("index.jsp 1:6",
      "include.jsp 3:3",
      "test_include.jsp 7:7");

    // size of the generated files varies depending on the environment line endings
    assertThat(javaEntries(output))
      .matches(patternWithLiteralDot("""
        java.analysis.generated.success.size_chars: \\d{5}
        java.analysis.generated.success.time_ms: \\d+
        java.analysis.generated.success.type_error_count: 0
        java.analysis.main.success.size_chars: 969
        java.analysis.main.success.time_ms: \\d+
        java.analysis.main.success.type_error_count: 0
        java.analysis.test.success.size_chars: 20
        java.analysis.test.success.time_ms: \\d+
        java.analysis.test.success.type_error_count: 0
        java.dependency.lombok: absent
        java.dependency.spring-boot: absent
        java.dependency.spring-web: absent
        java.is_autoscan: false
        java.language.version: 8
        java.module_count: 1
        """));
  }

  /**
   * The custom rule writes in the working directory of the analysis.
   */
  private Path ruleOutput(String fileName) throws IOException {
    try (Stream<Path> files = Files.walk(tempDir)) {
      List<Path> found = files.filter(path -> path.getFileName().toString().equals(fileName)).toList();
      assertThat(found).as(fileName).hasSize(1);
      return found.get(0);
    }
  }
}
