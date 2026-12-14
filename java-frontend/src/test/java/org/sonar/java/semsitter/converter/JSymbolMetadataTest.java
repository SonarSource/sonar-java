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
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.SymbolMetadata;
import org.sonar.plugins.java.api.semantic.SymbolMetadata.AnnotationInstance;
import org.sonar.plugins.java.api.semantic.SymbolMetadata.NullabilityLevel;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.VariableTree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.convert;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.parse;

class JSymbolMetadataTest {

  private static final String SOURCE = """
    package p.meta;

    import java.lang.annotation.ElementType;
    import java.lang.annotation.Target;
    import java.util.List;
    import java.util.function.Function;

    @Target(ElementType.TYPE_USE)
    @interface TypeUseOnly {}

    @Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER, ElementType.LOCAL_VARIABLE, ElementType.TYPE})
    @interface Marker {
      String value() default "v";
    }

    @interface Nullable {}

    class BaseMeta {
      @Nullable
      String inherited() { return null; }
    }

    @Marker("cls")
    public class MetaSample extends BaseMeta {
      @Marker("fld")
      @TypeUseOnly String field;
      String @TypeUseOnly [][] matrix;
      java.lang.@TypeUseOnly String qualified;
      List<@TypeUseOnly String> parameterized;

      @Override
      String inherited() { return ""; }

      @TypeUseOnly public String typeUseOnModifier() { return ""; }

      @Marker("m")
      @TypeUseOnly List<@TypeUseOnly String> method(@Marker("p") String param) {
        @Marker("l") String local = param;
        Function<String, Integer> fn = x -> x.length();
        class LocalClass {}
        return List.of(local, fn.apply(param).toString(), new LocalClass().toString());
      }
    }
    """;

  private static final String DEFAULT_PKG = """
    class RootClass {
      String f;
    }
    """;

  @Test
  void reads_annotations_type_use_targets_parameters_metadata_and_nullability() {
    JTypeFixtures.ServerDocument parsed = parse("MetaSample.java", SOURCE, 21);
    CompilationUnitTree unit = convert(parsed.document(), parsed.types(), 21);

    ClassTree sampleClass = (ClassTree) unit.types().get(4);
    SymbolMetadata classMeta = sampleClass.symbol().metadata();
    assertThat(classMeta.isAnnotatedWith("p.meta.Marker")).isTrue();
    assertThat(classMeta.isAnnotatedWith("p.meta.Missing")).isFalse();
    assertThat(classMeta.valuesForAnnotation("p.meta.Marker")).hasSize(1);
    assertThat(classMeta.valuesForAnnotation("p.meta.Missing")).isNull();
    assertThat(classMeta.nullabilityData().level()).isEqualTo(NullabilityLevel.UNKNOWN);
    AnnotationInstance clsAnn = classMeta.annotations().get(0);
    assertThat(classMeta.findAnnotationTree(clsAnn)).isNotNull();

    for (var member : sampleClass.members()) {
      if (member instanceof VariableTree varTree) {
        SymbolMetadata meta = varTree.symbol().metadata();
        meta.annotations();
        meta.nullabilityData();
        meta.parametersMetadata();
        if ("field".equals(varTree.simpleName().name())) {
          assertThat(meta.isAnnotatedWith("p.meta.Marker")).isTrue();
          assertThat(meta.isAnnotatedWith("p.meta.TypeUseOnly")).isTrue();
        }
        for (AnnotationInstance ann : meta.annotations()) {
          assertThat(meta.findAnnotationTree(ann)).isNotNull();
        }
      } else if (member instanceof MethodTree methodTree) {
        SymbolMetadata meta = methodTree.symbol().metadata();
        meta.annotations();
        SymbolMetadata.NullabilityData methodNullability = meta.nullabilityData();
        SymbolMetadata[] paramsMeta = meta.parametersMetadata();
        if ("inherited".equals(methodTree.simpleName().name())) {
          assertThat(methodNullability.level()).isEqualTo(NullabilityLevel.METHOD);
          assertThat(methodNullability.type()).isEqualTo(SymbolMetadata.NullabilityType.UNKNOWN);
        }
        if ("method".equals(methodTree.simpleName().name())) {
          assertThat(paramsMeta).hasSize(1);
          assertThat(paramsMeta[0].annotations()).isNotEmpty();
          assertThat(paramsMeta[0].isAnnotatedWith("p.meta.TypeUseOnly")).isTrue();
          assertThat(paramsMeta[0].isAnnotatedWith("p.meta.Missing")).isFalse();
          assertThat(paramsMeta[0].valuesForAnnotation("p.meta.TypeUseOnly")).isEmpty();
          assertThat(paramsMeta[0].valuesForAnnotation("p.meta.Missing")).isNull();
          assertThat(paramsMeta[0].nullabilityData()).isNotNull();
          assertThat(paramsMeta[0].nullabilityData(SymbolMetadata.NullabilityTarget.METHOD)).isNotNull();
          assertThat(paramsMeta[0].findAnnotationTree(paramsMeta[0].annotations().get(0))).isNotNull();
          assertThat(paramsMeta[0].parametersMetadata()).isEmpty();
          assertThat(methodTree.parameters().get(0).symbol().metadata().nullabilityData()).isNotNull();
          for (AnnotationInstance ann : meta.annotations()) {
            meta.findAnnotationTree(ann);
          }
        }
      }
    }

    unit.accept(new BaseTreeVisitor() {
      @Override
      public void visitVariable(VariableTree tree) {
        tree.symbol().metadata().nullabilityData();
        super.visitVariable(tree);
      }

      @Override
      public void visitLambdaExpression(LambdaExpressionTree lambdaExpressionTree) {
        lambdaExpressionTree.parameters().forEach(p -> assertThat(p.symbol().metadata().nullabilityData().level()).isEqualTo(NullabilityLevel.UNKNOWN));
        super.visitLambdaExpression(lambdaExpressionTree);
      }

      @Override
      public void visitClass(ClassTree tree) {
        if ("LocalClass".equals(tree.simpleName().name())) {
          assertThat(tree.symbol().metadata().nullabilityData(SymbolMetadata.NullabilityTarget.CLASS)).isNotNull();
        }
        super.visitClass(tree);
      }
    });

    Symbol pkg = sampleClass.symbol().owner();
    assertThat(pkg.metadata().nullabilityData(SymbolMetadata.NullabilityTarget.CLASS)).isNotNull();
  }

  @Test
  void handles_default_package_nullability() {
    JTypeFixtures.ServerDocument parsed = parse("RootClass.java", DEFAULT_PKG, 21);
    CompilationUnitTree unit = convert(parsed.document(), parsed.types(), 21);
    ClassTree rootClass = (ClassTree) unit.types().get(0);
    assertThat(rootClass.symbol().metadata().nullabilityData(SymbolMetadata.NullabilityTarget.CLASS).type())
      .isEqualTo(SymbolMetadata.NullabilityType.NO_ANNOTATION);
    VariableTree field = (VariableTree) rootClass.members().get(0);
    assertThat(field.symbol().metadata().nullabilityData().type())
      .isEqualTo(SymbolMetadata.NullabilityType.NO_ANNOTATION);
  }
}
