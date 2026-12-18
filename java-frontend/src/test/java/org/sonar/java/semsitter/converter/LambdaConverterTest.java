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
import org.sonar.java.semsitter.JMethodSymbol;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.tree.BlockTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.MethodReferenceTree;
import org.sonar.plugins.java.api.tree.RecordPatternTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypeTree;
import org.sonarsource.semsitter.wire.Node;
import org.sonarsource.semsitter.wire.Ref;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.all;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.convert;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.inner;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.kind;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.leaf;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.parse;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.where;

class LambdaConverterTest {

  private static final String LAMBDAS_SOURCE = """
    import java.util.function.BiFunction;
    import java.util.function.Function;
    class Lambdas {
      void f() {
        BiFunction<Integer, Integer, Integer> sum = (x, y) -> x + y;
        BiFunction<Integer, Integer, Integer> block = (Integer x, Integer y) -> { return x + y; };
        Function<Object, String> ref = Object::toString;
        Function<String, String> upper = String::toUpperCase;
      }
    }
    """;

  @Test
  void a_method_reference_keeps_its_explicit_type_arguments() {
    JTypeFixtures.ServerDocument parsed = parse("Lambdas.java", LAMBDAS_SOURCE, 21);
    Node typeArguments = inner("type_arguments", leaf("<", "<", 7, 45), leaf("type_identifier", "Missing", 7, 46), leaf(">", ">", 7, 53));
    CompilationUnitTree unit = convert(parsed, where(kind("method_reference").and(node -> node.getStartLine() == 7),
      node -> node.toBuilder().addChildren(2, typeArguments).build()), 21);

    MethodReferenceTree reference = all(unit, MethodReferenceTree.class).stream().filter(tree -> tree.method().name().equals("toString")).findFirst().orElseThrow();

    assertThat(reference.typeArguments()).hasSize(1);
    assertThat(((TypeTree) reference.typeArguments().get(0)).symbolType().name()).isEqualTo("Missing");
  }

  @Test
  void an_unbound_reference_to_a_method_returning_a_class_variable_is_translated() {
    JTypeFixtures.ServerDocument parsed = parse("Lambdas.java", LAMBDAS_SOURCE, 21);
    CompilationUnitTree unit = convert(parsed, where(node -> node.getStartLine() == 8 && node.getRefsCount() > 0, LambdaConverterTest::optionalGet), 21);

    MethodReferenceTree reference = all(unit, MethodReferenceTree.class).stream().filter(tree -> tree.method().name().equals("get")).findFirst().orElseThrow();

    assertThat(reference.method().symbol().owner().name()).isEqualTo("Optional");
    assertThat(((ExpressionTree) reference.expression()).symbolType().is("java.util.Optional")).isTrue();
  }

  @Test
  void classes_and_lambdas_nested_in_a_lambda_body_own_their_declarations() {
    JTypeFixtures.ServerDocument parsed = parse("Lambdas.java", LAMBDAS_SOURCE, 21);
    Node local = inner("class_declaration", leaf("class", "class", 6, 78), field(leaf("identifier", "Local", 6, 84), "name"),
      field(inner("class_body", leaf("{", "{", 6, 90), leaf("}", "}", 6, 91)), "body"));
    Node nested = inner("expression_statement", inner("lambda_expression",
      field(inner("formal_parameters", leaf("(", "(", 6, 93), leaf(")", ")", 6, 94)), "parameters"), leaf("->", "->", 6, 96),
      field(inner("block", leaf("{", "{", 6, 99), leaf("}", "}", 6, 100)), "body")), leaf(";", ";", 6, 101));
    CompilationUnitTree unit = convert(parsed, where(kind("block").and(node -> node.getStartLine() == 6),
      node -> node.toBuilder().addChildren(1, local).addChildren(2, nested).build()), 21);

    LambdaExpressionTree typed = all(unit, LambdaExpressionTree.class).stream().filter(lambda -> lambda.parameters().size() == 2 && lambda.body().is(Tree.Kind.BLOCK)).findFirst().orElseThrow();

    assertThat(((BlockTree) typed.body()).body()).extracting(Tree::kind).containsExactly(Tree.Kind.CLASS, Tree.Kind.EXPRESSION_STATEMENT, Tree.Kind.RETURN_STATEMENT);
    assertThat(typed.symbolType().is("java.util.function.BiFunction")).isTrue();
  }

  @Test
  void a_lambda_with_fewer_parameters_than_its_target_keeps_its_parameter_owners() {
    JTypeFixtures.ServerDocument parsed = parse("Lambdas.java", LAMBDAS_SOURCE, 21);
    CompilationUnitTree unit = convert(parsed, where(kind("inferred_parameters").and(node -> node.getStartLine() == 5), LambdaConverterTest::firstParameterOnly), 21);

    LambdaExpressionTree sum = all(unit, LambdaExpressionTree.class).stream().filter(lambda -> lambda.arrowToken().range().start().line() == 5).findFirst().orElseThrow();

    assertThat(sum.parameters()).hasSize(1);
    Symbol owner = sum.parameters().get(0).symbol().owner();
    assertThat(owner instanceof JMethodSymbol method && method.id != null && method.id.startsWith("java.util.function.BiFunction#apply")).isFalse();
  }

  @Test
  void generic_record_pattern_substitutes_component_types_and_unnamed_variables() {
    JTypeFixtures.ServerDocument parsed = parse("RecordPatterns.java", """
      record Pair<T>(String label, T value) {}
      class RecordPatterns {
        int f(Object o) {
          return switch (o) {
            case Pair<Number>(var l, _) -> l.length();
            default -> 0;
          };
        }
      }
      """, 22);
    CompilationUnitTree unit = convert(parsed, node -> node, 22);

    RecordPatternTree pattern = all(unit, RecordPatternTree.class).get(0);

    assertThat(pattern.componentTypes()).hasSize(2);
    assertThat(pattern.componentTypes().get(0).is("java.lang.String")).isTrue();
    assertThat(pattern.componentTypes().get(1).is("java.lang.Number")).isTrue();
  }

  private static Node firstParameterOnly(Node parameters) {
    Node.Builder builder = parameters.toBuilder().clearChildren();
    parameters.getChildrenList().stream().filter(child -> !",".equals(child.getText()) && !"y".equals(child.getText())).forEach(builder::addChildren);
    return builder.build();
  }

  private static Node optionalGet(Node node) {
    return switch (node.getText()) {
      case "String" -> retarget(node.toBuilder().setText("Optional").build(), "ref", "java.util.Optional`1");
      case "toUpperCase" -> retarget(node.toBuilder().setText("get").build(), "r", "java.util.Optional#get()");
      default -> node;
    };
  }

  private static Node retarget(Node node, String access, String target) {
    return node.toBuilder().clearRefs().addRefs(Ref.newBuilder().setAccess(access).setOutcome("bound").setTarget(target)).build();
  }

  private static Node field(Node node, String name) {
    return node.toBuilder().setField(name).build();
  }
}
