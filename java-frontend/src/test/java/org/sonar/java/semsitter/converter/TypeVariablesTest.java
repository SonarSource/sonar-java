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
package org.sonar.java.semsitter.converter;

import org.junit.jupiter.api.Test;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.TypeParameterTree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.all;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.convert;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.parse;

class TypeVariablesTest {

  @Test
  void a_type_variable_lists_its_bounds_and_its_interfaces() {
    JTypeFixtures.ServerDocument parsed = parse("Bounded.java", """
      class Bounded<T> {
        <R extends Runnable & Comparable<R>> void both(R value) {}
        Object self() {
          return this;
        }
      }
      """, 21);
    CompilationUnitTree unit = convert(parsed, node -> node, 21);

    TypeParameterTree parameter = all(unit, TypeParameterTree.class).stream().filter(tree -> "R".equals(tree.identifier().name())).findFirst().orElseThrow();
    Type variable = parameter.symbol().type();
    assertThat(variable.bounds()).extracting(Type::name).containsExactly("Runnable", "Comparable");
    assertThat(variable.symbol().interfaces()).extracting(Type::name).containsExactly("Runnable", "Comparable");
    MethodTree self = all(unit, MethodTree.class).stream().filter(tree -> "self".equals(tree.simpleName().name())).findFirst().orElseThrow();
    Type thisType = ((ReturnStatementTree) self.block().body().get(0)).expression().symbolType();
    assertThat(thisType.name()).isEqualTo("Bounded");
    assertThat(thisType.isRawType()).isFalse();
  }

  @Test
  void a_call_through_an_unchecked_conversion_returns_the_erasure() {
    JTypeFixtures.ServerDocument parsed = parse("Unchecked.java", """
      import java.util.List;
      interface Field<T> {
        Field<T> eq(Field<T> other);
      }
      class Unchecked {
        void f(Field<?> field, Field raw) {
          field.eq(raw);
        }
      }
      """, 21);
    CompilationUnitTree unit = convert(parsed, node -> node, 21);

    MethodInvocationTree call = all(unit, MethodInvocationTree.class).get(0);
    assertThat(call.symbolType().isRawType()).isTrue();
  }
}
