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
import com.google.gson.JsonParser;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.java.model.declaration.MethodTreeImpl;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.SymbolMetadata;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;

import static org.assertj.core.api.Assertions.assertThat;

class OverriddenMethodsTest {

  private static final String LIBRARY = """
    {
      "lib.Converter": {
        "origin": "classpath", "kind": "interface", "modifiers": ["public"], "interfaces": [],
        "typeParameters": 2, "typeVars": ["A", "B"],
        "members": [
          {"k": "m", "name": "convert", "desc": "(Ljava/lang/Object;)Ljava/lang/Object;", "vis": "public", "abstract": true, "static": false,
           "paramTypes": [{"id": "A", "kind": "typevar"}], "paramVars": ["a"], "retParam": 1, "retType": {"id": "B", "kind": "typevar"}, "throws": []},
          {"k": "m", "name": "reset", "desc": "()V", "vis": "public", "abstract": true, "static": false, "throws": []},
          {"k": "m", "name": "hashCode", "desc": "()I", "vis": "public", "abstract": true, "static": false, "throws": []}
        ]
      },
      "lib.Impl": {
        "origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "java.lang.Object",
        "interfaces": ["lib.Converter"],
        "interfaceTypes": [{"id": "lib.Converter", "args": [{"id": "java.lang.String", "args": []}, {"id": "java.lang.Boolean", "args": []}]}],
        "typeParameters": 0, "typeVars": [],
        "typeAnnotations": [
          {"on": "interface", "index": 0, "path": ["<0>"], "name": "lib.NonNull", "values": []},
          {"on": "interface", "index": 0, "path": ["<1>"], "name": "lib.Valid", "values": []},
          {"on": "interface", "index": 0, "path": ["<1>"], "name": "javax.annotation.Nullable", "values": []}
        ],
        "members": [
          {"k": "m", "name": "<init>", "desc": "()V", "vis": "public", "static": false, "throws": []},
          {"k": "m", "name": "<init>", "desc": "(I)V", "vis": "package", "static": false, "throws": []},
          {"k": "m", "name": "convert", "desc": "(Ljava/lang/String;)Ljava/lang/Boolean;", "vis": "public", "static": false, "throws": []},
          {"k": "m", "name": "reset", "desc": "()V", "vis": "public", "static": false, "throws": []},
          {"k": "m", "name": "helper", "desc": "()V", "vis": "private", "static": false, "throws": []},
          {"k": "m", "name": "create", "desc": "()Llib/Impl;", "vis": "public", "static": true, "throws": []}
        ]
      },
      "lib.Sub": {
        "origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "lib.Impl", "interfaces": [],
        "typeParameters": 0, "typeVars": [],
        "members": [
          {"k": "m", "name": "<init>", "desc": "()V", "vis": "public", "static": false, "throws": []},
          {"k": "m", "name": "convert", "desc": "(Ljava/lang/String;)Ljava/lang/Boolean;", "vis": "public", "static": false, "throws": []},
          {"k": "m", "name": "convert", "desc": "(Ljava/lang/Integer;)Ljava/lang/Boolean;", "vis": "public", "static": false, "throws": []},
          {"k": "m", "name": "helper", "desc": "()V", "vis": "private", "static": false, "throws": []},
          {"k": "m", "name": "create", "desc": "()Llib/Impl;", "vis": "public", "static": true, "throws": []}
        ]
      },
      "java.lang.Object": {
        "origin": "classpath", "kind": "class", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [],
        "members": [
          {"k": "m", "name": "hashCode", "desc": "()I", "vis": "public", "static": false, "throws": []}
        ]
      },
      "java.lang.String": {"origin": "classpath", "kind": "class", "modifiers": ["public", "final"], "super": "java.lang.Object", "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
      "java.lang.Boolean": {"origin": "classpath", "kind": "class", "modifiers": ["public", "final"], "super": "java.lang.Object", "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
      "java.lang.Integer": {"origin": "classpath", "kind": "class", "modifiers": ["public", "final"], "super": "java.lang.Object", "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
      "javax.annotation.Nullable": {"origin": "classpath", "kind": "annotation", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
      "lib.Narrow": {
        "origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "lib.Impl", "interfaces": [],
        "typeParameters": 0, "typeVars": [],
        "members": [
          {"k": "m", "name": "<init>", "desc": "()V", "vis": "protected", "static": false, "throws": []},
          {"k": "m", "name": "<init>", "desc": "(I)V", "vis": "package", "static": false, "throws": []}
        ]
      },
      "other.Far": {
        "origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "lib.Impl", "interfaces": [],
        "typeParameters": 0, "typeVars": [],
        "members": [
          {"k": "m", "name": "<init>", "desc": "(I)V", "vis": "package", "static": false, "throws": []}
        ]
      },
      "lib.Marker": {
        "origin": "classpath", "kind": "interface", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [],
        "members": [
          {"k": "m", "name": "hashCode", "desc": "()I", "vis": "public", "abstract": true, "static": false, "throws": []}
        ]
      }
    }
    """;

