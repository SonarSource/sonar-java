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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;

import static org.sonar.java.semsitter.SemaFacts.erase;
import static org.sonar.java.semsitter.SemaFacts.parents;
import static org.sonar.java.semsitter.SemaFacts.text;

/** Finds declared methods and fields by name and arguments. */
public final class MemberLookup {

  private static final Set<String> OBJECT_METHODS = Set.of("equals/1", "hashCode/0", "toString/0");

  private final JSema sema;
  private final OverloadRanking overloads;
  private final Map<String, Map<String, List<JsonObject>>> membersByTypeName = new HashMap<>();
  private final Map<String, Optional<JMethodSymbol>> functionalMethods = new HashMap<>();

  public MemberLookup(JSema sema) {
    this.sema = sema;
    this.overloads = new OverloadRanking(sema);
  }

  public OverloadRanking overloads() {
    return overloads;
  }

  public void invalidate(String typeKey) {
    membersByTypeName.remove(typeKey);
  }

  public void invalidateFunctionalMethods() {
    functionalMethods.clear();
  }

  public List<JsonObject> membersNamed(String ownerFqn, String name) {
    String key = sema.sourceName(ownerFqn);
    JsonObject info = sema.typeInfos.get(key);
    if (info == null) {
      return List.of();
    }
    return membersByTypeName.computeIfAbsent(key, k -> indexMembers(info)).getOrDefault(name, List.of());
  }

  @Nullable
  public Symbol.VariableSymbol enumConstant(@Nullable String typeName, @Nullable String constName) {
    if (constName == null) {
      return null;
    }
    String ownerName = typeName == null || typeName.isBlank() ? "" : erase(typeName);
    String id = (ownerName.isEmpty() ? "enum" : ownerName) + "#" + constName;
    if (sema.symbols.get(id) instanceof Symbol.VariableSymbol variable) {
      return variable;
    }
    JTypeSymbol type = ownerName.isEmpty() ? null : sema.typeSymbol(ownerName);
    JVariableSymbol created = new JVariableSymbol(sema, id, constName, "enum_member");
    if (type != null) {
      created.owner(type);
      created.type(type.type());
    }
    created.addModifiers(List.of("public", "static", "final"));
    if (sema.annotationFacts().declaredAnnotations(id).stream().anyMatch(annotation -> SemaFacts.DEPRECATED_ANNOTATION.equals(annotation.name()))) {
      created.deprecated(true);
    } else {
      sema.libraryMembers().applyDeprecation(created, sema.sourceName(ownerName), constName);
    }
    sema.symbols.put(id, created);
    return created;
  }

  /**
   * Return type of a call. A JDK member can name the class type parameter its erased return
   * stands for ({@code List.get} returns {@code E}), which is taken from the receiver.
   */
  public Symbol receiverSymbol(Symbol.TypeSymbol type, String name, Type receiverType) {
    String id = (type instanceof JSymbol symbol && symbol.id != null ? symbol.id : type.name()) + "#" + name;
    JSymbol found = sema.symbols.get(id);
    if (found != null) {
      return found;
    }
    JVariableSymbol variable = new JVariableSymbol(sema, id, name, "field");
    variable.owner(type);
    variable.type(receiverType);
    variable.addModifiers(List.of("final"));
    variable.receiver(true);
    sema.symbols.put(id, variable);
    return variable;
  }

  /**
   * The method {@code name} of {@code ownerFqn} or of one of its supertypes that Java would pick for {@code arguments}:
   * applicable by subtyping first, then with boxing, then as varargs, and the most specific of those.
   */
  @Nullable
  public Symbol.MethodSymbol declaredMethod(String ownerFqn, String name, List<Type> arguments) {
    return declaredMethod(ownerFqn, name, arguments, Set.of());
  }

  /** Whether {@code ownerFqn} or one of its supertypes declares a method named {@code name}, whatever its parameters. */
  public boolean hasMethodNamed(String ownerFqn, String name) {
    List<Symbol.MethodSymbol> found = new ArrayList<>();
    collectMethods(ownerFqn, ownerFqn, name, new HashSet<>(), found);
    return !found.isEmpty();
  }

  /** [declaredMethod] where the arguments at {@code functions} are lambdas or method references, which only a functional interface takes. */
  @Nullable
  public Symbol.MethodSymbol declaredMethod(String ownerFqn, String name, List<Type> arguments, Set<Integer> functions) {
    return declaredMethod(ownerFqn, name, arguments, functions, true);
  }

