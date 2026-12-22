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

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonarsource.semsitter.wire.Fact;
import org.sonarsource.semsitter.wire.FactValue;
import org.sonarsource.semsitter.wire.TypeRef;

import static org.sonar.java.semsitter.SemaFacts.applyMemberFlags;
import static org.sonar.java.semsitter.SemaFacts.constantOf;
import static org.sonar.java.semsitter.SemaFacts.erase;
import static org.sonar.java.semsitter.SemaFacts.fact;
import static org.sonar.java.semsitter.SemaFacts.packageName;
import static org.sonar.java.semsitter.SemaFacts.simpleName;
import static org.sonar.java.semsitter.SemaFacts.strings;
import static org.sonar.java.semsitter.SemaFacts.text;
import static org.sonar.java.semsitter.SemaFacts.truth;
import static org.sonar.java.semsitter.SemaFacts.typeFact;

/** Members of library and project types, created from type information and symbol dumps. */
final class LibraryMembers {

  private static final String THROWS = "throws";
  private static final String VARARGS = "varargs";
  private static final String CONSTANT = "constant";
  private static final String RET_PARAM = "retParam";
  private final JSema sema;

  LibraryMembers(JSema sema) {
    this.sema = sema;
  }

  /** Thrown types a {@code types} answer gives a project method, or null when it was not answered. */
  @Nullable
  List<Type> projectThrown(@Nullable String id) {
    List<String> names = id == null ? null : sema.declaredMembers.projectThrows.get(id);
    return names == null ? null : names.stream().map(sema.factTypes()::typeFromName).toList();
  }

  /** The typed annotations and thrown types of the project members of a {@code types} answer. */
  void registerProjectMembers(JsonObject info) {
    JsonElement membersElement = info.get(JSema.MEMBERS);
    if (!"project".equals(text(info, "origin")) || !(membersElement instanceof JsonArray members)) {
      return;
    }
    for (JsonElement element : members) {
      if (element instanceof JsonObject member && member.get("id") instanceof JsonPrimitive memberId) {
        registerProjectMember(member, memberId);
      }
    }
  }

  /**
   * Gives the deprecation a {@code types} answer states to symbols created earlier: an annotation argument that names an
   * enum constant creates it before the answer for its own type arrives.
   */
  void markDeprecatedMembers(String typeName, JsonObject info) {
    if (!(info.get(JSema.MEMBERS) instanceof JsonArray members)) {
      return;
    }
    for (JsonElement element : members) {
      if (element instanceof JsonObject member && sema.symbols.get(memberId(typeName, member)) instanceof JSymbol known) {
        applyDeprecation(known, typeName, member);
      }
    }
  }

  /** Gives {@code symbol}, the member {@code name} of the type {@code typeName}, the deprecation a {@code types} answer states. */
  void applyDeprecation(JSymbol symbol, String typeName, String name) {
    if (sema.typeInfos.get(typeName) instanceof JsonObject info && info.get(JSema.MEMBERS) instanceof JsonArray members) {
      for (JsonElement element : members) {
        if (element instanceof JsonObject member && memberId(typeName, member).equals(typeName + "#" + name)) {
          applyDeprecation(symbol, typeName, member);
          return;
        }
      }
    }
  }

  private void applyDeprecation(JSymbol symbol, String typeName, JsonObject member) {
    if (!symbol.isDeprecated() && isDeprecated(member)) {
      sema.annotationFacts().libraryAnnotations(symbol, memberId(typeName, member), member);
    }
  }

  private boolean isDeprecated(JsonObject member) {
    return sema.annotationFacts().readAnnotations(member).stream().anyMatch(annotation -> SemaFacts.DEPRECATED_ANNOTATION.equals(annotation.name()));
  }

  private static String memberId(String typeName, JsonObject member) {
    String id = text(member, "id");
    return id != null ? id : (typeName + "#" + text(member, "name"));
  }

  JSymbol memberFromTypeInfo(JTypeSymbol owner, JsonObject member) {
    if (member.has("id") && !member.get("id").isJsonNull()) {
      return projectMember(owner, member);
    }
    String name = text(member, "name");
    String descriptor = text(member, "desc");
    String id = (owner.id == null ? owner.name() : owner.id) + "#" + name + (descriptor == null ? "" : descriptor);
    JSymbol existing = sema.symbols.get(id);
    if (existing != null) {
      return existing;
    }
    if ("f".equals(text(member, "k"))) {
      return newField(owner, id, name, descriptor, member);
    }
    return newMethod(owner, id, name, descriptor, member);
  }

