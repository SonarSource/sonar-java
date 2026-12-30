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

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

  @Test
  void unpacks_only_the_class_signatures_of_the_release() throws IOException {
    Path jdk = fakeJdk("JAVA_VERSION=\"25.0.1\"");
    try {
      Optional<Path> unpacked = ReleaseLibrary.directory(jdk, 11);

      assertThat(unpacked).isPresent();
      assertThat(unpacked.get().resolve("java").resolve("lang").resolve("Object.class")).hasContent("object");
      assertThat(unpacked.get().resolve("p").resolve("Old.class")).doesNotExist();
      assertThat(unpacked.get().resolve("module-info.class")).doesNotExist();
      // A release the JDK itself runs, or a newer one, has no older view.
      assertThat(ReleaseLibrary.directory(jdk, 25)).isEmpty();
    } finally {
      deleteCache(jdk);
    }
  }

  @Test
  void the_running_version_stands_for_a_jdk_without_a_readable_release_file() throws IOException {
    for (String release : List.of("", "IMPLEMENTOR=\"someone\"")) {
      Path jdk = fakeJdk(release);
      try {
        assertThat(ReleaseLibrary.directory(jdk, Runtime.version().feature())).isEmpty();
        assertThat(ReleaseLibrary.directory(jdk, 11)).isPresent();
      } finally {
        deleteCache(jdk);
      }
    }
  }

  @Test
  void an_unpack_left_incomplete_is_redone() throws IOException {
    Path jdk = fakeJdk("JAVA_VERSION=\"25\"");
    try {
      Path stale = cacheKey(jdk).resolve("11").resolve("java").resolve("lang");
      Files.createDirectories(stale);

      Optional<Path> unpacked = ReleaseLibrary.directory(jdk, 11);

      assertThat(unpacked).isPresent();
      assertThat(unpacked.get().resolve("java").resolve("lang").resolve("Object.class")).isRegularFile();
    } finally {
      deleteCache(jdk);
    }
  }

  @Test
  void only_a_target_still_without_its_marker_is_removed() throws IOException {
    Path stale = Files.createDirectories(home.resolve("stale").resolve("java"));
    Path completed = Files.createDirectories(home.resolve("completed"));
    Files.createFile(completed.resolve(".complete"));

    ReleaseLibrary.removeStale(stale.getParent());
    ReleaseLibrary.removeStale(completed);
    // a target another unpack already moved away is left alone
    ReleaseLibrary.removeStale(home.resolve("missing"));

    assertThat(home.resolve("stale")).doesNotExist();
    assertThat(completed.resolve(".complete")).isRegularFile();
    try (Stream<Path> left = Files.list(home)) {
      assertThat(left.map(path -> path.getFileName().toString())).containsExactly("completed");
    }
  }

  @Test
  void a_completed_directory_moved_aside_goes_back_unless_another_unpack_completed_the_target() throws IOException {
    Path back = Files.createDirectories(home.resolve("back-stale"));
    ReleaseLibrary.restore(back, home.resolve("back"));
    Path raced = Files.createDirectories(home.resolve("raced-stale").resolve("java"));
    Path completed = Files.createDirectories(home.resolve("raced").resolve("java"));
    Files.createFile(completed.getParent().resolve(".complete"));
    ReleaseLibrary.restore(raced.getParent(), completed.getParent());
    Path blocked = Files.createDirectories(home.resolve("blocked-stale").resolve("java"));
    Path incomplete = Files.createDirectories(home.resolve("blocked").resolve("java"));

    assertThat(home.resolve("back")).isDirectory();
    assertThat(home.resolve("back-stale")).doesNotExist();
    assertThat(home.resolve("raced-stale")).doesNotExist();
    assertThat(completed.getParent().resolve(".complete")).isRegularFile();
    // a target left incomplete by someone else is not overwritten
    assertThatThrownBy(() -> ReleaseLibrary.restore(blocked.getParent(), incomplete.getParent())).isInstanceOf(IOException.class);
  }

  @Test
  void unreadable_signature_files_fall_back_to_the_runtime_image() throws IOException {
    Path jdk = Files.createDirectories(home.resolve("broken").resolve("lib"));
    Files.writeString(jdk.resolve("ct.sym"), "not a zip");
    Files.writeString(jdk.getParent().resolve("release"), "JAVA_VERSION=\"25\"");
    try {
      assertThat(ReleaseLibrary.directory(jdk.getParent(), 11)).isEmpty();
    } finally {
      deleteCache(jdk.getParent());
    }
  }

  /**
   * A JDK home whose {@code ct.sym} holds one class of release 11, a module descriptor and entries of other releases, with
   * {@code releaseFile} as its {@code release} file unless it is empty.
   */
  private Path fakeJdk(String releaseFile) throws IOException {
    Path jdk = Files.createTempDirectory(home, "jdk");
    Path lib = Files.createDirectories(jdk.resolve("lib"));
    try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(lib.resolve("ct.sym")))) {
      zip.putNextEntry(new ZipEntry("BC/"));
      zip.closeEntry();
      for (String name : List.of("META-INF/MANIFEST.MF", "9/java.base/p/Old.sig", "BC/java.base/module-info.sig", "BC/java.base/java/lang/Object.sig")) {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(name.endsWith("Object.sig") ? "object".getBytes(StandardCharsets.UTF_8) : new byte[0]);
        zip.closeEntry();
      }
    }
    if (!releaseFile.isEmpty()) {
      try (OutputStream out = Files.newOutputStream(jdk.resolve("release"))) {
        out.write(releaseFile.getBytes(StandardCharsets.UTF_8));
      }
    }
    return jdk;
  }

  /** The cache directory of a JDK home, named as {@link ReleaseLibrary} names it. */
  private static Path cacheKey(Path jdk) throws IOException {
    Path symbols = jdk.resolve("lib").resolve("ct.sym");
    String release = Files.isRegularFile(jdk.resolve("release")) ? Files.readString(jdk.resolve("release")) : "";
    String feature = release.startsWith("JAVA_VERSION=\"25") ? "25" : Integer.toString(Runtime.version().feature());
    return Path.of(System.getProperty("java.io.tmpdir"), "sonar-java-semsitter-release")
      .resolve(feature + "-" + Files.size(symbols) + "-" + Files.getLastModifiedTime(symbols).toMillis());
  }

  private static void deleteCache(Path jdk) throws IOException {
    Path key = cacheKey(jdk);
    if (Files.exists(key)) {
      try (Stream<Path> paths = Files.walk(key)) {
        for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
          Files.delete(path);
        }
      }
    }
  }
}