  private JSema sema;

  @BeforeEach
  void setUp() {
    sema = new JSema();
    sema.loadTypes(names -> new JsonObject());
    sema.ingestTypes(JsonParser.parseString(LIBRARY).getAsJsonObject());
  }

  @Test
  void a_method_overrides_the_method_of_its_parameterized_interface() {
    List<Symbol.MethodSymbol> overridden = method("lib.Impl", "convert").overriddenSymbols();

    assertThat(overridden).hasSize(1);
    assertThat(overridden.get(0).owner().name()).isEqualTo("Converter");
  }

  @Test
  void the_annotated_type_argument_of_the_supertype_is_the_result_annotation_of_the_overridden_method() {
    Symbol.MethodSymbol library = method("lib.Converter", "convert");
    Symbol.MethodSymbol overridden = method("lib.Impl", "convert").overriddenSymbols().get(0);

    SymbolMetadata metadata = overridden.metadata();
    assertThat(metadata.isAnnotatedWith("lib.Valid")).isTrue();
    assertThat(metadata.isAnnotatedWith("javax.annotation.Nullable")).isTrue();
    assertThat(metadata.isAnnotatedWith("lib.NonNull")).isFalse();
    assertThat(metadata.valuesForAnnotation("javax.annotation.Nullable")).isEmpty();
    assertThat(metadata.valuesForAnnotation("lib.NonNull")).isNull();
    assertThat(metadata.symbolAnnotations()).hasSize(2);
    assertThat(metadata.findAnnotationTree(metadata.annotations().get(0))).isNull();
    assertThat(metadata.parametersMetadata()).isEmpty();
    assertThat(metadata.nullabilityData().type()).isEqualTo(SymbolMetadata.NullabilityType.WEAK_NULLABLE);
    assertThat(metadata.nullabilityData().level()).isEqualTo(SymbolMetadata.NullabilityLevel.METHOD);
    assertThat(metadata.nullabilityData(SymbolMetadata.NullabilityTarget.METHOD).type()).isEqualTo(SymbolMetadata.NullabilityType.WEAK_NULLABLE);
    assertThat(overridden.name()).isEqualTo("convert");
    assertThat(overridden).isEqualTo(library).isEqualTo(overridden);
  }

  @Test
  void the_overriding_method_inherits_the_nullability_of_the_written_type_argument() {
    SymbolMetadata.NullabilityData nullability = method("lib.Impl", "convert").metadata().nullabilityData();

    assertThat(nullability.type()).isEqualTo(SymbolMetadata.NullabilityType.WEAK_NULLABLE);
    assertThat(nullability.level()).isEqualTo(SymbolMetadata.NullabilityLevel.METHOD);
  }

