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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import org.sonar.api.SonarEdition;
import org.sonar.api.SonarRuntime;

/**
 * The SemSitter servers shipped inside this plugin, one per Linux architecture, for the runners that have no server
 * installed: the performance-validation benchmark and SonarQube Cloud, whose analysis service runs on arm64. A server is
 * used only there. Every other analysis keeps the default frontend unless an executable is configured.
 *
 * <p>Where a server is expected, it must be usable: a host that is not Linux amd64 or arm64, or a server that cannot be
 * extracted, fails the analysis instead of silently leaving it to the default frontend.
 */
final class BundledServer {

  static final String RESOURCE_X86_64 = "udg-java-server-x86_64-unknown-linux-musl";
  static final String RESOURCE_AARCH64 = "udg-java-server-aarch64-unknown-linux-musl";
  static final String PERFORMANCE_VALIDATION_CONTEXT = "sonar.java.context";
  private static final AtomicReference<Path> COPY = new AtomicReference<>();

  private BundledServer() {
  }

  static Optional<Path> extract(SonarRuntime runtime) {
    if (!performanceValidation() && runtime.getEdition() != SonarEdition.SONARCLOUD) {
      return Optional.empty();
    }
    return Optional.of(copyOnce(resourceFor(System.getProperty("os.name", ""), System.getProperty("os.arch", ""))));
  }

  /** The server that runs on the given host, or a failure for a host none of them runs on. */
  static String resourceFor(String osName, String architecture) {
    if (!osName.toLowerCase(Locale.ROOT).contains("linux")) {
      throw new IllegalStateException("The bundled SemSitter server only runs on Linux, not on " + osName);
    }
    return switch (architecture.toLowerCase(Locale.ROOT)) {
      case "amd64", "x86_64" -> RESOURCE_X86_64;
      case "aarch64", "arm64" -> RESOURCE_AARCH64;
      default -> throw new IllegalStateException("No SemSitter server is bundled for the architecture " + architecture);
    };
  }

  /**
   * Copies the server once per JVM, to a file of the user that no concurrent analysis on the same host writes to. A
   * server that cannot be extracted fails the analysis, so that a performance validation never silently runs ECJ.
   */
  private static synchronized Path copyOnce(String resource) {
    Path copy = COPY.get();
    if (copy != null) {
      return copy;
    }
    try (InputStream in = BundledServer.class.getResourceAsStream(resource)) {
      copy = install(in, resource, installDirectory(System.getProperty("user.home", ""), System.getProperty("java.io.tmpdir")));
      COPY.set(copy);
      return copy;
    } catch (IOException failure) {
      throw new IllegalStateException("The bundled SemSitter server could not be extracted: " + failure.getMessage(), failure);
    }
  }

  /** The directory of the user's home for the server, or else the temporary directory when the home does not exist or cannot be written, as in a container. */
  static Path installDirectory(String home, String temporaryDirectory) throws IOException {
    Path homeDirectory = Path.of(home, ".sonar", "semsitter");
    return isUsable(homeDirectory) ? homeDirectory : Files.createDirectories(Path.of(temporaryDirectory));
  }

  private static boolean isUsable(Path directory) {
    try {
      Files.createDirectories(directory);
      return Files.isWritable(directory);
    } catch (IOException | RuntimeException failure) {
      return false;
    }
  }

  /** Writes the server to a new executable file of {@code directory}, deleted when the JVM exits or right away if the copy fails. */
  static Path install(@Nullable InputStream in, String resource, Path directory) throws IOException {
    if (in == null) {
      throw new IllegalStateException("The SemSitter server is not bundled in this plugin.");
    }
    Path destination = Files.createTempFile(directory, resource, "");
    if (!copyTo(in, destination)) {
      delete(destination);
      throw new IllegalStateException("The bundled SemSitter server could not be copied to " + destination);
    }
    Runtime.getRuntime().addShutdownHook(new Thread(() -> delete(destination)));
    return destination;
  }

  private static boolean copyTo(InputStream in, Path destination) {
    try {
      Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
      return destination.toFile().setExecutable(true);
    } catch (IOException failure) {
      return false;
    }
  }

  private static boolean delete(Path path) {
    try {
      return Files.deleteIfExists(path);
    } catch (IOException failure) {
      return false;
    }
  }

  private static boolean performanceValidation() {
    return PERFORMANCE_VALIDATION_CONTEXT.equals(System.getProperty("sensor.context.key"));
  }
}
