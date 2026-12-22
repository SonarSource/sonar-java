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

import java.util.List;
import org.junit.jupiter.api.Test;
import org.sonar.plugins.java.api.semantic.Symbol;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.JTypeFixtures.library;
import static org.sonar.java.semsitter.JTypeFixtures.member;

class ParameterizedMembersTest {

  private static final String BOX = "lib.Box";
  private static final String T = "{\"id\": \"T\", \"kind\": \"typevar\"}";

  private final JTypeFixtures fixtures = new JTypeFixtures(
    library(BOX, "\"typeParameters\": 1, \"typeVars\": [\"T\"], \"typeVarBounds\": [[{\"id\": \"java.lang.Object\", \"args\": []}]]",
      member("put", "(Ljava/lang/Object;)Z", "\"paramVars\": [\"c0\"], \"paramTypes\": [" + T + "], \"retType\": {\"id\": \"boolean\"}"),
      member("size", "()I", "\"retType\": {\"id\": \"int\"}"),
      member("of", "(Ljava/lang/Object;)Llib/Box;", "\"static\": true, \"typeVars\": [\"E\"], \"paramVars\": [\"m0\"], \"paramTypes\": [{\"id\": \"E\", \"kind\": \"typevar\"}]"),
      member("type", "()Ljava/lang/Class;", "\"retType\": {\"id\": \"java.lang.Class\", \"args\": [{\"kind\": \"wildcard\"}]}")));

  @Test
  void a_parameterized_view_reads_the_parameters_of_its_methods_for_its_type_arguments() {
    JTypeSymbol view = (JTypeSymbol) fixtures.type(BOX, fixtures.string()).symbol();
    JTypeSymbol generic = (JTypeSymbol) fixtures.type(BOX).symbol();

    // A parameter that is a type variable
    assertThat(named(view, "put").parameterTypes()).containsExactly(fixtures.string());
    assertThat(view.membersNamed("put").get(0)).isEqualTo(named(generic, "put"));
    assertThat(((JMethodSymbol) view.membersNamed("put").get(0)).parameterTypes()).containsExactly(fixtures.string());
    assertThat(named(view, "put").owner()).isSameAs(view);

    // The lookup by name and the list of all members hand out the same view
    assertThat(view.membersNamed("put").get(0)).isSameAs(named(view, "put"));
    assertThat(view.membersNamed("put").get(0)).isSameAs(view.membersNamed("put").get(0));

    // A method without type variables stays the declared symbol
    assertThat(named(view, "size")).isSameAs(named(generic, "size"));

    // The generic declaration keeps the declared parameters, with their type variable; the descriptor reads them erased
    assertThat(generic.memberSymbols()).isSameAs(fixtures.type(BOX).symbol().memberSymbols());
    assertThat(named(generic, "put").parameterTypes()).hasSize(1).allMatch(org.sonar.plugins.java.api.semantic.Type::isTypeVar);
    assertThat(((JMethodSymbol) named(generic, "put")).erasedParameterTypes()).containsExactly(fixtures.object());
  }

  @Test
  void a_static_method_of_a_parameterized_view_is_the_declared_one_and_views_follow_type_changes() {
    JTypeSymbol view = (JTypeSymbol) fixtures.type(BOX, fixtures.integer()).symbol();
    JTypeSymbol generic = (JTypeSymbol) fixtures.type(BOX).symbol();

    assertThat(named(view, "of")).isSameAs(named(generic, "of"));
    assertThat(view.membersNamed("of")).containsExactly(named(generic, "of"));
    assertThat(named(view, "put").parameterTypes()).containsExactly(fixtures.integer());
    fixtures.sema.invalidateTypeCaches();
    assertThat(named(view, "put").parameterTypes()).containsExactly(fixtures.integer());
  }

  @Test
  void a_library_method_returning_a_wildcard_parameterization_declares_it() {
    JMethodSymbol type = named((JTypeSymbol) fixtures.type(BOX).symbol(), "type");

    assertThat(type.returnType().type().isParameterized()).isTrue();
    assertThat(type.returnType().type().typeArguments()).hasSize(1);
    assertThat(type.returnType().type()).isSameAs(fixtures.type("java.lang.Class", JType.wildcard(fixtures.sema, fixtures.object())));
  }

  @Test
  void a_parameterization_is_one_instance_so_that_checks_can_compare_types_by_identity() {
    JType strings = fixtures.type("java.util.List", fixtures.string());

    assertThat(fixtures.type("java.util.List", fixtures.string())).isSameAs(strings);
    assertThat(fixtures.type("java.util.Map", strings, fixtures.string())).isSameAs(fixtures.type("java.util.Map", strings, fixtures.string()));

    // A type variable or a capture is never shared: it stays a fresh instance
    JType variable = JType.typeVar(fixtures.sema, "E", "lib.Other<E>::<E>");
    assertThat(fixtures.type("java.util.List", variable)).isNotSameAs(fixtures.type("java.util.List", variable));
    JType captured = fixtures.capture(fixtures.string());
    assertThat(fixtures.type("java.util.List", captured)).isNotSameAs(fixtures.type("java.util.List", captured));
  }

  private static JMethodSymbol named(JTypeSymbol type, String name) {
    List<Symbol> found = type.memberSymbols().stream().filter(member -> member.name().equals(name)).toList();
    assertThat(found).hasSize(1);
    return (JMethodSymbol) found.get(0);
  }
}