  void createDumpSymbol(String id) {
    if (sema.symbols.containsKey(id)) {
      return;
    }
    org.sonarsource.semsitter.wire.Symbol dump = sema.dumpSymbols.get(id);
    String kind = dump.getKind();
    String name = dump.getName();
    if ("label".equals(kind)) {
      return;
    }
    JSymbol symbol;
    if (SemaFacts.isDeclaredTypeParameter(dump, sema.facts.get(id))) {
      symbol = new JTypeSymbol(sema, id, name, true);
    } else if ("type".equals(kind)) {
      symbol = new JTypeSymbol(sema, id, simpleName(erase(id)), false);
      sema.typesByName.putIfAbsent(erase(id), (JTypeSymbol) symbol);
    } else if ("method".equals(kind) || "constructor".equals(kind)) {
      symbol = new JMethodSymbol(sema, id, "constructor".equals(kind) ? SemaFacts.CONSTRUCTOR_NAME : name);
    } else {
      symbol = new JVariableSymbol(sema, id, name, kind);
    }
    sema.symbols.put(id, symbol);
  }

  void linkDumpSymbol(String id) {
    JSymbol symbol = sema.symbols.get(id);
    org.sonarsource.semsitter.wire.Symbol dump = sema.dumpSymbols.get(id);
    if (symbol == null) {
      return;
    }
    Fact fact = sema.facts.get(id);
    String ownerId = linkedOwnerId(symbol, dump, fact);
    linkOwner(symbol, id, ownerId);
    if (fact != null) {
      sema.memberFactory().applyFact(symbol, fact);
    }
    if ((symbol.isMethodSymbol() || symbol.isVariableSymbol()) && (fact == null || !"IN_PROJECT".equals(fact.getTier()))) {
      applyLibraryMember(symbol, id);
    }
    applyDeclaredType(symbol, dump, fact);
    if (symbol instanceof JMethodSymbol method) {
      sema.memberFactory().fillMethod(method, fact, id);
      implicitEnumMethod(method, id, ownerId, dump);
    } else if (symbol instanceof JTypeSymbol typeSymbol && typeSymbol.isTypeParameter()) {
      symbol.type(JType.typeVar(sema, symbol.name(), id));
    } else if (symbol.isTypeSymbol()) {
      symbol.type(sema.rawNamed(erase(id)));
    }
  }

  /** The constant the served type information gives a field of another source file, if any. */
  @Nullable
  Object servedConstant(JVariableSymbol field) {
    String id = field.id;
    int hash = id == null ? -1 : id.lastIndexOf('#');
    if (hash < 0 || !sema.declaresType(erase(id.substring(0, hash)))) {
      return null;
    }
    String constant = sema.declaredMembers.projectConstants.get(id);
    return constant == null ? null : constantOf(field.type(), constant);
  }

  private void registerProjectMember(JsonObject member, JsonPrimitive memberId) {
    List<String> spellings = new ArrayList<>(strings(member, "useIds"));
    spellings.add(memberId.getAsString());
    List<DeclaredAnnotation> annotations = sema.annotationFacts().readAnnotations(member);
    for (String id : spellings) {
      registerProjectSpelling(id, member, annotations);
    }
  }

  private void registerProjectSpelling(String id, JsonObject member, List<DeclaredAnnotation> annotations) {
    if (!annotations.isEmpty()) {
      sema.declaredMembers.libraryAnnotations.put(id, annotations);
    }
    sema.annotationFacts().registerParameterAnnotations(id, member);
    if (member.get(THROWS) instanceof JsonArray) {
      sema.declaredMembers.projectThrows.put(id, strings(member, THROWS));
    }
    if (member.get(VARARGS) instanceof JsonPrimitive varArgs && varArgs.isBoolean()) {
      sema.declaredMembers.projectVarArgs.put(id, varArgs.getAsBoolean());
    }
    if (member.get("facts") instanceof JsonObject memberFact) {
      sema.declaredMembers.projectMemberFacts.computeIfAbsent(id, key -> fact(memberFact));
    }
    if (member.get("declaredType") instanceof JsonObject declared
      && (declared.get("args") instanceof JsonArray || "typevar".equals(text(declared, "kind")))) {
      sema.declaredMembers.projectFieldTypes.putIfAbsent(id, declared);
    }
    String constant = text(member, CONSTANT);
    if (constant != null) {
      sema.declaredMembers.projectConstants.put(id, constant);
    }
  }