  /** The method Java would pick for {@code arguments} among those declared by {@code ownerFqn}, without guessing one that is not applicable. */
  @Nullable
  public Symbol.MethodSymbol applicableMethod(String ownerFqn, String name, List<Type> arguments) {
    return declaredMethod(ownerFqn, name, arguments, Set.of(), false);
  }

  @Nullable
  private Symbol.MethodSymbol declaredMethod(String ownerFqn, String name, List<Type> arguments, Set<Integer> functions, boolean guessSameArity) {
    if (!sema.declaresType(ownerFqn)) {
      return null;
    }
    List<Symbol.MethodSymbol> candidates = new ArrayList<>();
    collectMethods(ownerFqn, ownerFqn, name, new HashSet<>(), candidates);
    if (!functions.isEmpty()) {
      candidates.removeIf(method -> takesNoFunction(method, functions));
    }
    for (int phase = 0; phase < 3; phase++) {
      int current = phase;
      List<Symbol.MethodSymbol> applicable = candidates.stream().filter(method -> OverloadRanking.applicable(method, arguments, current)).toList();
      if (!applicable.isEmpty()) {
        return applicable.stream().filter(method -> applicable.stream().allMatch(other -> OverloadRanking.moreSpecific(method, other))).findFirst().orElse(applicable.get(0));
      }
    }
    if (!guessSameArity) {
      return null;
    }
    List<Symbol.MethodSymbol> sameArity = candidates.stream()
      .filter(method -> {
        int parameters = JMethodSymbol.erasedParameters(method).size();
        return method.isVarArgsMethod() ? (arguments.size() >= (parameters - 1)) : (parameters == arguments.size());
      })
      .toList();
    if (sameArity.size() == 1) {
      return sameArity.get(0);
    }
    return null;
  }

  public boolean takesNoFunction(Symbol.MethodSymbol method, Set<Integer> functions) {
    List<Type> parameters = JMethodSymbol.erasedParameters(method);
    for (int index : functions) {
      if (index >= parameters.size()) {
        continue;
      }
      Type target = parameters.get(index).erasure();
      if (target.isPrimitive() || target.isArray() || (target.isClass() && !target.isUnknown() && !target.isTypeVar() && !target.symbol().isUnknown()
        && (!target.symbol().isInterface() || (sema.declaresType(target.fullyQualifiedName()) && functionalMethod(target) == null)))) {
        return true;
      }
    }
    return false;
  }

  /** ECJ leaves a call unresolved when no declaration takes this many arguments, rather than guessing one. */
  public static boolean arityMatches(Symbol.MethodSymbol method, int argumentCount) {
    int parameters = JMethodSymbol.erasedParameters(method).size();
    return method.isVarArgsMethod() ? (argumentCount >= (parameters - 1)) : (argumentCount == parameters);
  }

  /** The single abstract method of {@code type} when it is a functional interface, else null. */
  @Nullable
  public JMethodSymbol functionalMethod(Type type) {
    String fqn = type.erasure().fullyQualifiedName();
    if (!type.isClass() || !type.symbol().isInterface() || !sema.declaresType(fqn)) {
      return null;
    }
    if (functionalMethods.containsKey(fqn)) {
      return functionalMethods.get(fqn).orElse(null);
    }
    List<JMethodSymbol> all = new ArrayList<>();
    collectInterfaceMethods(fqn, new HashSet<>(), all);
    Set<String> overridden = all.stream()
      .flatMap(method -> method.overriddenSymbols().stream())
      .map(Symbol.MethodSymbol::signature)
      .collect(Collectors.toSet());
    Map<String, JMethodSymbol> found = new LinkedHashMap<>();
    for (JMethodSymbol method : all) {
      if (method.isAbstract() && !OBJECT_METHODS.contains(method.name() + "/" + method.erasedParameterTypes().size())
        && !overridden.contains(method.signature())) {
        found.putIfAbsent(method.name() + method.erasedParameterTypes().stream().map(param -> param.erasure().fullyQualifiedName()).toList(), method);
      }
    }
    JMethodSymbol single = found.size() == 1 ? found.values().iterator().next() : null;
    functionalMethods.put(fqn, Optional.ofNullable(single));
    return single;
  }

  /** The field {@code name} that {@code ownerFqn} or one of its supertypes declares, if any. */
  @Nullable
  public Symbol.VariableSymbol declaredField(String ownerFqn, String name) {
    return declaredField(ownerFqn, name, new HashSet<>());
  }

