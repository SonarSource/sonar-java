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
import java.util.HashSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sonar.plugins.java.api.semantic.Symbol;

import static org.assertj.core.api.Assertions.assertThat;

class MemberLookupTest {

  private static final String TYPES = """
    {
      "lib.Calls": {"kind": "class", "super": "lib.Parent", "interfaces": [], "members": [
        {"k": "m", "name": "take", "desc": "(Ljava/lang/String;)V"},
        {"k": "m", "name": "two", "desc": "(I)V"},
        {"k": "m", "name": "two", "desc": "(J)V"},
        {"k": "m", "name": "spread", "desc": "([Ljava/lang/String;)V", "varargs": true},
        {"k": "m", "name": "gen", "desc": "(Ljava/util/List;)V"},
        {"k": "f", "name": "own", "desc": "I"},
        {"k": "m", "name": "nodesc"},
        {"k": "f", "name": "take", "desc": "I"}
      ]},
      "lib.Parent": {"kind": "class", "super": "lib.Ghost", "interfaces": [], "members": [
        {"k": "f", "name": "inherited", "desc": "I"},
        {"k": "m", "name": "fromParent", "desc": "()V"}
      ]},
      "lib.Proj": {"origin": "project", "kind": "class", "members": [
        {"id": "lib.Proj#count", "facts": {"kind": "field", "type": ["int"]}},
        {"id": "lib.Proj#ghost"},
        {"id": "lib.Proj#run(int)", "facts": {"kind": "method", "params": ["int"]}}
      ]},
      "java.lang.String": {"kind": "class", "super": "java.lang.Object"},
      "java.lang.Object": {"kind": "class"}
    }
    """;

  private JSema sema;
  private MemberLookup lookup;

  @BeforeEach
  void setUp() {
    sema = new JSema();
    sema.loadTypes(names -> new JsonObject());
    sema.ingestTypes(JsonParser.parseString(TYPES).getAsJsonObject());
    lookup = sema.lookup();
  }

  @Test
  void enum_constants_are_created_once_with_their_enum_as_type() {
    Symbol.VariableSymbol constant = lookup.enumConstant("lib.E", "A");
    Symbol.VariableSymbol ownerless = lookup.enumConstant(" ", "B");

    assertThat(lookup.enumConstant("lib.E", null)).isNull();
    assertThat(lookup.enumConstant("lib.E", "A")).isSameAs(constant);
    assertThat(constant.type().fullyQualifiedName()).isEqualTo("lib.E");
    assertThat(constant.isStatic()).isTrue();
    assertThat(ownerless.owner()).isSameAs(Symbol.UNKNOWN_SYMBOL);
    assertThat(lookup.enumConstant(null, "B")).isSameAs(ownerless);
  }

  @Test
  void members_match_by_kind_descriptor_and_erased_parameter_types() {
    assertThat(find("lib.Calls", "lib.Calls#take", MemberLookup.Match.ARITY).get("k").getAsString()).isEqualTo("f");
    assertThat(find("lib.Calls", "lib.Calls#nodesc()", MemberLookup.Match.ARITY)).isNull();
    assertThat(find("lib.Calls", "lib.Calls#spread(java.lang.String,java.lang.String)", MemberLookup.Match.TYPED)).isNull();
    assertThat(find("lib.Calls", "lib.Calls#spread(java.lang.String,java.lang.String)", MemberLookup.Match.VARARGS)).isNotNull();
    assertThat(find("lib.Calls", "lib.Calls#take()", MemberLookup.Match.VARARGS)).isNull();
    assertThat(find("lib.Calls", "lib.Calls#gen(java.util.List<java.util.Map<K,V>>)", MemberLookup.Match.TYPED)).isNotNull();
    assertThat(find("lib.Calls", "lib.Calls#take(int)", MemberLookup.Match.TYPED)).isNull();
    assertThat(find("lib.Calls", "lib.Calls#fromParent()", MemberLookup.Match.TYPED)).isNotNull();
    assertThat(find("lib.Calls", "lib.Calls#<init>()", MemberLookup.Match.TYPED)).isNull();
    assertThat(find("lib.Proj", "lib.Proj#run(1)", MemberLookup.Match.ARITY)).isNotNull();
    assertThat(find("lib.Proj", "lib.Proj#run(long)", MemberLookup.Match.TYPED)).isNull();
    assertThat(find("lib.Proj", "lib.Proj#run()", MemberLookup.Match.ARITY)).isNull();
  }

  private JsonObject find(String owner, String id, MemberLookup.Match match) {
    return lookup.findMember(owner, SemaFacts.parseMember(id), new HashSet<>(), match);
  }

  @Test
  void inherited_library_members_are_owned_by_the_type_declaring_them() {
    assertThat(sema.resolve("lib.Calls#fromParent()").owner().name()).isEqualTo("Parent");
    assertThat(sema.resolve("lib.Calls#two(int)").owner().name()).isEqualTo("Calls");
    assertThat(lookup.declaringType("lib.Calls", new JsonObject(), new HashSet<>())).isNull();
  }

  @Test
  void a_closed_type_loader_leaves_types_undeclared_and_unknown() {
    JSema closed = new JSema();
    closed.loadTypes(names -> null);

    assertThat(closed.declaresType("lib.Missing")).isFalse();
    assertThat(closed.typeSymbol("lib.Missing").isTypeSymbol()).isFalse();
  }
}
