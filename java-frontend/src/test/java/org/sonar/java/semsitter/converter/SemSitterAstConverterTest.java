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

import com.google.gson.JsonObject;
import com.sonar.sslr.api.RecognitionException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.sonar.java.semsitter.JMethodSymbol;
import org.sonar.java.semsitter.JSema;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.EnumConstantTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.SyntaxTrivia;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.VariableTree;
import org.sonarsource.semsitter.wire.Document;
import org.sonarsource.semsitter.wire.Node;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.all;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.convert;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.kind;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.leaf;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.mutate;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.parse;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.text;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.where;

class SemSitterAstConverterTest {

  private static final Function<Set<String>, JsonObject> NO_TYPES = names -> new JsonObject();

  private static final String OUTER_SOURCE = """
    package p;
    public class Outer {
      enum Color {
        RED(1), BLUE(2);
        Color(int code) {}
      }
    }
    """;

  private static final String IMPLICIT_SOURCE = """
    /// Greets `name`.
    void greet(String name) {}
    void main() { greet("world"); }
    """;

  @Test
  void enum_constant_calls_the_enum_constructor() {
    JTypeFixtures.ServerDocument parsed = parse("p/Outer.java", OUTER_SOURCE, 17);
    List<EnumConstantTree> constants = enumConstants(convert(parsed.document(), parsed.types(), 17));

    assertThat(constants).extracting(constant -> constant.initializer().methodSymbol().name()).containsExactly("<init>", "<init>");
    assertThat(constants).allSatisfy(constant -> assertThat(((VariableTree) constant).symbol().isVariableSymbol()).isTrue());
  }

  @Test
  void enum_constant_of_an_unknown_enum_calls_an_unknown_constructor() {
    JTypeFixtures.ServerDocument parsed = parse("p/Outer.java", OUTER_SOURCE, 17);
    List<EnumConstantTree> constants = enumConstants(convert(parsed.document(), NO_TYPES, 17));

    assertThat(constants).extracting(constant -> constant.initializer().methodSymbol()).containsOnly(Symbol.MethodSymbol.UNKNOWN_METHOD);
    assertThat(constants).allSatisfy(constant -> assertThat(((VariableTree) constant).symbol().isVariableSymbol()).isTrue());
  }

  @Test
  void an_unresolved_method_is_owned_by_the_unknown_type() {
    JMethodSymbol method = new JMethodSymbol(new JSema(), null, "log");
    method.unknown(true);

    assertThat(method.owner()).isSameAs(Symbol.TypeSymbol.UNKNOWN_TYPE);
    assertThat(((Symbol.TypeSymbol) method.owner()).memberSymbols()).isEmpty();
  }

  @Test
  void a_broken_document_is_rejected_at_its_first_missing_node() {
    JTypeFixtures.ServerDocument parsed = parse("Imports.java", "import java.util.List;\nclass Imports {}\n", 21);
    Document missingSemicolon = mutate(parsed.document(), where(kind(";"), node -> node.toBuilder().setMissing(true).build())).toBuilder().setHasError(true).build();
    Document noProblemNode = parsed.document().toBuilder().setHasError(true).build();

    var types = parsed.types();
    assertThatThrownBy(() -> convert(missingSemicolon, types, 21)).isInstanceOf(RecognitionException.class)
      .hasMessage("Parse error at line 1 column 22: Syntax error");
    assertThatThrownBy(() -> convert(noProblemNode, types, 21)).isInstanceOf(RecognitionException.class)
      .hasMessage("Parse error at line 1 column 1: Syntax error");
  }

  @Test
  void top_level_semicolons_are_empty_statements() {
    JTypeFixtures.ServerDocument imports = parse("Imports.java", "import java.util.List;\nclass Imports {}\n", 21);
    Node program = imports.document().getTree().toBuilder()
      .addChildren(1, leaf(";", ";", 1, 23))
      .addChildren(leaf(";", ";", 3, 0))
      .build();
    JTypeFixtures.ServerDocument implicitParsed = parse("ImplicitClass.java", IMPLICIT_SOURCE, 25);
    Node implicitProgram = implicitParsed.document().getTree().toBuilder().addChildren(leaf(";", ";", 4, 0)).build();

    CompilationUnitTree unit = convert(imports.document().toBuilder().setTree(program).build(), imports.types(), 21);
    CompilationUnitTree implicit = convert(implicitParsed.document().toBuilder().setTree(implicitProgram).build(), implicitParsed.types(), 25);

    assertThat(unit.imports()).hasSize(2).last().matches(tree -> tree.is(Tree.Kind.EMPTY_STATEMENT));
    assertThat(unit.types()).extracting(Tree::kind).containsExactly(Tree.Kind.CLASS, Tree.Kind.EMPTY_STATEMENT);
    assertThat(((ClassTree) implicit.types().get(0)).members()).last().matches(tree -> tree.is(Tree.Kind.EMPTY_STATEMENT));
  }

  @Test
  void records_are_classes_before_java_16() {
    JTypeFixtures.ServerDocument parsed = parse("Declarations.java", "record Point(int x, int y) {}\n", 21);
    CompilationUnitTree before = convert(parsed.document(), parsed.types(), 15);
    CompilationUnitTree after = convert(parsed.document(), parsed.types(), 16);

    assertThat(all(before, ClassTree.class)).noneMatch(tree -> tree.is(Tree.Kind.RECORD));
    assertThat(all(after, ClassTree.class)).anyMatch(tree -> tree.is(Tree.Kind.RECORD));
  }

  @Test
  void the_implicit_class_is_the_one_the_scan_declared_whatever_the_path() {
    JTypeFixtures.ServerDocument parsed = parse("ImplicitClass.java", IMPLICIT_SOURCE, 25);
    Document document = parsed.document();

    assertThat(implicitClass(document.toBuilder().setPath("dir/ImplicitClass").build(), parsed.types()).symbol().name()).isEqualTo("ImplicitClass");
    assertThat(implicitClass(document, parsed.types()).symbol().name()).isEqualTo("ImplicitClass");
    assertThat(implicitClass(document.toBuilder().clearPath().build(), parsed.types()).symbol().name()).isEqualTo("ImplicitClass");
  }

  @Test
  void a_line_comment_ending_with_a_carriage_return_drops_it() {
    JTypeFixtures.ServerDocument parsed = parse("ImplicitClass.java", IMPLICIT_SOURCE, 25);
    Document document = mutate(parsed.document(), where(text("/// Greets `name`."), node -> node.toBuilder().setText("/// Greets `name`.\r").build()));

    MethodTree greet = (MethodTree) implicitClass(document, parsed.types()).members().get(0);

    assertThat(greet.firstToken().trivias()).extracting(SyntaxTrivia::comment).containsExactly("/// Greets `name`.");
  }

  private static ClassTree implicitClass(Document document, Function<Set<String>, JsonObject> types) {
    return (ClassTree) convert(document, types, 25).types().get(0);
  }

  private static List<EnumConstantTree> enumConstants(CompilationUnitTree unit) {
    List<EnumConstantTree> constants = new ArrayList<>();
    unit.accept(new BaseTreeVisitor() {
      @Override
      public void visitEnumConstant(EnumConstantTree tree) {
        constants.add(tree);
        super.visitEnumConstant(tree);
      }
    });
    return constants;
  }
}