  @Nullable
  public Symbol.VariableSymbol declaredField(String ownerFqn, String name, Set<String> seen) {
    if (!seen.add(ownerFqn) || !sema.declaresType(ownerFqn)) {
      return null;
    }
    for (JsonObject member : membersNamed(ownerFqn, name)) {
      Symbol.VariableSymbol field = declaredFieldOf(ownerFqn, name, member);
      if (field != null) {
        return field;
      }
    }
    JsonObject info = sema.typeInfos.get(sema.sourceName(ownerFqn));
    for (String parent : parents(info)) {
      Symbol.VariableSymbol found = declaredField(erase(parent), name, seen);
      if (found != null) {
        return found;
      }
    }
    return null;
  }

  /** The type, among {@code ownerFqn} and its supertypes, whose members include {@code member}, or null when none does. */
  @Nullable
  public String declaringType(String ownerFqn, JsonObject member, Set<String> seen) {
    JsonObject info = seen.add(ownerFqn) ? sema.typeInfos.get(sema.sourceName(ownerFqn)) : null;
    if (info == null) {
      return null;
    }
    JsonArray members = info.getAsJsonArray(JSema.MEMBERS);
    if (members != null && members.asList().stream().anyMatch(candidate -> candidate == member)) {
      return ownerFqn;
    }
    for (String parent : parents(info)) {
      String found = declaringType(erase(parent), member, seen);
      if (found != null) {
        return found;
      }
    }
    return null;
  }

  @Nullable
  public JsonObject findMember(String ownerFqn, MemberId parsed, Set<String> seen, Match match) {
    if (!seen.add(ownerFqn)) {
      return null;
    }
    String name = plainName(parsed.name());
    JsonObject found = matchMembers(membersNamed(ownerFqn, name), parsed, match);
    if (found != null) {
      return found;
    }
    JsonObject info = sema.typeInfos.get(sema.sourceName(ownerFqn));
    if (info == null || SemaFacts.CONSTRUCTOR_NAME.equals(name)) {
      return null;
    }
    for (String parent : parents(info)) {
      found = findMember(erase(parent), parsed, seen, match);
      if (found != null) {
        return found;
      }
    }
    return null;
  }

  private Map<String, List<JsonObject>> indexMembers(JsonObject info) {
    JsonArray members = info.getAsJsonArray(JSema.MEMBERS);
    if (members == null) {
      return Map.of();
    }
    Map<String, List<JsonObject>> index = new HashMap<>();
    for (JsonElement element : members) {
      JsonObject member = element.getAsJsonObject();
      String memberName = memberNameOf(member);
      if (memberName != null) {
        index.computeIfAbsent(memberName, k -> new ArrayList<>()).add(member);
      }
    }
    return index;
  }

  @Nullable
  private String memberNameOf(JsonObject member) {
    String written = text(member, "name");
    if (written != null) {
      return plainName(written);
    }
    String id = text(member, "id");
    if (id != null) {
      MemberId parsed = sema.parseMember(id);
      return parsed == null ? null : plainName(parsed.name());
    }
    return null;
  }

  private void collectInterfaceMethods(String ownerFqn, Set<String> seen, List<JMethodSymbol> found) {
    if (!seen.add(ownerFqn) || !sema.declaresType(ownerFqn)) {
      return;
    }
    JsonObject info = sema.typeInfos.get(sema.sourceName(ownerFqn));
    JsonArray members = info.getAsJsonArray(JSema.MEMBERS);
    if (members != null) {
      for (JsonElement element : members) {
        if (sema.libraryMembers().memberFromTypeInfo(sema.typeSymbol(ownerFqn), element.getAsJsonObject()) instanceof JMethodSymbol method
          && !method.isUnknown() && !method.isStatic() && !method.isPrivate()) {
          found.add(method);
        }
      }
    }
    parents(info).forEach(parent -> collectInterfaceMethods(erase(parent), seen, found));
  }

  @Nullable
  private Symbol.VariableSymbol declaredFieldOf(String ownerFqn, String name, JsonObject member) {
    MemberId id = member.has("id") ? sema.parseMember(member.get("id").getAsString()) : null;
    boolean named = id == null ? (name.equals(text(member, "name")) && "f".equals(text(member, "k"))) : (name.equals(id.name()) && id.params() == null);
    if (named && sema.libraryMembers().memberFromTypeInfo(sema.typeSymbol(ownerFqn), member) instanceof Symbol.VariableSymbol field && !field.isUnknown()) {
      return field;
    }
    return null;
  }

