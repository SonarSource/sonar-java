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
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.Assumptions;
import org.tukaani.xz.XZInputStream;

/**
 * Locates the {@code udg-java-server} executable for tests: {@code -Dsemsitter.executable} overrides the pinned release
 * archive downloaded by Maven during {@code generate-test-resources}.
 */
final class SemSitterTestServer {

  static final String EXECUTABLE_PROPERTY = "semsitter.executable";
  static final String ARCHIVE_PROPERTY = "semsitter.server.archive";
  static final String SKIP_PROPERTY = "semsitter.server.skip";

  private SemSitterTestServer() {
  }

  static Path executableOrSkip() throws IOException {
    Optional<Path> server = executable();
    Assumptions.assumeTrue(server.isPresent(),
      "SemSitter server download is skipped by default; pass -D" + SKIP_PROPERTY + "=false or -D" + EXECUTABLE_PROPERTY + "=<path> to run real-server tests.");
    return server.get();
  }

  static Optional<Path> executable() throws IOException {
    String override = System.getProperty(EXECUTABLE_PROPERTY);
    if (override != null && !override.isBlank()) {
      return Optional.of(Path.of(override));
    }
    if ("true".equalsIgnoreCase(System.getProperty(SKIP_PROPERTY))) {
      return Optional.empty();
    }
    String archiveProperty = System.getProperty(ARCHIVE_PROPERTY);
    if (archiveProperty == null || archiveProperty.isBlank()) {
      throw new IllegalStateException("Neither " + EXECUTABLE_PROPERTY + " nor " + ARCHIVE_PROPERTY + " is set.");
    }
    Path archive = Path.of(archiveProperty);
    if (!Files.isRegularFile(archive)) {
      throw new IllegalStateException("Pinned SemSitter server archive not found at " + archive
        + ". Run Maven generate-test-resources or pass -D" + EXECUTABLE_PROPERTY + "=<path>.");
    }
    Path binary = binaryPathFor(archive);
    if (!Files.isRegularFile(binary)) {
      decompress(archive, binary);
    }
    return Optional.of(binary);
  }

  private static Path binaryPathFor(Path archive) {
    String name = archive.getFileName().toString();
    String base = name.endsWith(".xz") ? name.substring(0, name.length() - 3) : name;
    return archive.resolveSibling(isWindows() ? base + ".exe" : base);
  }

  private static boolean isWindows() {
    return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
  }

  private static void decompress(Path archive, Path binary) throws IOException {
    Path temp = Files.createTempFile(binary.getParent(), binary.getFileName().toString(), ".part");
    try {
      try (InputStream in = new XZInputStream(Files.newInputStream(archive))) {
        Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
      }
      if (!isWindows() && !temp.toFile().setExecutable(true)) {
        throw new IOException("Could not mark " + temp + " executable.");
      }
      try {
        Files.move(temp, binary, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException ignored) {
        Files.move(temp, binary, StandardCopyOption.REPLACE_EXISTING);
      }
    } finally {
      Files.deleteIfExists(temp);
    }
  }
}