  @Test
  void a_type_argument_annotation_is_found_through_a_supertype() {
    List<Symbol.MethodSymbol> overridden = method("lib.Sub", "convert", "java.lang.String").overriddenSymbols();

    assertThat(overridden).extracting(method -> method.owner().name()).containsExactly("Impl", "Converter");
    assertThat(overridden.get(0).metadata().annotations()).isEmpty();
    assertThat(overridden.get(1).metadata().isAnnotatedWith("lib.Valid")).isTrue();
    assertThat(overridden.get(1).metadata().isAnnotatedWith("javax.annotation.Nullable")).isTrue();
    Symbol.MethodSymbol declared = method("lib.Converter", "convert");
    Symbol.MethodSymbol implOverridden = method("lib.Impl", "convert", "java.lang.String").overriddenSymbols().get(0);
    assertThat(overridden.get(1)).isEqualTo(declared);
    assertThat(declared).isEqualTo(overridden.get(1));
    assertThat(overridden.get(1)).isEqualTo(implOverridden);
  }

  @Test
  void a_method_without_a_type_variable_result_keeps_its_own_metadata() {
    List<Symbol.MethodSymbol> overridden = method("lib.Impl", "reset").overriddenSymbols();

    assertThat(overridden).containsExactly(method("lib.Converter", "reset"));
  }

  @Test
  void an_overload_with_other_parameters_overrides_nothing() {
    assertThat(method("lib.Sub", "convert", "java.lang.Integer").overriddenSymbols()).isEmpty();
  }

  @Test
  void private_and_static_methods_override_nothing() {
    assertThat(method("lib.Sub", "helper").overriddenSymbols()).isEmpty();
    assertThat(method("lib.Sub", "create").overriddenSymbols()).isEmpty();
  }

  @Test
  void a_constructor_overrides_a_superclass_constructor_it_could_override_as_a_method() {
    // ECJ's override test does not set constructors apart, so the checks see Sub() override Impl().
    assertThat(constructor("lib.Sub").overriddenSymbols()).extracting(method -> method.owner().name()).containsExactly("Impl");
    // A same-package constructor overrides a package-private one.
    assertThat(constructor("lib.Narrow", "int").overriddenSymbols()).extracting(method -> method.owner().name()).containsExactly("Impl");
    // A protected constructor overrides no public one.
    assertThat(constructor("lib.Narrow").overriddenSymbols()).isEmpty();
    // A package-private constructor of another package is not overridden.
    assertThat(constructor("other.Far", "int").overriddenSymbols()).isEmpty();
  }

  private Symbol.MethodSymbol constructor(String type, String... parameters) {
    return sema.getClassType(type).symbol().lookupSymbols("<init>").stream()
      .filter(Symbol.MethodSymbol.class::isInstance)
      .map(Symbol.MethodSymbol.class::cast)
      .filter(method -> method.parameterTypes().stream().map(Type::fullyQualifiedName).toList().equals(List.of(parameters)))
      .findFirst()
      .orElseThrow();
  }

  @Test
  void an_interface_method_overrides_the_public_methods_of_object() {
    List<Symbol.MethodSymbol> overridden = method("lib.Marker", "hashCode").overriddenSymbols();

    assertThat(overridden).extracting(method -> method.owner().type().fullyQualifiedName()).containsExactly("java.lang.Object");
  }

  @Test
  void an_unknown_method_overrides_nothing() {
    JMethodSymbol unknown = new JMethodSymbol(sema, null, "convert");
    unknown.unknown(true);

    assertThat(unknown.overriddenSymbols()).isEmpty();
  }

  @Test
  void a_substituted_view_keeps_its_declared_overridden_methods() {
    JMethodSymbol declared = (JMethodSymbol) method("lib.Sub", "convert", "java.lang.String");
    JMethodSymbol view = declared.withSignature(List.of(sema.getClassType("java.lang.Integer")), sema.getClassType("java.lang.Boolean"));

    assertThat(view.overriddenSymbols()).containsExactlyElementsOf(declared.overriddenSymbols());
  }