  /** Methods named {@code name} that {@code root} has: a static method of an interface is not inherited. */
  private void collectMethods(String root, String ownerFqn, String name, Set<String> seen, List<Symbol.MethodSymbol> found) {
    if (!seen.add(ownerFqn) || !sema.declaresType(ownerFqn)) {
      return;
    }
    JsonObject info = sema.typeInfos.get(sema.sourceName(ownerFqn));
    boolean inheritedInterface = !ownerFqn.equals(root) && sema.typeSymbol(ownerFqn).isInterface();
    for (JsonObject member : membersNamed(ownerFqn, name)) {
      addMethod(ownerFqn, name, member, inheritedInterface, found);
    }
    if (!SemaFacts.CONSTRUCTOR_NAME.equals(name)) {
      parents(info).forEach(parent -> collectMethods(root, erase(parent), name, seen, found));
      if (sema.typeSymbol(ownerFqn) instanceof JTypeSymbol declared && declared.superName() != null) {
        collectMethods(root, erase(declared.superName()), name, seen, found);
      }
    }
  }

  private void addMethod(String ownerFqn, String name, JsonObject member, boolean inheritedInterface, List<Symbol.MethodSymbol> found) {
    MemberId id = member.has("id") ? sema.parseMember(member.get("id").getAsString()) : null;
    boolean named = id == null ? (name.equals(text(member, "name")) && "m".equals(text(member, "k"))) : (name.equals(plainName(id.name())) && id.params() != null);
    if (named && sema.libraryMembers().memberFromTypeInfo(sema.typeSymbol(ownerFqn), member) instanceof Symbol.MethodSymbol method && !method.isUnknown()
      && !(inheritedInterface && method.isStatic())) {
      found.add(method);
    }
  }

  @Nullable
  private JsonObject matchMembers(List<JsonObject> members, MemberId parsed, Match match) {
    for (JsonObject member : members) {
      if (matches(member, parsed, match)) {
        return member;
      }
    }
    return null;
  }

  private boolean matches(JsonObject member, MemberId parsed, Match match) {
    String parsedName = plainName(parsed.name());
    String id = text(member, "id");
    if (id != null) {
      MemberId other = sema.parseMember(id);
      return other != null && parsedName.equals(plainName(other.name())) && parsed.arity() == other.arity()
        && (parsed.arityOnly() || other.arityOnly() || Objects.equals(parsed.params(), other.params()));
    }
    if (!parsedName.equals(text(member, "name"))) {
      return false;
    }
    boolean method = parsed.params() != null;
    if (method != "m".equals(text(member, "k"))) {
      return false;
    }
    if (!method) {
      return true;
    }
    String descriptor = text(member, "desc");
    if (descriptor == null) {
      return false;
    }
    List<Type> declaredParams = sema.factTypes().parameterTypesOf(descriptor);
    int declaredCount = declaredParams.size();
    return switch (match) {
      case TYPED -> declaredCount == parsed.arity() && sameErasures(declaredParams, parsed.paramList());
      case ARITY -> declaredCount == parsed.arity();
      case VARARGS -> declaredCount > 0 && parsed.arity() >= declaredCount - 1 && declaredParams.get(declaredCount - 1).isArray();
    };
  }

  private static boolean sameErasures(List<Type> declared, List<String> names) {
    for (int i = 0; i < declared.size(); i++) {
      String expected = declared.get(i).erasure().fullyQualifiedName().replace('$', '.');
      if (!expected.equals(erasedName(names.get(i)))) {
        return false;
      }
    }
    return true;
  }

  private static String erasedName(String name) {
    StringBuilder out = new StringBuilder(name.length());
    int depth = 0;
    for (char current : erase(name).toCharArray()) {
      if (current == '<') {
        depth++;
      } else if (current == '>') {
        depth--;
      } else if (depth == 0) {
        out.append(current == '$' ? '.' : current);
      }
    }
    return out.toString().replace("...", SemaFacts.ARRAY_SUFFIX).trim();
  }

  private static String plainName(String name) {
    if (name.startsWith(SemaFacts.CONSTRUCTOR_NAME)) {
      return SemaFacts.CONSTRUCTOR_NAME;
    }
    int angle = name.indexOf('<');
    return angle > 0 ? name.substring(0, angle) : name;
  }

  public enum Match {
    TYPED, ARITY, VARARGS
  }
}
