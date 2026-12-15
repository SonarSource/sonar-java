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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.tree.AnnotationTree;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.ImportTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.VariableTree;
import org.sonarsource.semsitter.wire.Document;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.TranslationStateFixtures.all;
import static org.sonar.java.semsitter.TranslationStateFixtures.mutate;
import static org.sonar.java.semsitter.TranslationStateFixtures.recorded;
import static org.sonar.java.semsitter.TranslationStateFixtures.text;
import static org.sonar.java.semsitter.TranslationStateFixtures.where;

class CompilerWarningsTest {

  private static final String SOURCE = """
    class A {
      int plain;
      volatile int shared;
      void m(int local) {
        int inner = 0;
        plain = plain;
        shared = shared;
        local += local;
        inner = local;
      }
    }
    """;

  @TempDir
  Path baseDir;

  @Test
  void a_reference_names_its_type_and_the_parameter_types_of_a_method() {
    assertThat(CompilerWarnings.referenceNames("Foo#bar(List, Map) the label")).containsExactly("Foo", "List", "Map");
    assertThat(CompilerWarnings.referenceNames("#m(A)")).containsExactly("m", "A");
  }

  @Test
  void a_qualified_parameter_type_names_only_its_first_segment() {
    assertThat(CompilerWarnings.referenceNames("#m(java.util.List, Map)")).containsExactly("m", "java", "Map");
  }

  @Test
  void a_reference_wrapped_onto_a_continuation_line_is_read_without_its_star() {
    assertThat(CompilerWarnings.javadocReferenceNames("/**\n * {@link\n * Foo}\n * @see\n *   Bar\n */")).containsExactly("Foo", "Bar");
    assertThat(CompilerWarnings.javadocReferenceNames("/// [Baz]")).containsExactly("Baz");
  }

  @Test
  void a_deprecated_tag_starts_a_javadoc_line() {
    assertThat(CompilerWarnings.hasDeprecatedTag("/**\n * Tests.\n *\n * @deprecated gone in 2.0.\n */")).isTrue();
    assertThat(CompilerWarnings.hasDeprecatedTag("/** @deprecated gone */")).isTrue();
    assertThat(CompilerWarnings.hasDeprecatedTag("/** The {@code @deprecated} tag and @deprecatedFoo are not it. */")).isFalse();
  }

  @Test
  void the_description_after_a_reference_names_nothing() {
    assertThat(CompilerWarnings.referenceNames("IllegalStateException if the cache (Set by init) is stale")).containsExactly("IllegalStateException");
    assertThat(CompilerWarnings.referenceNames("#m(A)) label (B)")).containsExactly("m", "A");
  }

  @Test
  void only_a_plain_self_assignment_of_a_non_volatile_variable_has_no_effect() throws Exception {
    List<AssignmentExpressionTree> assignments = new ArrayList<>();
    parse().accept(new BaseTreeVisitor() {
      @Override
      public void visitAssignmentExpression(AssignmentExpressionTree tree) {
        assignments.add(tree);
        super.visitAssignmentExpression(tree);
      }
    });

    assertThat(assignments).extracting(CompilerWarnings::hasNoEffect).containsExactly(true, false, false, false);
  }

  @Test
  void only_the_comments_of_members_and_types_document_a_declaration() throws Exception {
    List<Tree> declarations = new ArrayList<>();
    parse().accept(new BaseTreeVisitor() {
      @Override
      public void visitClass(ClassTree tree) {
        declarations.add(tree);
        super.visitClass(tree);
      }

      @Override
      public void visitMethod(MethodTree tree) {
        declarations.add(tree);
        super.visitMethod(tree);
      }

      @Override
      public void visitVariable(VariableTree tree) {
        declarations.add(tree);
        super.visitVariable(tree);
      }
    });

    assertThat(declarations).extracting(CompilerWarnings::isDocumentedDeclaration).containsExactly(true, true, true, true, false, false);
  }