  private JSymbol projectMember(JTypeSymbol owner, JsonObject member) {
    JSymbol project = sema.resolve(member.get("id").getAsString());
    if (sema.annotationFacts().declaredAnnotations(project.id).stream().anyMatch(annotation -> SemaFacts.DEPRECATED_ANNOTATION.equals(annotation.name()))) {
      project.deprecated(true);
    }
    String constant = text(member, CONSTANT);
    if (constant != null && project instanceof JVariableSymbol field && field.declaration() == null) {
      field.constantValue(constantOf(field.type(), constant));
    }
    if (project instanceof JVariableSymbol field && field.declaration() == null && impliesStatic(owner, member)) {
      field.addModifiers(List.of("public", "static", "final"));
    }
    return project;
  }

  /**
   * Whether a served project field is implicitly {@code public static final}: a field of an interface, or a constant of an
   * enum. The served facts list no modifier for them; an enum constant is the field of the enum's own type that has none.
   */
  private boolean impliesStatic(JTypeSymbol owner, JsonObject member) {
    if (!(member.get("facts") instanceof JsonObject facts) || !"field".equals(text(facts, "kind"))) {
      return false;
    }
    String ownerName = owner.id == null ? owner.name() : owner.id;
    if (!(sema.typeInfos.get(sema.sourceName(ownerName)) instanceof JsonObject info)) {
      return false;
    }
    String kind = text(info, "kind");
    if ("interface".equals(kind) || "annotation".equals(kind)) {
      return true;
    }
    boolean written = facts.get("props") instanceof JsonObject props && props.get("modifiers") instanceof JsonArray modifiers && !modifiers.isEmpty();
    return "enum".equals(kind) && !written && strings(facts, "type").contains(erase(ownerName));
  }

  private JSymbol newField(JTypeSymbol owner, String id, @Nullable String name, @Nullable String descriptor, JsonObject member) {
    JVariableSymbol field = new JVariableSymbol(sema, id, name == null ? "" : name, "field");
    field.owner(owner);
    if (descriptor != null) {
      field.type(sema.factTypes().readDescriptor(descriptor, new int[] {0}));
    }
    applyMemberFlags(field, member);
    sema.annotationFacts().libraryAnnotations(field, id, member);
    if (truth(member, "enum")) {
      field.enumSymbol(true);
    }
    String constant = text(member, CONSTANT);
    if (constant != null) {
      field.constantValue(constantOf(field.type(), constant));
    }
    sema.symbols.put(id, field);
    return field;
  }

  private JSymbol newMethod(JTypeSymbol owner, String id, @Nullable String name, @Nullable String descriptor, JsonObject member) {
    JMethodSymbol method = new JMethodSymbol(sema, id, name == null ? "" : name);
    method.owner(owner);
    if (descriptor != null && descriptor.startsWith("(")) {
      method.parameterTypes(sema.factTypes().parameterTypesOf(descriptor));
      method.returnTypeSymbol(sema.factTypes().readDescriptor(descriptor, new int[] {descriptor.indexOf(')') + 1}).symbol());
    }
    applyMemberFlags(method, member);
    if (!strings(member, "typeVars").isEmpty()) {
      method.parametrized(true);
    }
    if (owner.isInterface() && !truth(member, JSema.ABSTRACT) && !truth(member, JSema.STATIC) && !"private".equals(text(member, "vis"))) {
      method.addModifiers(List.of("default"));
    }
    sema.annotationFacts().libraryAnnotations(method, id, member);
    List<String> thrown = strings(member, THROWS);
    if (!thrown.isEmpty()) {
      method.thrownTypes(thrown.stream().map(sema.factTypes()::typeFromName).toList());
    }
    if (member.has(VARARGS) && member.get(VARARGS).isJsonPrimitive()) {
      method.varArgs(member.get(VARARGS).getAsBoolean());
      method.varArgsKnown(true);
    }
    if (member.has(RET_PARAM) && !member.get(RET_PARAM).isJsonNull()) {
      method.returnTypeParameter(member.get(RET_PARAM).getAsInt());
    }
    if (member.get("retType") instanceof JsonObject retType) {
      applyDeclaredReturn(method, retType);
    }
    method.returnsSelf(member.has("retSelf") && member.get("retSelf").getAsBoolean());
    registerAnnotationDefault(id, member);
    sema.symbols.put(id, method);
    return method;
  }

  private void applyDeclaredReturn(JMethodSymbol method, JsonObject retType) {
    method.declaredReturn(retType);
    if (!method.isStatic() && retType.has("args")) {
      JType plain = sema.factTypes().typeFromFact(retType, Map.of(), true);
      boolean open = plain.args.stream().anyMatch(argument -> argument.isCapture() || argument.isWildcard());
      JType declared = open ? sema.factTypes().typeFromFact(retType, Map.of(), false) : plain;
      if (!declared.isUnknown() && declared.isParameterized()) {
        method.returnTypeSymbol(declared.symbol());
      }
    }
  }

