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
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static com.sonar.it.java.scanner.Telemetry.value;
import static org.assertj.core.api.Assertions.assertThat;

class MultiModuleTelemetryTest {

  @TempDir
  Path tempDir;

  @Test
  void test() {
    MavenProjectBuild.compile("multi-module");

    ScannerOutputReader output = JavaAnalysis.of("multi-module", tempDir)
      .withModules("module_a", "module_b")
      .withProperty("sonar.java.source", "8")
      .withProperty("sonar.scanner.app", "ScannerMaven")
      .withAnyRule()
      .runSuccessfully();

    assertThat(value(output, "java.language.version")).isEqualTo("8");
    assertThat(value(output, "java.module_count")).isEqualTo("2");
    assertThat(value(output, "java.scanner_app")).isEqualTo("ScannerMaven");
    assertThat(value(output, "java.is_autoscan")).isEqualTo("false");
    assertThat(value(output, "java.dependency.lombok")).isEqualTo("1.18.30,1.18.38");
  }
}
