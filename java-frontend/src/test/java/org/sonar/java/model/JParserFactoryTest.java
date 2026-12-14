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
package org.sonar.java.model;

import com.sonarsource.scanner.engine.sensor.test.fixtures.TestInputFileBuilder;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.java.JavaFrontend;
import org.sonar.java.Measurer;
import org.sonar.java.SonarComponents;
import org.sonar.java.jdt.JDTParser;
import org.sonar.java.telemetry.NoOpTelemetry;
import org.sonar.plugins.java.api.JavaResourceLocator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JParserFactoryTest {

  @Test
  void default_create_uses_standard_options() {
    List<Object> captured = new ArrayList<>();
    JParserFactory factory = (mode, version, classpath, ignoreSplit, useRelease) -> {
      captured.add(mode);
      captured.add(version);
      captured.add(classpath);
      captured.add(ignoreSplit);
      captured.add(useRelease);
      return JDTParser.create(mode, version, classpath, ignoreSplit, useRelease);
    };
    List<File> classpath = List.of();
    JavaVersionImpl version = new JavaVersionImpl(17);

    JParser parser = factory.create(JParser.Mode.BATCH, version, classpath);

    assertThat(parser).isNotNull();
    assertThat(captured).containsExactly(JParser.Mode.BATCH, version, classpath, false, true);
  }

  @Test
  void parse_delegates_to_given_factory(@TempDir Path tempDir) {
    List<JParser.Mode> modes = new ArrayList<>();
    JParserFactory factory = (mode, version, classpath, ignoreSplit, useRelease) -> {
      modes.add(mode);
      return JDTParser.create(mode, version, classpath, ignoreSplit, useRelease);
    };
    InputFile inputFile = new TestInputFileBuilder("module", "A.java")
      .setModuleBaseDir(tempDir)
      .setCharset(StandardCharsets.UTF_8)
      .setContents("class A {}")
      .build();

    JavaTree.CompilationUnitTreeImpl tree = JParser.parse(inputFile, List.of(), new JavaVersionImpl(17), factory);

    assertThat(tree.types()).hasSize(1);
    assertThat(modes).containsExactly(JParser.Mode.FILE_BY_FILE);
  }

  @Test
  void with_parser_factory_returns_frontend() {
    SonarComponents sonarComponents = mock(SonarComponents.class);
    when(sonarComponents.isSonarLintContext()).thenReturn(true);
    when(sonarComponents.getJavaClasspath()).thenReturn(List.of());
    when(sonarComponents.getJavaTestClasspath()).thenReturn(List.of());
    when(sonarComponents.getJspClasspath()).thenReturn(List.of());
    when(sonarComponents.testChecks()).thenReturn(List.of());
    when(sonarComponents.jspChecks()).thenReturn(List.of());
    JavaFrontend frontend = new JavaFrontend(new JavaVersionImpl(17), sonarComponents, mock(Measurer.class),
      new NoOpTelemetry(), mock(JavaResourceLocator.class), null);

    assertThat(frontend.withParserFactory(JDTParser::create)).isSameAs(frontend);
  }
}
