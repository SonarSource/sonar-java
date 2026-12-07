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
import com.sonar.sslr.api.RecognitionException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.sonar.java.model.JParseResult;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.BinaryExpressionTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Translates every recorded replay sample. The tree must have the shape ECJ gives for the same source, and the semantic
 * information must be the approved one in {@code replay/X.expected.txt}. Run with {@code -Dsemsitter.approve=true}
 * to approve the current translation.
 */
class ReplayTest {

  private static final Set<String> NOT_COMPILING = Set.of("Unresolved");

  private static JsonObject types;
  private static JsonObject packages;

  @TempDir
  Path baseDir;

  @BeforeAll
  static void loadRecordings() throws IOException {
    types = Replays.readJson(Replays.TYPES);
    packages = Replays.readJson(Replays.PACKAGES);
  }

  static List<String> samples() throws IOException {
    return Replays.samples();
  }

  @ParameterizedTest
  @MethodSource("samples")
  void same_tree_shape_as_ecj(String sample) throws Exception {
    String source = Replays.source(sample);
    JParseResult ecj = Replays.parseWithEcj(baseDir, sample, source);
    JParseResult semSitter = translate(sample);

    if (Replays.document(sample).getHasError()) {
      assertThatThrownBy(ecj::get).isInstanceOf(RecognitionException.class);
      assertThatThrownBy(semSitter::get).isInstanceOf(RecognitionException.class);
    } else {
      assertThat(TreeDescription.shape(semSitter.get())).containsExactlyElementsOf(TreeDescription.shape(ecj.get()));
    }
  }

  @ParameterizedTest
  @MethodSource("samples")
  void same_warnings_as_ecj(String sample) throws Exception {
    JParseResult semSitter = translate(sample);
    if (!Replays.document(sample).getHasError() && !NOT_COMPILING.contains(sample) && !Replays.isCorpus(sample)) {
      List<String> expected = TreeDescription.warnings(Replays.parseWithEcj(baseDir, sample, Replays.source(sample)).get());

      assertThat(TreeDescription.warnings(semSitter.get())).containsExactlyInAnyOrderElementsOf(expected);
      assertThat(((CompilationUnitTree) semSitter.get()).supportedWarningKinds()).containsExactlyInAnyOrderElementsOf(CompilerWarnings.SUPPORTED_KINDS);
    }
  }

  @ParameterizedTest
  @MethodSource("samples")
  void approved_semantics(String sample) throws Exception {
    List<String> actual = describe(translate(sample));

    Path approved = Replays.approved(sample);
    if (Boolean.getBoolean("semsitter.approve")) {
      Replays.write(approved, String.join("\n", actual) + "\n");
    }
    assertThat(actual).containsExactlyElementsOf(Replays.read(approved).lines().toList());
  }

  @Test
  void every_use_of_a_deprecated_enum_constant_is_deprecated() throws Exception {
    CompilationUnitTree unit = (CompilationUnitTree) translate("DeprecatedEnumConstants").get();
    List<String> uses = new ArrayList<>();
    unit.accept(new BaseTreeVisitor() {
      @Override
      public void visitIdentifier(IdentifierTree tree) {
        if (tree.symbol().isVariableSymbol() && !tree.symbol().isUnknown()) {
          uses.add(tree.name() + "=" + tree.symbol().metadata().isAnnotatedWith("java.lang.Deprecated"));
        }
      }
    });

    assertThat(uses).contains("OLD=true").doesNotContain("OLD=false", "CURRENT=true");
  }

  @Test
  void a_generic_library_method_is_parametrized() throws Exception {
    CompilationUnitTree unit = (CompilationUnitTree) translate("InheritedGenericCalls").get();
    List<String> calls = new ArrayList<>();
    unit.accept(new BaseTreeVisitor() {
      @Override
      public void visitMethodInvocation(MethodInvocationTree tree) {
        calls.add(tree.methodSymbol().name() + "=" + tree.methodSymbol().isParametrizedMethod());
        super.visitMethodInvocation(tree);
      }
    });

    assertThat(calls).contains("emptyList=true", "setBlockSize=false");
  }

  @Test
  void a_type_variable_inherits_from_the_class_it_is_bounded_by() throws Exception {
    CompilationUnitTree unit = (CompilationUnitTree) translate("TypeVariableBounds").get();
    List<String> operands = new ArrayList<>();
    unit.accept(new BaseTreeVisitor() {
      @Override
      public void visitBinaryExpression(BinaryExpressionTree tree) {
        Type type = tree.leftOperand().symbolType();
        if (type.isTypeVar()) {
          operands.add(type.name() + " extends " + type.symbol().superClass().fullyQualifiedName());
        }
        super.visitBinaryExpression(tree);
      }
    });

    assertThat(operands).containsExactly("E extends TypeVariableBounds$Element", "T extends TypeVariableBounds$Node");
  }

  private static List<String> describe(JParseResult result) {
    try {
      return TreeDescription.describe(result.get());
    } catch (Exception failure) {
      return List.of("FAILURE " + failure.getMessage());
    }
  }

  static JParseResult translate(String sample) throws IOException {
    SessionTypes session = new SessionTypes(names -> {
      JsonObject answer = new JsonObject();
      names.stream().filter(types::has).forEach(name -> answer.add(name, types.get(name)));
      return answer;
    });
    try {
      return SemSitterTranslator.translate(Replays.document(sample), session::get, ReplayTest::hasPackage, true, Replays.javaVersion(sample));
    } catch (RecognitionException syntaxError) {
      return JParseResult.failure(syntaxError);
    }
  }

  private static JSema.PackagePresence hasPackage(String name) {
    if (!packages.has(name) || packages.get(name).isJsonNull()) {
      return JSema.PackagePresence.UNKNOWN;
    }
    return JSema.PackagePresence.of(packages.get(name).getAsBoolean());
  }
}
