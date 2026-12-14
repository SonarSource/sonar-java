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
import org.sonar.plugins.java.api.semantic.Type;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.JTypeFixtures.library;
import static org.sonar.java.semsitter.JTypeFixtures.member;

class SubstitutionTest {

  private static final String BOX = "lib.Box";
  private static final String LIST = "java.util.List";
  private static final String ARRAY_LIST = "java.util.ArrayList";
  private static final String OBJECT = "java.lang.Object";
  private static final String T = "{\"id\": \"T\", \"kind\": \"typevar\"}";
  private static final String BOX_VARIABLES = "\"typeParameters\": 1, \"typeVars\": [\"T\"]";

  private final JTypeFixtures fixtures = new JTypeFixtures(
    library(BOX, BOX_VARIABLES,
      member("put", "(Ljava/lang/Object;)V", "\"paramVars\": [\"c0\"], \"paramTypes\": [" + T + "]"),
      member("named", "(Ljava/util/List;)V", "\"paramVars\": [\"\"], \"paramTypes\": [{\"id\": \"java.util.List\", \"args\": [{\"id\": \"java.lang.String\"}]}]")),
    "{\"lib.Bare\": {\"origin\": \"classpath\", \"kind\": \"class\", \"super\": \"java.lang.Object\", \"typeParameters\": 1, \"typeVars\": [\"T\"]}}");
  private final Substitution substitution = fixtures.sema.substitution();
  private final JType variable = JType.typeVar(fixtures.sema, "T", "T");

  @Test
  void member_type_reads_the_declaring_arguments() {
    assertThat(substitution.asMemberOf(variable, box(fixtures.string()))).isEqualTo(fixtures.string());
    assertThat(substitution.asMemberOf(variable, fixtures.type(BOX))).isSameAs(variable);
    assertThat(substitution.asMemberOf(variable, Type.UNKNOWN)).isSameAs(variable);
    assertThat(substitution.asMemberOf(Type.UNKNOWN, box(fixtures.string()))).isSameAs(Type.UNKNOWN);
  }

  @Test
  void supertype_is_instantiated_with_the_arguments_of_its_subtype() {
    JType declared = fixtures.type(LIST, JType.typeVar(fixtures.sema, "E", "E"));

    assertThat(substitution.instantiateSupertype(fixtures.type(ARRAY_LIST, fixtures.string()), declared)).isEqualTo(fixtures.type(LIST, fixtures.string()));
    assertThat(substitution.instantiateSupertype(fixtures.type(ARRAY_LIST), declared)).isSameAs(declared);
    assertThat(substitution.instantiateSupertype(fixtures.type(ARRAY_LIST, fixtures.string()), Type.UNKNOWN)).isSameAs(Type.UNKNOWN);
    assertThat(substitution.instantiateSupertype(fixtures.type("lib.Undeclared", fixtures.string()), declared)).isEqualTo(declared);
  }

  @Test
  void class_variable_argument_is_read_from_the_declaring_type() {
    JMethodSymbol put = method(BOX, "put", OBJECT);

    assertThat(substitution.classVariableArgument(put, 0, box(fixtures.string()))).isEqualTo(fixtures.string());
    assertThat(substitution.classVariableArgument(put, 1, box(fixtures.string()))).isNull();
    assertThat(substitution.classVariableArgument(put, 0, fixtures.type(BOX))).isNull();
    assertThat(substitution.classVariableArgument(method(BOX, "named", LIST), 0, box(fixtures.string()))).isNull();
    assertThat(substitution.classVariableArgument(put, 0, fixtures.type("lib.Undeclared", fixtures.string()))).isNull();
    assertThat(substitution.classVariableArgument(put, 0, fixtures.type(LIST, fixtures.string()))).isNull();
  }

  @Test
  void generic_member_needs_a_declaration_with_its_signature() {
    JMethodSymbol bare = new JMethodSymbol(fixtures.sema, "lib.Bare#get()", "get");
    bare.owner(fixtures.type("lib.Bare").symbol());
    bare.parameterTypes(List.of());

    assertThat(substitution.lookupGenericMember(bare)).isNull();
    assertThat(substitution.lookupGenericMember(method(BOX, "put", OBJECT))).isNotNull();
  }

  @Test
  void parameters_named_by_a_type_variable_match_any_erasure() {
    JMethodSymbol unknown = boxMethod(Type.UNKNOWN);
    JMethodSymbol variableParameter = boxMethod(variable);
    JMethodSymbol local = boxMethod(fixtures.type("lib.Box::Local"));
    JMethodSymbol other = boxMethod(fixtures.string());

    assertThat(substitution.lookupGenericMember(unknown)).isNotNull();
    assertThat(substitution.lookupGenericMember(variableParameter)).isNotNull();
    assertThat(substitution.lookupGenericMember(local)).isNotNull();
    assertThat(substitution.lookupGenericMember(other)).isNull();
  }

  private JMethodSymbol boxMethod(Type parameter) {
    JMethodSymbol method = new JMethodSymbol(fixtures.sema, "lib.Box#put(java.lang.Object)", "put");
    method.owner(fixtures.type(BOX).symbol());
    method.parameterTypes(List.of(parameter));
    return method;
  }

  private JType box(JType argument) {
    return fixtures.type(BOX, argument);
  }

  private JMethodSymbol method(String owner, String name, String... parameters) {
    return fixtures.method(owner, name, parameters);
  }
}
