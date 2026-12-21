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
import java.util.Objects;

/**
 * Reads the measures of a scanner report. The report only holds the measures of each file: the totals on directories or on the project,
 * which SonarQube computes, are the sum of the measures of the files below.
 */
final class Measures {

  private Measures() {
  }

  static long sum(ScannerOutputReader output, String metricKey) {
    return output.getFiles().stream()
      .map(file -> file.getMeasure(metricKey))
      .filter(Objects::nonNull)
      .mapToLong(measure -> ((Number) measure.value()).longValue())
      .sum();
  }

  static long of(ScannerOutputReader output, String filePath, String metricKey) {
    return ((Number) output.getFile(filePath).getMeasure(metricKey).value()).longValue();
  }
}
