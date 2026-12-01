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
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.config.Configuration;

/**
 * The files and directories that hold the full sources of a project, for an analysis that reports on fewer files, typically a
 * single one chosen with {@code sonar.sources} or {@code sonar.tests}. The SemSitter server builds its graph from them, so
 * the types of the analyzed files resolve against the whole project. Only the SemSitter frontend can use them.
 *
 * <p>The property name is a contract with the callers that send it. It is defined here only.
 */
public final class SemSitterFullSources {

  public static final String PROPERTY = "sonar.java.internal.semsitter.fullSources";

  private SemSitterFullSources() {
  }

  /** The non-blank entries of {@value #PROPERTY}, as written: comma-separated, absolute or relative to the module base directory. */
  public static List<String> entries(Configuration configuration) {
    return Arrays.stream(configuration.getStringArray(PROPERTY)).filter(entry -> !entry.isBlank()).toList();
  }

  /**
   * @return the Java files of the entries: a file stands for itself, a directory for the {@code .java} files below it
   * @throws IllegalStateException when an entry does not exist
   */
  static Set<Path> javaFiles(List<String> entries, Path moduleBaseDirectory) {
    Set<Path> files = new LinkedHashSet<>();
    for (String entry : entries) {
      Path path = moduleBaseDirectory.resolve(entry).toAbsolutePath().normalize();
      if (Files.isDirectory(path)) {
        files.addAll(javaFilesBelow(path));
      } else if (Files.isRegularFile(path)) {
        files.add(path);
      } else {
        throw new IllegalStateException(PROPERTY + " names " + path + ", which does not exist.");
      }
    }
    return files;
  }

  private static List<Path> javaFilesBelow(Path directory) {
    try (Stream<Path> paths = Files.walk(directory)) {
      return paths.filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".java")).toList();
    } catch (IOException failure) {
      throw new UncheckedIOException("Cannot list the sources below " + directory, failure);
    }
  }

  /** The directory that {@code sonar.sources} is relative to, found by removing the relative path of the file from its path. */
  static Path moduleBaseDirectory(InputFile file) {
    Path base = file.path();
    for (int depth = Path.of(file.relativePath()).getNameCount(); depth > 0; depth--) {
      base = base.getParent();
    }
    return base;
  }
}