  @Test
  void a_deprecation_tag_in_the_javadoc_of_a_type_deprecates_it() {
    Document tagged = mutate(recorded("JavadocImports"), where(text("/** {@link List} */"), node -> node.toBuilder().setText("/** @deprecated  */").build()));

    CompilationUnitTree untouched = TranslationStateFixtures.translate("JavadocImports");
    CompilationUnitTree deprecated = TranslationStateFixtures.translate(tagged, 21);

    assertThat(all(untouched, ClassTree.class).get(0).symbol().isDeprecated()).isFalse();
    assertThat(all(deprecated, ClassTree.class).get(0).symbol().isDeprecated()).isTrue();
  }

  @Test
  void a_unit_with_an_import_the_compiler_cannot_resolve_reports_no_unused_import() {
    Document unresolvable = mutate(recorded("ImportOfDeclaredType"), where(text("util"), node -> node.toBuilder().setText("utyl").build()));

    assertThat(TreeDescription.warnings(TranslationStateFixtures.translate("ImportOfDeclaredType"))).anyMatch(warning -> warning.contains("UNUSED_IMPORT"));
    assertThat(TreeDescription.warnings(TranslationStateFixtures.translate(unresolvable, 21))).noneMatch(warning -> warning.contains("UNUSED_IMPORT"));
  }

  @Test
  void only_the_symbol_of_a_type_a_method_or_a_variable_is_marked_deprecated() {
    CompilationUnitTree unit = TranslationStateFixtures.translate("Declarations");
    MethodTree method = all(unit, MethodTree.class).stream().filter(declared -> "run".equals(declared.simpleName().name())).findFirst().orElseThrow();
    VariableTree field = all(unit, VariableTree.class).stream().filter(declared -> "names".equals(declared.simpleName().name())).findFirst().orElseThrow();
    ImportTree imported = all(unit, ImportTree.class).get(0);

    List<Symbol> marked = List.of(method.symbol(), field.symbol());
    assertThat(marked).noneMatch(Symbol::isDeprecated);
    CompilerWarnings.markDeprecated(method);
    CompilerWarnings.markDeprecated(field);
    CompilerWarnings.markDeprecated(imported);

    assertThat(marked).allMatch(Symbol::isDeprecated);
    assertThat(imported.symbol().isDeprecated()).isFalse();
  }

  @Test
  void only_a_suppression_of_unused_or_all_code_suppresses_unused_imports() throws Exception {
    String source = """
      @Deprecated class A {}
      @java.lang.SuppressWarnings(value = "all") class B {}
      @SuppressWarnings({"rawtypes", "unchecked"}) class C {}
      @SuppressWarnings(value = {"unused"}) class D {}
      @SuppressWarnings(D.UNUSED) class E {}
      @SuppressWarnings(1) class F {}
      """;
    Tree unit = Replays.parseWithEcj(baseDir, "A", source).get();

    assertThat(all(unit, AnnotationTree.class)).extracting(CompilerWarnings::suppressesUnused).containsExactly(false, true, false, true, false, false);
  }

  @Test
  void only_an_enum_constant_labelling_a_case_is_not_a_use_of_an_import() throws Exception {
    String source = """
      class S {
        enum Mode { ON, OFF }

        static final int LIMIT = 3;

        int m(Mode mode, int size) {
          switch (mode) {
            case ON:
              return mode == Mode.OFF ? 1 : 0;
            default:
              break;
          }
          switch (size) {
            case LIMIT:
              return 3;
            default:
              return 0;
          }
        }
      }
      """;
    List<IdentifierTree> names = new ArrayList<>();
    Replays.parseWithEcj(baseDir, "S", source).get().accept(new BaseTreeVisitor() {
      @Override
      public void visitIdentifier(IdentifierTree tree) {
        if (List.of("ON", "OFF", "LIMIT").contains(tree.name())) {
          names.add(tree);
        }
        super.visitIdentifier(tree);
      }
    });

    // An int constant labelling a case still uses its import, as does an enum constant elsewhere.
    assertThat(names).filteredOn(CompilerWarnings::isEnumCaseLabel).extracting(IdentifierTree::name).containsExactly("ON");
    assertThat(names).filteredOn(name -> name.parent().is(Tree.Kind.CASE_LABEL)).extracting(IdentifierTree::name).containsExactly("ON", "LIMIT");
  }

  private Tree parse() throws Exception {
    return Replays.parseWithEcj(baseDir, "A", SOURCE).get();
  }
}
