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

import java.util.List;
import org.junit.jupiter.api.Test;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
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

class InvocationConverterTest {

  @Test
  void a_bound_method_of_another_arity_is_unknown() {
    JTypeFixtures.ServerDocument parsed = parse("Imports.java", """
      import static java.lang.Math.abs;
      class Imports {
        int f(int x) { return abs(x); }
      }
      """, 21);
    CompilationUnitTree unit = convert(parsed, where(node -> node.getRefsList().stream().anyMatch(ref -> ref.getTarget().equals("java.lang.Math#abs(int)")),
      node -> node.toBuilder().setText("max").clearRefs().addRefs(Ref.newBuilder().setAccess("r").setOutcome("bound").setTarget("java.lang.Math#max(int,int)")).build()), 21);

    List<MethodInvocationTree> calls = all(unit, MethodInvocationTree.class).stream()
      .filter(call -> call.methodSelect() instanceof IdentifierTree name && name.name().equals("max"))
      .toList();

    assertThat(calls).isNotEmpty().allSatisfy(call -> {
      assertThat(call.methodSymbol().isUnknown()).isTrue();
      assertThat(call.methodSymbol().name()).isEqualTo("max");
    });
  }

  @Test
  void a_lambda_argument_creating_an_object_is_translated() {
    JTypeFixtures.ServerDocument parsed = parse("Initializers.java", """
      import java.util.ArrayList;
      import java.util.List;
      import java.util.function.Supplier;
      class Initializers {
        List<Supplier<Object>> items = new ArrayList<>();
        { items.add(() -> null); }
      }
      """, 21);
    Node creation = inner("object_creation_expression", leaf("new", "new", 6, 20),
      leaf("type_identifier", "Object", 6, 24).toBuilder().setField("type").addRefs(Ref.newBuilder().setAccess("ref").setOutcome("bound").setTarget("java.lang.Object")).build(),
      inner("argument_list", leaf("(", "(", 6, 30), leaf(")", ")", 6, 31)).toBuilder().setField("arguments").build()).toBuilder().setField("body").build();
    CompilationUnitTree unit = convert(parsed, where(kind("lambda_expression").and(node -> node.getStartLine() == 6),
      node -> replaceBody(node, creation)), 21);

    LambdaExpressionTree lambda = all(unit, LambdaExpressionTree.class).get(0);

    assertThat(lambda.body()).isInstanceOfSatisfying(NewClassTree.class, created -> assertThat(created.symbolType().is("java.lang.Object")).isTrue());
    assertThat(((MethodInvocationTree) lambda.parent().parent()).methodSymbol().name()).isEqualTo("add");
  }

  @Test
  void a_creation_keeps_its_constructor_type_arguments() {
    JTypeFixtures.ServerDocument parsed = parse("Creation.java", """
      class Creation {
        Object f() { return new Object(); }
      }
      """, 21);
    Node typeArguments = inner("type_arguments", leaf("<", "<", 2, 25), leaf("type_identifier", "Other", 2, 26), leaf(">", ">", 2, 31)).toBuilder().setField("type_arguments").build();
    CompilationUnitTree unit = convert(parsed, where(kind("object_creation_expression").and(node -> node.getStartLine() == 2),
      node -> node.toBuilder().addChildren(1, typeArguments).build()), 21);

    NewClassTree creation = all(unit, NewClassTree.class).get(0);

    assertThat(creation.typeArguments()).hasSize(1);
    assertThat(((TypeTree) creation.typeArguments().get(0)).symbolType().name()).isEqualTo("Other");
  }

  @Test
  void dropping_or_rebinding_a_call_updates_method_usages() {
    JTypeFixtures.ServerDocument parsed = parse("Overloads.java", """
      class Overloads {
        void call(int a) {}
        void call(int a, int b) {}
        void test() {
          call(1);
        }
      }
      """, 21);
    CompilationUnitTree dropped = convert(parsed, where(
      node -> node.getStartLine() == 5 && node.getRefsList().stream().anyMatch(ref -> ref.getTarget().equals("Overloads#call(int)")),
      node -> node.toBuilder().clearRefs().addRefs(Ref.newBuilder().setAccess("r").setOutcome("bound").setTarget("Overloads#call(int,int)")).build()), 21);

    MethodTree twoIntArgs = all(dropped, MethodTree.class).stream()
      .filter(method -> method.simpleName().name().equals("call") && method.parameters().size() == 2 && method.parameters().get(0).type().symbolType().is("int"))
      .findFirst().orElseThrow();
    assertThat(twoIntArgs.symbol().usages()).noneMatch(use -> use.firstToken().range().start().line() == 5);

    CompilationUnitTree rebound = convert(parsed, where(
      node -> node.getStartLine() == 5 && node.getRefsList().stream().anyMatch(ref -> ref.getTarget().equals("Overloads#call(int)")),
      node -> node.toBuilder().clearRefs().addRefs(Ref.newBuilder().setAccess("r").setOutcome("bound").setTarget("Overloads#call(1)")).build()), 21);

    MethodTree oneIntArg = all(rebound, MethodTree.class).stream()
      .filter(method -> method.simpleName().name().equals("call") && method.parameters().size() == 1 && method.parameters().get(0).type().symbolType().is("int"))
      .findFirst().orElseThrow();
    assertThat(oneIntArg.symbol().usages()).anyMatch(use -> use.firstToken().range().start().line() == 5);
  }

  private static Node replaceBody(Node lambda, Node body) {
    Node.Builder builder = lambda.toBuilder().clearChildren();
    lambda.getChildrenList().forEach(child -> builder.addChildren("body".equals(child.getField()) ? body : child));
    return builder.build();
  }
}
