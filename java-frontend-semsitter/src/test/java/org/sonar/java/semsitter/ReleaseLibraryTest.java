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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class ReleaseLibraryTest {

  private static final Path JAVA_HOME = Path.of(System.getProperty("java.home"));

  @TempDir
  Path home;

  @Test
  void names_the_releases_the_way_ct_sym_does() {
    assertThat(ReleaseLibrary.marker(9)).isEqualTo('9');
    assertThat(ReleaseLibrary.marker(10)).isEqualTo('A');
    assertThat(ReleaseLibrary.marker(17)).isEqualTo('H');
  }

  @Test
  void unpacks_the_api_of_an_older_release() {
    int running = Runtime.version().feature();
    if (!Files.isRegularFile(JAVA_HOME.resolve("lib").resolve("ct.sym")) || running < 10) {
      return;
    }
    // The current release and the ones before the first with signature files have no older view.
    assertThat(ReleaseLibrary.directory(JAVA_HOME, running)).isEmpty();
    assertThat(ReleaseLibrary.directory(JAVA_HOME, 8)).isEmpty();

    Optional<Path> previous = ReleaseLibrary.directory(JAVA_HOME, running - 1);

    assertThat(previous).isPresent();
    assertThat(previous.get().resolve("java").resolve("lang").resolve("Object.class")).isRegularFile();
    assertThat(previous.get().resolve("module-info.class")).doesNotExist();
    assertThat(ReleaseLibrary.directory(JAVA_HOME, running - 1)).isEqualTo(previous);
  }

  @Test
  void has_no_older_view_without_signature_files() {
    assertThat(ReleaseLibrary.directory(home, 11)).isEmpty();
  }
}
