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

import com.sonarsource.scanner.integrationtester.dsl.ScannerOutputReader;
import java.util.Comparator;
import java.util.stream.Collectors;

final class Telemetry {

  private Telemetry() {
  }

  /**
   * The telemetry of the Java analyzer, except the scanner which runs it, one "key: value" line per entry sorted by key.
   */
  static String javaEntries(ScannerOutputReader output) {
    return output.getProject().getAllTelemetryEntries().stream()
      .filter(entry -> entry.key().startsWith("java.") && !entry.key().equals("java.scanner_app"))
      .sorted(Comparator.comparing(ScannerOutputReader.TelemetryEntry::key))
      .map(entry -> entry.key() + ": " + entry.value() + "\n")
      .collect(Collectors.joining());
  }

  static String value(ScannerOutputReader output, String key) {
    return output.getProject().getTelemetryEntry(key).value();
  }
}