  @Test
  void a_method_type_parameter_shadowing_a_class_type_parameter_does_not_take_its_annotation(@TempDir Path baseDir) throws Exception {
    CompilationUnitTree unit = (CompilationUnitTree) JTypeFixtures.parseWithEcj(baseDir, "Shadow", """
      @java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE_USE)
      @interface Nullable {}
      interface Base<T> {
        <T> T shadowed();
        T inherited();
      }
      class Sub implements Base<@Nullable String> {
        public <T> T shadowed() { return null; }
        public String inherited() { return null; }
      }
      """).get();
    JSema local = new JSema();
    JsonObject types = JsonParser.parseString("""
      {
        "Base": {"origin": "project", "kind": "interface", "modifiers": ["public"], "typeParameters": 1, "typeVars": ["T"], "interfaces": [], "members": []},
        "Sub": {"origin": "project", "kind": "class", "modifiers": ["public"], "super": "java.lang.Object", "interfaces": ["Base"], "typeParameters": 0, "typeVars": [], "members": []},
        "java.lang.Object": {"origin": "classpath", "kind": "class", "modifiers": ["public"], "interfaces": [], "members": []},
        "java.lang.String": {"origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "java.lang.Object", "interfaces": [], "members": []}
      }
      """).getAsJsonObject();
    local.loadTypes(names -> types);
    ClassTree baseTree = (ClassTree) unit.types().get(1);
    ClassTree subTree = (ClassTree) unit.types().get(2);
    MethodTreeImpl baseShadowedTree = (MethodTreeImpl) baseTree.members().get(0);
    MethodTreeImpl baseInheritedTree = (MethodTreeImpl) baseTree.members().get(1);
    JTypeSymbol base = local.typeSymbol("Base");
    local.declare("Base", baseTree);
    JMethodSymbol baseShadowed = new JMethodSymbol(local, "Base#shadowed()", "shadowed");
    baseShadowed.owner(base);
    local.declare("Base#shadowed()", baseShadowedTree);
    baseShadowedTree.setSymbol(baseShadowed);
    JMethodSymbol baseInherited = new JMethodSymbol(local, "Base#inherited()", "inherited");
    baseInherited.owner(base);
    local.declare("Base#inherited()", baseInheritedTree);
    baseInheritedTree.setSymbol(baseInherited);
    JTypeSymbol sub = local.typeSymbol("Sub");
    local.declare("Sub", subTree);
    JMethodSymbol subShadowed = new JMethodSymbol(local, "Sub#shadowed()", "shadowed");
    subShadowed.owner(sub);
    JMethodSymbol subInherited = new JMethodSymbol(local, "Sub#inherited()", "inherited");
    subInherited.owner(sub);

    assertThat(subShadowed.overriddenSymbols()).singleElement()
      .satisfies(method -> assertThat(method.metadata().annotations()).isEmpty());
    assertThat(subInherited.overriddenSymbols()).singleElement()
      .satisfies(method -> assertThat(method.metadata().isAnnotatedWith("Nullable")).isTrue());
  }

