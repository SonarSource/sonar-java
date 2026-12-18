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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonarsource.semsitter.wire.Document;

import static org.assertj.core.api.Assertions.assertThat;

class ProtocolTest {

  @TempDir
  Path project;

  @Test
  void document_of_the_real_server_is_read() throws IOException {
    Path pkg = Files.createDirectories(project.resolve("p"));
    Files.writeString(pkg.resolve("A.java"), "package p;\nimport java.util.List;\npublic class A { List<String> xs; int f() { return xs.size(); } }\n");

    Document document;
    try (SemSitterClient client = SemSitterClient.start(SemSitterTestServer.executableOrSkip(), project)) {
      client.setSettings(Map.of("jvm.java_version", List.of("17")));
      client.fullGen(List.of());
      document = client.getFile("p/A.java", 0);
    }

    assertThat(document.getPath()).isEqualTo("p/A.java");
    assertThat(document.getSemantic()).isTrue();
    assertThat(document.getHasError()).isFalse();
    assertThat(document.getTree().getKind()).isEqualTo("program");
    assertThat(document.getTree().getChildren(0).getKind()).isEqualTo("package_declaration");
    assertThat(document.getSymbolsList()).extracting(symbol -> symbol.getId() + " " + symbol.getKind())
      .containsExactlyInAnyOrder("p.A#<init>() constructor", "p.A type", "p.A#xs field", "p.A#f() method");
    assertThat(document.getFactsList()).extracting(fact -> fact.getKey() + " " + fact.getValue().getKind())
      .contains("java.util.List<E> interface", "p.A class", "p.A#f() method");
  }
}