  private void registerAnnotationDefault(String id, JsonObject member) {
    if (member.get("default") instanceof JsonObject defaultValue) {
      Object value = sema.annotationFacts().readAnnotationElement(defaultValue);
      if (value != null) {
        sema.declaredMembers.annotationDefaults.put(id, value);
      }
    }
  }

  @Nullable
  private String linkedOwnerId(JSymbol symbol, org.sonarsource.semsitter.wire.Symbol dump, @Nullable Fact fact) {
    String ownerId = text(dump.getOwner());
    String parent = fact == null ? null : text(fact.getParent());
    boolean methodWithoutOwner = ownerId == null && symbol instanceof JMethodSymbol;
    boolean ownerOutsideDump = ownerId != null
      && parent != null
      && !parent.contains(SemaFacts.SCOPE_SEPARATOR)
      && !sema.facts.containsKey(ownerId)
      && !sema.dumpSymbols.containsKey(ownerId);
    return (methodWithoutOwner || ownerOutsideDump) ? parent : ownerId;
  }

  private void linkOwner(JSymbol symbol, String id, @Nullable String ownerId) {
    if (ownerId != null) {
      symbol.owner(sema.resolve(ownerId));
    } else if (symbol instanceof JTypeSymbol typeSymbol && !typeSymbol.isTypeParameter()) {
      symbol.owner(sema.packageSymbol(packageName(erase(id))));
    }
  }

  private void applyDeclaredType(JSymbol symbol, org.sonarsource.semsitter.wire.Symbol dump, @Nullable Fact fact) {
    TypeRef declaredType = typeFact(dump);
    if (symbol.isVariableSymbol() && declaredType != null) {
      symbol.type(sema.factTypes().typeFromRef(declaredType));
    } else if (symbol.isVariableSymbol() && fact != null && symbol.type().isUnknown()) {
      // A use before the declaration is translated still sees a primitive type.
      List<String> declared = fact.getTypeList();
      if (declared.size() == 1 && JSema.PRIMITIVES.contains(declared.get(0))) {
        symbol.type(sema.primitiveType(declared.get(0)));
      }
    }
  }

  /** The implicit valueOf and values of an enum come without a return type fact: derive it from the owner. */
  private void implicitEnumMethod(JMethodSymbol method, String id, @Nullable String ownerId, org.sonarsource.semsitter.wire.Symbol dump) {
    FactValue implicit = dump.getFactsMap().get("implicit");
    if (implicit == null || implicit.getValueCase() == FactValue.ValueCase.VALUE_NOT_SET || ownerId == null) {
      return;
    }
    MemberId parsed = sema.parseMember(id);
    boolean valueOf = "valueOf".equals(parsed.name()) && "java.lang.String".equals(parsed.params());
    boolean values = "values".equals(parsed.name()) && parsed.params() != null && parsed.params().isEmpty();
    if (valueOf || values) {
      Type enumType = sema.factTypes().typeFromName(erase(ownerId));
      method.returnTypeSymbol((valueOf ? enumType : JType.array(sema, (JType) enumType)).symbol());
      method.addModifiers(List.of("public", "static"));
    }
  }

  /** Flags, annotations and thrown types the {@code types} answer gives a library member the dump names. */
  private void applyLibraryMember(JSymbol symbol, String id) {
    MemberId parsed = sema.parseMember(id);
    if (parsed == null || parsed.arityOnly() || JSema.ARRAY.equals(parsed.owner())) {
      return;
    }
    String ownerName = erase(parsed.owner());
    sema.typeSymbol(ownerName);
    JsonObject member = sema.lookup().findMember(ownerName, parsed, new HashSet<>(), MemberLookup.Match.TYPED);
    if (member == null || member.has("id")) {
      return;
    }
    applyMemberFlags(symbol, member);
    sema.annotationFacts().libraryAnnotations(symbol, id, member);
    List<String> thrown = strings(member, THROWS);
    if (symbol instanceof JMethodSymbol method && !thrown.isEmpty()) {
      method.thrownTypes(thrown.stream().map(sema.factTypes()::typeFromName).toList());
    }
    if (symbol instanceof JMethodSymbol method && member.get(VARARGS) instanceof JsonPrimitive varArgs && varArgs.isBoolean()) {
      method.varArgs(varArgs.getAsBoolean());
      method.varArgsKnown(true);
    }
  }
}
