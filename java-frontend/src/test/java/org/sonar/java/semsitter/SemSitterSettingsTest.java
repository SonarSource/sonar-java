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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.java.model.JavaVersionImpl;

import static org.assertj.core.api.Assertions.assertThat;

class SemSitterSettingsTest {

  @TempDir
  Path javaHome;

  @Test
  void libraries_are_the_classpath_when_the_jdk_has_no_runtime_image() {
    List<File> classpath = List.of(new File("a.jar"), new File("b.jar"));

    assertThat(SemSitterSettings.of(new JavaVersionImpl(), classpath, javaHome))
      .containsOnlyKeys(SemSitterSettings.LIBRARIES)
      .containsEntry(SemSitterSettings.LIBRARIES, List.of(new File("a.jar").getAbsolutePath(), new File("b.jar").getAbsolutePath()));
  }

  @Test
  void runtime_image_of_the_jdk_comes_before_the_classpath() throws IOException {
    Path image = Files.createDirectories(javaHome.resolve("lib")).resolve("modules");
    Files.writeString(image, "image");

    assertThat(SemSitterSettings.of(new JavaVersionImpl(), List.of(new File("a.jar")), javaHome).get(SemSitterSettings.LIBRARIES))
      .containsExactly(image.toString(), new File("a.jar").getAbsolutePath());
  }

  @Test
  void language_level_is_given_only_when_the_project_sets_it() {
    assertThat(SemSitterSettings.of(new JavaVersionImpl(), List.of(), javaHome)).doesNotContainKey(SemSitterSettings.JAVA_VERSION);
    assertThat(SemSitterSettings.of(new JavaVersionImpl(17), List.of(), javaHome)).containsEntry(SemSitterSettings.JAVA_VERSION, List.of("17"));
  }

  @Test
  void preview_flag_is_given_only_when_preview_features_are_enabled() {
    assertThat(SemSitterSettings.of(new JavaVersionImpl(25), List.of(), javaHome)).doesNotContainKey(SemSitterSettings.ENABLE_PREVIEW);
    assertThat(SemSitterSettings.of(new JavaVersionImpl(25, true), List.of(), javaHome)).containsEntry(SemSitterSettings.ENABLE_PREVIEW, List.of("true"));
  }

  @Test
  void configured_jdk_home_from_jrt_fs_jar_overrides_default_java_home(@TempDir Path configuredJdk) throws IOException {
    Files.writeString(Files.createDirectories(javaHome.resolve("lib")).resolve("modules"), "default");
    Path configuredLib = Files.createDirectories(configuredJdk.resolve("lib"));
    Path configuredImage = configuredLib.resolve("modules");
    Files.writeString(configuredImage, "configured");
    Path jrtFs = configuredLib.resolve("jrt-fs.jar");
    Files.writeString(jrtFs, "jar");

    assertThat(SemSitterSettings.of(new JavaVersionImpl(), List.of(jrtFs.toFile(), new File("a.jar")), javaHome).get(SemSitterSettings.LIBRARIES))
      .containsExactly(configuredImage.toString(), new File("a.jar").getAbsolutePath());
  }

  @Test
  void an_older_language_level_sees_the_api_of_its_release_unless_told_otherwise() {
    Path runningHome = Path.of(System.getProperty("java.home"));
    int running = Runtime.version().feature();
    if (!Files.isRegularFile(runningHome.resolve("lib").resolve("ct.sym")) || running < 10) {
      return;
    }
    Path image = runningHome.resolve("lib").resolve("modules");

    assertThat(SemSitterSettings.of(new JavaVersionImpl(running - 1), List.of(), runningHome).get(SemSitterSettings.LIBRARIES))
      .singleElement().isNotEqualTo(image.toString());
    assertThat(SemSitterSettings.of(new JavaVersionImpl(running - 1), List.of(), runningHome, false).get(SemSitterSettings.LIBRARIES))
      .containsExactly(image.toString());
  }
}