  @Test
  void an_annotated_type_argument_preserves_the_overridden_methods_own_annotations_and_nullability() {
    JSema local = new JSema();
    JsonObject types = JsonParser.parseString("""
      {
        "lib.Producer": {
          "origin": "classpath", "kind": "interface", "modifiers": ["public"], "interfaces": [],
          "typeParameters": 1, "typeVars": ["T"],
          "annotations": [{"name": "org.jspecify.annotations.NullMarked", "values": []}],
          "members": [
            {"k": "m", "name": "produce", "desc": "()Ljava/lang/Object;", "vis": "public", "abstract": true, "static": false,
             "retParam": 0, "retType": {"id": "T", "kind": "typevar"}, "throws": [],
             "annotations": [{"name": "java.lang.Deprecated", "values": []}]},
            {"k": "m", "name": "nullable", "desc": "()Ljava/lang/Object;", "vis": "public", "abstract": true, "static": false,
             "retParam": 0, "retType": {"id": "T", "kind": "typevar"}, "throws": [],
             "annotations": [{"name": "javax.annotation.CheckForNull", "values": []}]}
          ]
        },
        "lib.StringProducer": {
          "origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "java.lang.Object",
          "interfaces": ["lib.Producer"],
          "interfaceTypes": [{"id": "lib.Producer", "args": [{"id": "java.lang.String", "args": []}]}],
          "typeParameters": 0, "typeVars": [],
          "typeAnnotations": [{"on": "interface", "index": 0, "path": ["<0>"], "name": "lib.Valid", "values": []}],
          "members": [
            {"k": "m", "name": "produce", "desc": "()Ljava/lang/String;", "vis": "public", "static": false, "throws": []}
          ]
        },
        "lib.NonNullProducer": {
          "origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "java.lang.Object",
          "interfaces": ["lib.Producer"],
          "interfaceTypes": [{"id": "lib.Producer", "args": [{"id": "java.lang.String", "args": []}]}],
          "typeParameters": 0, "typeVars": [],
          "typeAnnotations": [{"on": "interface", "index": 0, "path": ["<0>"], "name": "javax.annotation.Nonnull", "values": []}],
          "members": [
            {"k": "m", "name": "nullable", "desc": "()Ljava/lang/String;", "vis": "public", "static": false, "throws": []}
          ]
        },
        "java.lang.Object": {"origin": "classpath", "kind": "class", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
        "java.lang.String": {"origin": "classpath", "kind": "class", "modifiers": ["public", "final"], "super": "java.lang.Object", "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
        "java.lang.Deprecated": {"origin": "classpath", "kind": "annotation", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
        "javax.annotation.CheckForNull": {"origin": "classpath", "kind": "annotation", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
        "javax.annotation.Nonnull": {"origin": "classpath", "kind": "annotation", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
        "lib.Valid": {"origin": "classpath", "kind": "annotation", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []},
        "org.jspecify.annotations.NullMarked": {"origin": "classpath", "kind": "annotation", "modifiers": ["public"], "interfaces": [], "typeParameters": 0, "typeVars": [], "members": []}
      }
      """).getAsJsonObject();
    local.loadTypes(names -> new JsonObject());
    local.ingestTypes(types);

    Symbol.MethodSymbol produce = local.getClassType("lib.StringProducer").symbol().lookupSymbols("produce").stream()
      .map(Symbol.MethodSymbol.class::cast)
      .findFirst()
      .orElseThrow();
    SymbolMetadata overridden = produce.overriddenSymbols().get(0).metadata();

    assertThat(overridden.isAnnotatedWith("java.lang.Deprecated")).isTrue();
    assertThat(overridden.isAnnotatedWith("lib.Valid")).isTrue();
    assertThat(overridden.nullabilityData().type()).isEqualTo(SymbolMetadata.NullabilityType.NON_NULL);
    assertThat(overridden.nullabilityData().level()).isEqualTo(SymbolMetadata.NullabilityLevel.CLASS);

    Symbol.MethodSymbol nullable = local.getClassType("lib.NonNullProducer").symbol().lookupSymbols("nullable").stream()
      .map(Symbol.MethodSymbol.class::cast)
      .findFirst()
      .orElseThrow();
    SymbolMetadata nullableOverridden = nullable.overriddenSymbols().get(0).metadata();

    assertThat(nullableOverridden.nullabilityData().type()).isEqualTo(SymbolMetadata.NullabilityType.STRONG_NULLABLE);
    assertThat(nullableOverridden.nullabilityData().level()).isEqualTo(SymbolMetadata.NullabilityLevel.METHOD);
    assertThat(nullable.metadata().nullabilityData().type()).isEqualTo(SymbolMetadata.NullabilityType.STRONG_NULLABLE);
  }

  private Symbol.MethodSymbol method(String type, String name, String... parameters) {
    return sema.getClassType(type).symbol().lookupSymbols(name).stream()
      .filter(Symbol.MethodSymbol.class::isInstance)
      .map(Symbol.MethodSymbol.class::cast)
      .filter(method -> parameters.length == 0 || method.parameterTypes().get(0).is(parameters[0]))
      .findFirst()
      .orElseThrow();
  }
}
