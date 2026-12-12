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
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.SymbolMetadata.AnnotationValue;
import org.sonarsource.semsitter.wire.Fact;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class SemaAnnotationsTest {

  private JSema sema;
  private SemaAnnotations annotations;

  @BeforeEach
  void setUp() {
    sema = new JSema();
    sema.loadTypes(names -> new JsonObject());
    annotations = sema.annotationFacts();
  }

  @Test
  void element_values_without_a_value_of_their_kind_are_null() {
    assertThat(element("{\"kind\": \"boolean\"}")).isEqualTo(false);
    assertThat(element("{\"kind\": \"boolean\", \"value\": true}")).isEqualTo(true);
    assertThat(element("{\"kind\": \"int\", \"value\": {}}")).isNull();
    assertThat(element("{\"kind\": \"string\"}")).isNull();
    assertThat(element("{\"kind\": \"string\", \"value\": \"s\"}")).isEqualTo("s");
    assertThat(element("{\"kind\": \"annotation\", \"value\": \"lib.Marker\"}")).isNull();
    assertThat(element("{\"kind\": \"annotation\"}")).isNull();
    assertThat(element("{\"kind\": \"mystery\", \"value\": 1}")).isNull();
    assertThat(element("{\"value\": 1}")).isNull();
  }

  @Test
  void class_values_are_type_symbols() {
    assertThat(element("{\"kind\": \"class\", \"value\": \"java.util.List<E>\"}"))
      .isInstanceOfSatisfying(Symbol.TypeSymbol.class, type -> assertThat(type.type().fullyQualifiedName()).isEqualTo("java.util.List"));
  }

  @Test
  void parameter_annotations_come_from_the_parameter_annotations_of_a_member() {
    annotations.registerParameterAnnotations("p.A#m(int)", json("""
      {"parameterAnnotations": [
        [],
        [{"name": "lib.Second", "values": [{"name": "value", "kind": "string", "value": "x"}]}]
      ]}
      """));

    List<DeclaredAnnotation> registered = sema.declaredMembers.libraryAnnotations.get(SemaFacts.parameterKey("p.A#m(int)", 1));
    assertThat(names(registered)).containsExactly("lib.Second");
    assertThat(registered.get(0).values()).extracting(AnnotationValue::name, AnnotationValue::value).containsExactly(tuple("value", "x"));
    assertThat(sema.declaredMembers.libraryAnnotations).hasSize(1);
  }

  @Test
  void members_without_parameter_annotations_register_nothing() {
    annotations.registerParameterAnnotations("p.A#m()", json("{}"));
    annotations.registerParameterAnnotations("p.A#m()", json("{\"parameterAnnotations\": \"none\"}"));

    assertThat(sema.declaredMembers.libraryAnnotations).isEmpty();
  }

  @Test
  void declared_annotations_of_a_graph_fact_keep_no_values() {
    sema.facts.put("p.A", Fact.newBuilder().addAnnotations("lib.Marker<T>").build());

    List<DeclaredAnnotation> declared = annotations.declaredAnnotations("p.A");

    assertThat(names(declared)).containsExactly("lib.Marker");
    assertThat(declared.get(0).valuesKnown()).isFalse();
    FactAnnotation instance = new FactAnnotation(sema, "lib.Marker", declared.get(0).values(), false);
    assertThat(instance.symbol().name()).isEqualTo("Marker");
    assertThat(instance.values()).extracting(AnnotationValue::name, AnnotationValue::value).containsExactly(tuple("value", null));
    assertThat(annotations.declaredAnnotations("p.Other")).isEmpty();
    assertThat(annotations.declaredAnnotations(null)).isEmpty();
  }

  @Test
  void outermost_type_annotations_add_to_the_declared_ones_once() {
    List<DeclaredAnnotation> read = annotations.readAnnotations(json("""
      {"annotations": [{"name": "lib.A", "values": 1}, {"name": "lib.B", "values": [1, {"kind": "int", "value": 2}]}],
       "typeAnnotations": [
         1,
         {"on": "type", "path": [], "name": "lib.A", "values": []},
         {"on": "type", "path": [], "name": "lib.C", "values": []},
         {"on": "type", "path": [{"kind": "array"}], "name": "lib.Deep", "values": []},
         {"on": "type", "name": "lib.NoPath", "values": []},
         {"on": "param", "path": [], "name": "lib.Param", "values": []}
       ]}
      """));

    assertThat(names(read)).containsExactly("lib.A", "lib.B", "lib.C");
    assertThat(read.get(0).values()).isEmpty();
    assertThat(read.get(1).values()).extracting(AnnotationValue::name, AnnotationValue::value).containsExactly(tuple("value", 2));
    assertThat(annotations.readAnnotations(json("{\"annotations\": \"lib.A\"}"))).isEmpty();
  }

  private Object element(String value) {
    return annotations.readAnnotationElement(json(value));
  }

  private static JsonObject json(String text) {
    return JsonParser.parseString(text).getAsJsonObject();
  }

  private static List<String> names(List<DeclaredAnnotation> declared) {
    return declared.stream().map(DeclaredAnnotation::name).toList();
  }
}
