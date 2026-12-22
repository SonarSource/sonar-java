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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.sonar.java.model.InternalSyntaxToken;
import org.sonar.java.model.expression.IdentifierTreeImpl;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonarsource.semsitter.wire.Document;
import org.sonarsource.semsitter.wire.Fact;
import org.sonarsource.semsitter.wire.FactEntry;
import org.sonarsource.semsitter.wire.FactValue;
import org.sonarsource.semsitter.wire.Prop;
import org.sonarsource.semsitter.wire.TypeRef;

import static org.assertj.core.api.Assertions.assertThat;

class JSemaTest {

  @Test
  void graph_facts_give_kind_supertypes_modifiers_and_annotations() {
    JSema sema = sema(Document.newBuilder()
      .addFacts(fact("p.A", Fact.newBuilder().setKind("class").setParent("p::<module>")
        .addProps(Prop.newBuilder().setName("modifiers").addValues("public,final"))
        .addProps(Prop.newBuilder().setName("modifiers").addValues("abstract"))
        .addAnnotations("java.lang.Deprecated").addExtends("java.lang.Object").addImplements("java.io.Serializable")))
      .addSymbols(symbol("p.A", "type", "A", ""))
      .build());

    Symbol.TypeSymbol type = (Symbol.TypeSymbol) sema.resolve("p.A");
    assertThat(type.isAbstract()).isTrue();
    assertThat(type.isFinal()).isFalse();
    assertThat(type.isDeprecated()).isTrue();
    assertThat(type.superClass().fullyQualifiedName()).isEqualTo("java.lang.Object");
    assertThat(type.interfaces()).extracting(Type::fullyQualifiedName).containsExactly("java.io.Serializable");
  }

  @Test
  void declared_types_of_symbols_are_read_from_type_refs() {
    Document document = Document.newBuilder()
      .addSymbols(symbol("p.A", "type", "A", ""))
      .addSymbols(symbol("p.A<T>", "type", "T", "p.A"))
      .addSymbols(field("p.A#list", TypeRef.newBuilder().setKind("class").setId("java.util.List").addArguments(TypeRef.newBuilder().setKind("wildcard"))))
      .addSymbols(field("p.A#array", TypeRef.newBuilder().setKind("array").setElement(TypeRef.newBuilder().setKind("primitive").setId("int"))))
      .addSymbols(field("p.A#variable", TypeRef.newBuilder().setKind("typevar").setId("p.A<T>")))
      .addSymbols(field("p.A#unknown", TypeRef.newBuilder().setKind("unknown")))
      .build();
    Set<String> requested = new HashSet<>();
    JSema sema = JSema.of(document, names -> {
      requested.addAll(names);
      return new JsonObject();
    });

    assertThat(requested).contains("java.util.List", "p.A");
    assertThat(sema.resolve("p.A#list").type().fullyQualifiedName()).isEqualTo("java.util.List");
    assertThat(sema.resolve("p.A#array").type().fullyQualifiedName()).isEqualTo("int[]");
    assertThat(sema.resolve("p.A#variable").type().name()).isEqualTo("T");
    assertThat(sema.resolve("p.A#unknown").type().isUnknown()).isTrue();
  }

  @Test
  void local_type_inside_constructor_resolves_as_type_not_member() {
    JSema sema = new JSema();
    JSymbol local = sema.resolve("p.C#<init>()$Local");
    assertThat(local).isInstanceOf(JTypeSymbol.class);
    assertThat(local.name()).isEqualTo("Local");
  }

  @Test
  void only_an_implicit_enum_method_gets_its_return_type_from_the_owner() {
    JSema sema = sema(Document.newBuilder()
      .addSymbols(symbol("p.E", "type", "E", ""))
      .addSymbols(symbol("p.E#values()", "method", "values", "p.E").putFacts("implicit", FactValue.newBuilder().setFlag(true).build()))
      .addSymbols(symbol("p.E#valueOf(java.lang.String)", "method", "valueOf", "p.E").putFacts("implicit", FactValue.getDefaultInstance()))
      .build());

    Symbol.MethodSymbol values = (Symbol.MethodSymbol) sema.resolve("p.E#values()");
    assertThat(values.returnType().type().fullyQualifiedName()).isEqualTo("p.E[]");
    assertThat(values.isStatic()).isTrue();
    assertThat(((Symbol.MethodSymbol) sema.resolve("p.E#valueOf(java.lang.String)")).returnType().type().isUnknown()).isTrue();
  }

