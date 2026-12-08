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
import org.junit.jupiter.api.Test;
import org.sonarsource.semsitter.wire.Document;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that the wire classes still read a document written by the real server. {@code real-server-document.bin} is the
 * {@code get-file} answer for {@code p/A.java}, taken from the real server and re-written as is. Replace it by a new
 * answer of the real server when the server changes its output on purpose.
 */
class ProtocolTest {

  @Test
  void document_of_the_real_server_is_read() throws IOException {
    Document document;
    try (InputStream in = ProtocolTest.class.getResourceAsStream("real-server-document.bin")) {
      document = Document.parseFrom(in);
    }

    assertThat(document.getUnknownFields().asMap()).isEmpty();
    assertThat(document.getPath()).isEqualTo("p/A.java");
    assertThat(document.getSemantic()).isTrue();
    assertThat(document.getHasError()).isFalse();
    assertThat(document.getTree().getKind()).isEqualTo("program");
    assertThat(document.getTree().getChildren(0).getKind()).isEqualTo("package_declaration");
    assertThat(document.getSymbolsList()).extracting(symbol -> symbol.getId() + " " + symbol.getKind())
      .containsExactly("p.A#<init>() constructor", "p.A type", "p.A#xs field", "p.A#f() method");
    assertThat(document.getFactsList()).extracting(fact -> fact.getKey() + " " + fact.getValue().getKind())
      .contains("java.util.List<E> interface", "p.A class", "p.A#f() method");
  }
}
