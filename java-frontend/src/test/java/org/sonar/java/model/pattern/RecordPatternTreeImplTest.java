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
package org.sonar.java.model.pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.sonar.java.model.JParserTestUtils;
import org.sonar.java.model.location.InternalPosition;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.PatternInstanceOfTree;
import org.sonar.plugins.java.api.tree.RecordPatternTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.SwitchStatementTree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

class RecordPatternTreeImplTest {

  @Test
  void test_pattern_tokens(){
    var code =
      """
      class Foo {
      
        record Bar(int x, String y){}
      
        void foo(Bar b){
          switch (b) {
            case Bar(var x, var y) -> {}
          }
        }
      }
      """;
    var cu = JParserTestUtils.parse(code);
    var clazz = (ClassTree) cu.types().get(0);
    var method = ((MethodTree) clazz.members().get(1));
    var switchh = (SwitchStatementTree) method.block().body().get(0);
    var caze = switchh.cases().get(0);
    var pattern = (RecordPatternTree) caze.labels().get(0).expressions().get(0);
    var firstToken = pattern.firstToken();
    var lastToken = pattern.lastToken();
    var start = firstToken.range().start();
    var end = lastToken.range().start();
    assertEquals("Bar", firstToken.text());
    assertEquals(")", lastToken.text());
    assertEquals(firstToken.range().end(), pattern.openParenToken().range().start());
    assertEquals(lastToken, pattern.closeParenToken());
    assertEquals(new InternalPosition(7, 12), start);
    assertEquals(new InternalPosition(7, 28), end);
    assertThat(pattern.componentTypes()).extracting(Type::fullyQualifiedName).containsExactly("int", "java.lang.String");
  }

  @Test
  void component_types_follow_record_order_after_generic_substitution() {
    RecordPatternTree pattern = parsePattern("Pair<Number>", "Pair(var label, Integer value)");

    assertThat(pattern.componentTypes()).extracting(Type::fullyQualifiedName).containsExactly("java.lang.String", "java.lang.Number");
  }

  @ParameterizedTest
  @ValueSource(strings = {"MissingRecord(var label, var value)", "Pair(var label)", "String(var value)"})
  void component_types_are_empty_for_an_invalid_record_pattern(String sourcePattern) {
    RecordPatternTree pattern = parsePattern("Object", sourcePattern);

    assertThat(pattern.componentTypes()).isEmpty();
  }

  @Test
  void component_types_default_to_empty() {
    RecordPatternTree pattern = mock(RecordPatternTree.class, CALLS_REAL_METHODS);

    assertThat(pattern.componentTypes()).isEmpty();
  }

  private static RecordPatternTree parsePattern(String parameterType, String pattern) {
    var cu = JParserTestUtils.parse("""
      class Example {
        record Pair<T>(String label, T value) {}

        boolean matches(%s input) {
          return input instanceof %s;
        }
      }
      """.formatted(parameterType, pattern));
    var clazz = (ClassTree) cu.types().get(0);
    var method = (MethodTree) clazz.members().get(1);
    var statement = (ReturnStatementTree) method.block().body().get(0);
    return (RecordPatternTree) ((PatternInstanceOfTree) statement.expression()).pattern();
  }

}
