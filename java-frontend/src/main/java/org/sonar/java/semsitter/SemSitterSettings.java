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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.sonar.plugins.java.api.JavaVersion;

/**
 * The session settings SemSitter needs to analyze a project the way the ECJ based frontend does.
 */
final class SemSitterSettings {

  static final String LIBRARIES = "jvm.libraries";
  static final String JAVA_VERSION = "jvm.java_version";
  static final String ENABLE_PREVIEW = "jvm.enable_preview";

  private SemSitterSettings() {
  }

  /**
   * The libraries are the runtime image of {@code javaHome}, which is the JDK ECJ resolves against, followed by the
   * classpath, so that JDK classes win over a library copy as they do on the boot classpath. The language level and
   * the preview flag are only given when the project sets them.
   */
  static Map<String, List<String>> of(JavaVersion javaVersion, List<File> classpath, Path javaHome) {
    return of(javaVersion, classpath, javaHome, true);
  }

  /**
   * With {@code useRelease}, a language level older than the JDK sees the API of that release only, like the compiler
   * option {@code --release} that ECJ is given by default.
   */
  static Map<String, List<String>> of(JavaVersion javaVersion, List<File> classpath, Path javaHome, boolean useRelease) {
    Map<String, List<String>> settings = new HashMap<>();
    List<String> libraries = new ArrayList<>();
    Path configuredJdkHome = jdkHomeFromClasspath(classpath);
    Path effectiveJdkHome = configuredJdkHome != null ? configuredJdkHome : javaHome;
    Path image = effectiveJdkHome.resolve("lib").resolve("modules");
    Optional<Path> release = useRelease && javaVersion.isSet() ? ReleaseLibrary.directory(effectiveJdkHome, javaVersion.asInt()) : Optional.empty();
    if (release.isPresent()) {
      libraries.add(release.get().toString());
    } else if (Files.isRegularFile(image)) {
      libraries.add(image.toString());
    }
    classpath.stream()
      .filter(file -> !isJrtFsJar(file))
      .map(File::getAbsolutePath)
      .forEach(libraries::add);
    settings.put(LIBRARIES, libraries);
    if (javaVersion.isSet()) {
      settings.put(JAVA_VERSION, List.of(String.valueOf(javaVersion.asInt())));
    }
    if (javaVersion.arePreviewFeaturesEnabled()) {
      settings.put(ENABLE_PREVIEW, List.of("true"));
    }
    return settings;
  }

  private static Path jdkHomeFromClasspath(List<File> classpath) {
    for (File entry : classpath) {
      if (isJrtFsJar(entry)) {
        Path libDir = entry.toPath().toAbsolutePath().getParent();
        if (libDir != null && libDir.getParent() != null) {
          return libDir.getParent();
        }
      }
    }
    return null;
  }

  private static boolean isJrtFsJar(File entry) {
    return "jrt-fs.jar".equals(entry.getName()) && entry.getParentFile() != null && "lib".equals(entry.getParentFile().getName());
  }
}
