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

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sonar.plugins.java.api.semantic.Symbol;

import static org.assertj.core.api.Assertions.assertThat;

class DeprecatedEnumConstantsTest {

  private static final String DIALECTS = """
    {
      "lib.Dialect": {
        "origin": "classpath", "kind": "enum", "modifiers": ["public"], "super": "java.lang.Enum", "interfaces": [],
        "typeParameters": 0, "typeVars": [], "annotations": [],
        "members": [
          {"k": "f", "name": "OLD", "desc": "Llib/Dialect;", "vis": "public", "static": true, "final": true, "enum": true,
           "annotations": [{"name": "java.lang.Deprecated", "values": [{"kind": "boolean", "name": "forRemoval", "value": true}]}]},
          {"k": "f", "name": "NEW", "desc": "Llib/Dialect;", "vis": "public", "static": true, "final": true, "enum": true, "annotations": []}
        ]
      }
    }
    """;

  private JSema sema;

  @BeforeEach
  void setUp() {
    sema = new JSema();
    sema.loadTypes(names -> new JsonObject());
  }

  @Test
  void constant_named_by_an_annotation_before_its_enum_is_served_is_deprecated() {
    // The annotation argument is read first and creates both symbols.
    Symbol.VariableSymbol old = sema.lookup().enumConstant("lib.Dialect", "OLD");
    Symbol.VariableSymbol current = sema.lookup().enumConstant("lib.Dialect", "NEW");

    sema.ingestTypes(JsonParser.parseString(DIALECTS).getAsJsonObject());

    assertThat(old.isDeprecated()).isTrue();
    assertThat(old.metadata().valuesForAnnotation("java.lang.Deprecated")).anyMatch(value -> "forRemoval".equals(value.name()) && Boolean.TRUE.equals(value.value()));
    assertThat(current.isDeprecated()).isFalse();
  }

  @Test
  void constant_named_by_an_annotation_after_its_enum_is_served_is_deprecated() {
    sema.ingestTypes(JsonParser.parseString(DIALECTS).getAsJsonObject());

    Symbol.VariableSymbol old = sema.lookup().enumConstant("lib.Dialect", "OLD");

    assertThat(old.isDeprecated()).isTrue();
    assertThat(old.metadata().valuesForAnnotation("java.lang.Deprecated")).anyMatch(value -> "forRemoval".equals(value.name()) && Boolean.TRUE.equals(value.value()));
    assertThat(sema.lookup().enumConstant("lib.Dialect", "NEW").isDeprecated()).isFalse();
  }
}
