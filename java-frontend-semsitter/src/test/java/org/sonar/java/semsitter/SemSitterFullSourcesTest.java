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
package org.sonar.java.semsitter;

import com.sonarsource.scanner.engine.sensor.test.fixtures.TestInputFileBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.config.Configuration;
import org.sonar.scanner.plugin.api.impl.config.MapSettings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SemSitterFullSourcesTest {

  @TempDir
  Path module;

  @Test
  void property_name_is_the_contract_with_the_callers() {
    assertThat(SemSitterFullSources.PROPERTY).isEqualTo("sonar.java.internal.semsitter.fullSources");
  }

  @Test
  void entries_are_the_trimmed_non_blank_values() {
    assertThat(SemSitterFullSources.entries(settings(Map.of()))).isEmpty();
    assertThat(SemSitterFullSources.entries(settings(Map.of(SemSitterFullSources.PROPERTY, "src/main/java, src/gen/java ,")))).containsExactly("src/main/java", "src/gen/java");
  }

  @Test
  void a_directory_stands_for_its_java_files_below_it() throws Exception {
    Path a = java("src/p/A.java");
    Path b = java("src/p/q/B.java");
    Files.writeString(module.resolve("src/p/readme.txt"), "text");

    assertThat(SemSitterFullSources.javaFiles(List.of("src"), module)).containsExactlyInAnyOrder(a, b);
  }

  @Test
  void a_file_stands_for_itself_and_entries_may_be_absolute() throws Exception {
    Path a = java("src/p/A.java");
    Path b = java("other/B.java");

    assertThat(SemSitterFullSources.javaFiles(List.of("src/p/A.java", b.toString()), module)).containsExactlyInAnyOrder(a, b);
  }

  @Test
  void a_file_listed_twice_counts_once() throws Exception {
    Path a = java("src/A.java");

    assertThat(SemSitterFullSources.javaFiles(List.of("src", "src/A.java", "./src/../src/A.java"), module)).containsExactly(a);
  }

  @Test
  void a_missing_entry_fails() {
    List<String> entries = List.of("nowhere");

    assertThatThrownBy(() -> SemSitterFullSources.javaFiles(entries, module))
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining(SemSitterFullSources.PROPERTY)
      .hasMessageContaining("does not exist");
  }

  @Test
  void module_base_directory_is_the_path_without_the_relative_path() throws Exception {
    InputFile file = new TestInputFileBuilder("module", "src/main/java/p/A.java").setModuleBaseDir(module).setCharset(StandardCharsets.UTF_8).setLanguage("java").build();

    assertThat(SemSitterFullSources.moduleBaseDirectory(file).toRealPath()).isEqualTo(module.toRealPath());
  }

  private Path java(String relativePath) throws Exception {
    Path path = module.resolve(relativePath).toAbsolutePath().normalize();
    Files.createDirectories(path.getParent());
    return Files.writeString(path, "class A {}");
  }

  private static Configuration settings(Map<String, String> properties) {
    MapSettings settings = new MapSettings();
    properties.forEach(settings::setProperty);
    return settings.asConfig();
  }
}