  @Test
  void a_member_type_of_another_file_belongs_to_its_enclosing_type() {
    JSema sema = sema(Document.getDefaultInstance());
    JsonObject answer = JsonParser.parseString("""
      {"q.Outer": {"origin":"project","kind":"class","modifiers":["public"],"members":[]},
       "q.Outer$Inner": {"origin":"project","kind":"class","modifiers":["protected","abstract"],"members":[]},
       "q.Outer$1": {"origin":"project","kind":"class","modifiers":[],"members":[]}}
      """).getAsJsonObject();
    sema.loadTypes(names -> answer);

    // An inner class is owned by its enclosing class, so a check sees it is neither top-level nor static.
    Symbol inner = sema.typeSymbol("q.Outer$Inner");
    assertThat(inner.owner().isTypeSymbol()).isTrue();
    assertThat(inner.owner().name()).isEqualTo("Outer");
    assertThat(inner.isStatic()).isFalse();
    // A top-level type and an anonymous class stay owned by the package.
    assertThat(sema.typeSymbol("q.Outer").owner().isPackageSymbol()).isTrue();
    assertThat(sema.typeSymbol("q.Outer$1").owner().isPackageSymbol()).isTrue();
  }

  @Test
  void member_facts_of_a_types_answer_read_like_document_facts() {
    JSema sema = sema(Document.getDefaultInstance());
    JsonObject answer = JsonParser.parseString("""
      {"q.B": {"origin":"project","kind":"class","members":[
        {"id":"q.B#k(int)","facts":{"kind":"method","returns":"int","params":["int"],"props":{"modifiers":"static","param_types":["int..."]}}},
        {"id":"q.B#c","facts":{"kind":"field","type":["long"],"props":{"modifiers":["private,final"]}}},
        {"id":"q.B#d","facts":{"kind":"field","type":"java.lang.String","annotations":["java.lang.Deprecated"]}}
      ]}}
      """).getAsJsonObject();
    sema.loadTypes(names -> answer);

    Symbol.MethodSymbol method = (Symbol.MethodSymbol) sema.resolve("q.B#k(int)");
    assertThat(method.isStatic()).isTrue();
    assertThat(method.isVarArgsMethod()).isTrue();
    assertThat(method.returnType().type().fullyQualifiedName()).isEqualTo("int");
    Symbol constant = sema.resolve("q.B#c");
    assertThat(constant.isPrivate()).isTrue();
    assertThat(constant.isFinal()).isTrue();
    assertThat(constant.type().fullyQualifiedName()).isEqualTo("long");
    Symbol deprecated = sema.resolve("q.B#d");
    assertThat(deprecated.isDeprecated()).isTrue();
    assertThat(deprecated.type().fullyQualifiedName()).isEqualTo("java.lang.String");
  }

  @Test
  void generic_project_methods_are_indexed_by_simple_name_and_handle_reentrant_member_resolution() {
    JSema sema = sema(Document.getDefaultInstance());
    JsonObject answer = JsonParser.parseString("""
      {"q.G": {"origin":"project","kind":"class","members":[
        {"id":"q.G`1#max<``0:java.lang.Comparable<``0>>(``0,``0)","name":"max","desc":"(Ljava/lang/Comparable;Ljava/lang/Comparable;)Ljava/lang/Comparable;",
         "paramVars":["m0","m0"],"facts":{"kind":"method","returns":["java.lang.Comparable"],"params":["java.lang.Comparable","java.lang.Comparable"],
         "props":{"member_name":["max"],"simple_name":["max"],"modifiers":["static"]}}},
        {"id":"q.G`1#other(q.G)","name":"other","facts":{"kind":"method","returns":["void"],"params":["q.G"],"props":{"member_name":["other"],"simple_name":["other"]}}}
      ]},
      "q.H": {"origin":"project","kind":"class","super":"q.G","members":[]}}
      """).getAsJsonObject();
    sema.loadTypes(names -> answer);

    assertThat(sema.lookup().membersNamed("q.G", "max")).hasSize(1);
    assertThat(sema.resolve("q.H#max<``0:java.lang.Comparable<``0>>(``0,``0)").owner().type().fullyQualifiedName()).isEqualTo("q.G");
    assertThat(sema.resolve("q.H#max(``0,``0)").owner().type().fullyQualifiedName()).isEqualTo("q.G");
    JTypeSymbol type = sema.typeSymbol("q.G");
    assertThat(type.membersNamed("other")).extracting(Symbol::name).containsExactly("other");
    assertThat(type.membersNamed("other")).extracting(Symbol::name).containsExactly("other");
  }

