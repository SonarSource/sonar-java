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
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The public API of an older Java release, as the compiler sees it with {@code --release}: the signature files of the
 * JDK's {@code lib/ct.sym}, unpacked once into a directory of class files that is handed to the server in place of the
 * runtime image.
 */
final class ReleaseLibrary {

  private static final Logger LOG = LoggerFactory.getLogger(ReleaseLibrary.class);
  private static final Pattern VERSION = Pattern.compile("JAVA_VERSION=\"(?:1\\.)?(\\d+)");
  private static final Pattern RELEASES_DIRECTORY = Pattern.compile("([0-9A-Z]+)/[^/]+/(.+)\\.sig");
  private static final int OLDEST = 9;
  private static final String COMPLETE = ".complete";

  private ReleaseLibrary() {
  }

  /** The directory of class files for {@code release}, or empty when the JDK offers no older view of that release. */
  static Optional<Path> directory(Path javaHome, int release) {
    Path symbols = javaHome.resolve("lib").resolve("ct.sym");
    if (release < OLDEST || !Files.isRegularFile(symbols)) {
      return Optional.empty();
    }
    try {
      int feature = feature(javaHome);
      if (release >= feature) {
        return Optional.empty();
      }
      Path target = cacheRoot().resolve(feature + "-" + Files.size(symbols) + "-" + Files.getLastModifiedTime(symbols).toMillis())
        .resolve(Integer.toString(release));
      if (!Files.exists(target.resolve(COMPLETE))) {
        unpack(symbols, release, target);
      }
      return Optional.of(target);
    } catch (IOException | RuntimeException e) {
      LOG.warn("SemSitter: the API of Java {} could not be read from {}, the runtime image is used instead: {}", release, symbols, e.getMessage());
      return Optional.empty();
    }
  }

  /** The name ct.sym gives a release inside the name of a directory. */
  static char marker(int release) {
    return release < 10 ? (char) ('0' + release) : (char) ('A' + release - 10);
  }

  private static Path cacheRoot() {
    return Path.of(System.getProperty("java.io.tmpdir"), "sonar-java-semsitter-release");
  }

  private static int feature(Path javaHome) throws IOException {
    Path file = javaHome.resolve("release");
    if (Files.isRegularFile(file)) {
      Matcher matcher = VERSION.matcher(Files.readString(file));
      if (matcher.find()) {
        return Integer.parseInt(matcher.group(1));
      }
    }
    return Runtime.version().feature();
  }

  private static void unpack(Path symbols, int release, Path target) throws IOException {
    Files.createDirectories(target.getParent());
    Path staging = Files.createTempDirectory(target.getParent(), "unpack-");
    try (ZipFile zip = new ZipFile(symbols.toFile())) {
      char marker = marker(release);
      Enumeration<? extends ZipEntry> entries = zip.entries();
      while (entries.hasMoreElements()) {
        ZipEntry entry = entries.nextElement();
        Matcher matcher = RELEASES_DIRECTORY.matcher(entry.getName());
        if (entry.isDirectory() || !matcher.matches() || matcher.group(1).indexOf(marker) < 0 || matcher.group(2).endsWith("module-info")) {
          continue;
        }
        Path file = staging.resolve(matcher.group(2) + ".class");
        Files.createDirectories(file.getParent());
        try (InputStream in = zip.getInputStream(entry)) {
          Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
        }
      }
      Files.createFile(staging.resolve(COMPLETE));
      if (Files.exists(target) && !Files.exists(target.resolve(COMPLETE))) {
        // Left over from an interrupted unpack or a partly cleaned temporary directory: a moved target has its marker.
        removeStale(target);
      }
      try {
        Files.move(staging, target, StandardCopyOption.ATOMIC_MOVE);
      } catch (IOException alreadyThere) {
        if (!Files.exists(target.resolve(COMPLETE))) {
          throw alreadyThere;
        }
      }
    } finally {
      delete(staging);
    }
  }

  /** Moves the target aside before deleting it, so a directory another unpack completed meanwhile is put back, not deleted. */
  static void removeStale(Path target) throws IOException {
    Path stale = target.resolveSibling(target.getFileName() + "-stale-" + System.nanoTime());
    try {
      Files.move(target, stale, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException raced) {
      // another unpack moved or removed it first
      return;
    }
    if (Files.exists(stale.resolve(COMPLETE))) {
      restore(stale, target);
      return;
    }
    delete(stale);
  }

  /** Puts a completed directory back, or drops it when another unpack completed the target meanwhile. */
  static void restore(Path stale, Path target) throws IOException {
    try {
      Files.move(stale, target, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException raced) {
      if (!Files.exists(target.resolve(COMPLETE))) {
        throw raced;
      }
      delete(stale);
    }
  }

  private static void delete(Path directory) throws IOException {
    if (Files.exists(directory)) {
      try (Stream<Path> paths = Files.walk(directory)) {
        for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
          Files.deleteIfExists(path);
        }
      }
    }
  }
}
