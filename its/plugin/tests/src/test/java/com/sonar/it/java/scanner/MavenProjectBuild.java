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
package com.sonar.it.java.scanner;

import com.sonar.it.java.suite.TestUtils;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Runs Maven goals on a project of {@code its/plugin/projects}, for the tests which need compiled classes or test reports as analysis input.
 */
final class MavenProjectBuild {

  private static final String MAVEN_EXECUTABLE = System.getProperty("os.name").toLowerCase().contains("win") ? "mvn.cmd" : "mvn";
  private static final long TIMEOUT_SECONDS = 180;

  static final String CLASSPATH_FILE = "target/classpath.txt";

  private MavenProjectBuild() {
  }

  /**
   * Compiles the main and test classes of the project, and writes the classpath of each module in {@link #CLASSPATH_FILE}.
   */
  static void compile(String projectName) {
    run(projectName, "test-compile", "dependency:build-classpath", "-Dmdep.outputFile=" + CLASSPATH_FILE);
  }

  static void run(String projectName, String... goals) {
    List<String> command = new ArrayList<>(List.of(MAVEN_EXECUTABLE, "-B", "-q"));
    command.addAll(List.of(goals));
    try {
      Path output = Files.createTempFile("maven-" + projectName, ".log");
      Process process = new ProcessBuilder(command)
        .directory(TestUtils.projectDir(projectName))
        .redirectErrorStream(true)
        .redirectOutput(output.toFile())
        .start();
      if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
        process.destroyForcibly();
        throw new AssertionError("Maven build of " + projectName + " timed out after " + TIMEOUT_SECONDS + " seconds");
      }
      if (process.exitValue() != 0) {
        throw new AssertionError("Maven build of " + projectName + " failed:\n" + Files.readString(output));
      }
      Files.delete(output);
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to run Maven on " + projectName, e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Maven build of " + projectName + " was interrupted", e);
    }
  }
}