  @Test
  void updating_type_parameter_bounds_invalidates_nested_subtype_cache() {
    JSema sema = sema(Document.getDefaultInstance());
    JType typeVar = JType.typeVar(sema, "T", "p.Box::T");
    JType arrayOfT = JType.array(sema, typeVar);
    JType number = sema.rawNamed("java.lang.Number");
    JType arrayOfNumber = JType.array(sema, number);
    assertThat(arrayOfT.isSubtypeOf(arrayOfNumber)).isFalse();

    JTypeSymbol param = (JTypeSymbol) sema.memberFactory().typeParameter("p.Box::T");
    IdentifierTreeImpl boundTree = new IdentifierTreeImpl(new InternalSyntaxToken(1, 0, "Number", List.of(), false));
    boundTree.setSymbolType(number);
    param.boundTrees(List.of(boundTree));

    assertThat(arrayOfT.isSubtypeOf(arrayOfNumber)).isTrue();
  }

  @Test
  void types_of_the_built_in_tables_are_left_out_unless_the_jdk_comes_from_them() {
    String newer = "{\"origin\": \"jdk\", \"kind\": \"interface\", \"interfaces\": []}";
    String library = "{\"origin\": \"framework-db\", \"kind\": \"class\", \"super\": \"java.lang.Object\", \"interfaces\": []}";
    String object = "{\"java.lang.Object\": {\"origin\": \"%s\", \"kind\": \"class\", \"interfaces\": []}}";
    JSema fromImage = withTypes(String.format(object, "classpath"));
    JSema fromTable = withTypes(String.format(object, "jdk"));
    JSema unloaded = new JSema();

    for (JSema sema : List.of(fromImage, fromTable, unloaded)) {
      sema.ingestTypes(JsonParser.parseString("{\"java.util.stream.Gatherer\": " + newer + ", \"lib.Table\": " + library + "}").getAsJsonObject());
    }

    // A JDK type the runtime image lacks is missing, as it is for ECJ; without the image the JDK table stands for it.
    assertThat(fromImage.declaresType("java.util.stream.Gatherer")).isFalse();
    assertThat(fromTable.declaresType("java.util.stream.Gatherer")).isTrue();
    assertThat(unloaded.declaresType("java.util.stream.Gatherer")).isTrue();
    assertThat(List.of(fromImage, fromTable, unloaded)).noneMatch(sema -> sema.declaresType("lib.Table"));
  }

  private static JSema withTypes(String answer) {
    JSema sema = new JSema();
    sema.loadTypes(names -> JsonParser.parseString(answer).getAsJsonObject());
    return sema;
  }

  private static JSema sema(Document document) {
    JSema sema = new JSema();
    sema.ingestDocument(document);
    return sema;
  }

  private static FactEntry fact(String key, Fact.Builder fact) {
    return FactEntry.newBuilder().setKey(key).setValue(fact).build();
  }

  private static org.sonarsource.semsitter.wire.Symbol.Builder symbol(String id, String kind, String name, String owner) {
    return org.sonarsource.semsitter.wire.Symbol.newBuilder().setId(id).setKind(kind).setName(name).setOwner(owner);
  }

  private static org.sonarsource.semsitter.wire.Symbol.Builder field(String id, TypeRef.Builder type) {
    return symbol(id, "field", id.substring(id.indexOf('#') + 1), "p.A").putFacts("type", FactValue.newBuilder().setType(type).build());
  }
}
