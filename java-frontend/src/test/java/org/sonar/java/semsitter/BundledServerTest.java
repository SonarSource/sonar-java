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

import com.sonarsource.scanner.engine.sensor.test.fixtures.TestSonarRuntime;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.api.SonarEdition;
import org.sonar.api.SonarQubeSide;
import org.sonar.api.SonarRuntime;
import org.sonar.api.utils.Version;
import org.tukaani.xz.XZInputStream;
import org.tukaani.xz.XZOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class BundledServerTest {

  @TempDir
  Path project;

  @Test
  void bundled_server_is_expected_in_performance_validation_and_sonarqube_cloud() {
    System.clearProperty("sensor.context.key");
    assertThat(BundledServer.isExpected(runtime(SonarEdition.COMMUNITY))).isFalse();
    assertThat(BundledServer.isExpected(runtime(SonarEdition.SONARCLOUD))).isTrue();
    System.setProperty("sensor.context.key", BundledServer.PERFORMANCE_VALIDATION_CONTEXT);
    try {
      assertThat(BundledServer.isExpected(runtime(SonarEdition.COMMUNITY))).isTrue();
    } finally {
      System.clearProperty("sensor.context.key");
    }
  }

  @Test
  void bundled_server_stays_unused_outside_performance_validation_and_sonarqube_cloud() {
    System.clearProperty("sensor.context.key");

    assertThat(BundledServer.extract(runtime(SonarEdition.COMMUNITY))).isEmpty();
    assertThat(BundledServer.extract(runtime(SonarEdition.ENTERPRISE))).isEmpty();
  }

  @Test
  void the_server_follows_the_architecture_of_the_linux_host() {
    assertThat(BundledServer.resourceFor("Linux", "amd64")).isEqualTo(BundledServer.RESOURCE_X86_64);
    assertThat(BundledServer.resourceFor("Linux", "x86_64")).isEqualTo(BundledServer.RESOURCE_X86_64);
    assertThat(BundledServer.resourceFor("Linux", "aarch64")).isEqualTo(BundledServer.RESOURCE_AARCH64);
    assertThat(BundledServer.resourceFor("Linux", "arm64")).isEqualTo(BundledServer.RESOURCE_AARCH64);
  }

  @Test
  void a_host_without_a_bundled_server_fails() {
    assertThatThrownBy(() -> BundledServer.resourceFor("Mac OS X", "aarch64")).isInstanceOf(IllegalStateException.class).hasMessageContaining("only runs on Linux");
    assertThatThrownBy(() -> BundledServer.resourceFor("Linux", "riscv64")).isInstanceOf(IllegalStateException.class).hasMessageContaining("riscv64");
  }

  @Test
  void both_linux_servers_are_bundled() throws Exception {
    for (String resource : new String[] {BundledServer.RESOURCE_X86_64, BundledServer.RESOURCE_AARCH64}) {
      try (InputStream compressed = BundledServer.class.getResourceAsStream(resource)) {
        assertThat(compressed).isNotNull();
        InputStream in = new XZInputStream(compressed);
        assertThat(in.readNBytes(4)).containsExactly(0x7f, 'E', 'L', 'F');
      }
    }
  }

  @Test
  void the_installed_copy_is_executable() throws Exception {
    Path copy = BundledServer.install(new ByteArrayInputStream(compress(new byte[] {1, 2, 3})), "server.xz", project);

    assertThat(Files.isExecutable(copy)).isTrue();
    assertThat(Files.readAllBytes(copy)).containsExactly(1, 2, 3);
  }

  @Test
  void a_server_that_is_not_compressed_fails_and_leaves_no_file_behind() throws Exception {
    InputStream notCompressed = new ByteArrayInputStream(new byte[] {1, 2, 3});

    assertThatThrownBy(() -> BundledServer.install(notCompressed, "server.xz", project))
      .isInstanceOf(IllegalStateException.class).hasMessageContaining("could not be copied");
    try (var files = Files.list(project)) {
      assertThat(files).isEmpty();
    }
  }

  @Test
  void a_failed_copy_fails_and_leaves_no_file_behind() throws Exception {
    InputStream broken = new InputStream() {
      @Override
      public int read() throws IOException {
        throw new IOException("broken");
      }
    };

    assertThatThrownBy(() -> BundledServer.install(broken, "server.xz", project)).isInstanceOf(IllegalStateException.class).hasMessageContaining("could not be copied");
    try (var files = Files.list(project)) {
      assertThat(files).isEmpty();
    }
  }

  @Test
  void the_server_goes_to_the_home_of_the_user() throws Exception {
    Path directory = BundledServer.installDirectory(project.toString(), project.resolve("tmp").toString());

    assertThat(directory).isEqualTo(project.resolve(".sonar").resolve("semsitter"));
  }

  @Test
  void the_server_goes_to_the_temporary_directory_when_the_home_is_unusable() throws Exception {
    Path notADirectory = Files.writeString(project.resolve("home"), "file");
    Path temporary = project.resolve("tmp");

    assertThat(BundledServer.installDirectory(notADirectory.toString(), temporary.toString())).isEqualTo(temporary);
  }

  @Test
  void a_missing_bundled_server_fails() {
    assertThatThrownBy(() -> BundledServer.install(null, "server.xz", project)).hasMessage("The SemSitter server is not bundled in this plugin.");
  }

  @Test
  void the_server_is_extracted_once_to_the_home_of_the_user() throws Exception {
    String home = System.getProperty("user.home");
    System.setProperty("user.home", project.toString());
    try {
      Optional<Path> first = BundledServer.extract(runtime(SonarEdition.SONARCLOUD), "Linux", "amd64");

      assertThat(first).isPresent();
      assertThat(Files.isExecutable(first.get())).isTrue();
      assertThat(BundledServer.extract(runtime(SonarEdition.SONARCLOUD), "Linux", "aarch64")).isEqualTo(first);
    } finally {
      System.setProperty("user.home", home);
    }
  }

  @Test
  void bundled_linux_server_speaks_the_protocol() throws Exception {
    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    String architecture = System.getProperty("os.arch", "");
    assumeTrue(os.contains("linux") && List.of("amd64", "x86_64", "aarch64", "arm64").contains(architecture));
    System.setProperty("sensor.context.key", BundledServer.PERFORMANCE_VALIDATION_CONTEXT);
    try {
      Optional<Path> server = BundledServer.extract(runtime(SonarEdition.COMMUNITY));
      assertThat(server).isPresent();

      try (SemSitterClient client = SemSitterClient.start(server.get(), project)) {
        assertThat(client).isNotNull();
      }
      assertThat(Files.isExecutable(server.get())).isTrue();
    } finally {
      System.clearProperty("sensor.context.key");
    }
  }

  private static byte[] compress(byte[] content) throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (XZOutputStream xz = new XZOutputStream(out, new org.tukaani.xz.LZMA2Options())) {
      xz.write(content);
    }
    return out.toByteArray();
  }

  private static SonarRuntime runtime(SonarEdition edition) {
    return TestSonarRuntime.forSonarQube(Version.create(10, 0), SonarQubeSide.SCANNER, edition);
  }
}
