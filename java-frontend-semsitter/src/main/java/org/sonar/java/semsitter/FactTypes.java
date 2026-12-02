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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonarsource.semsitter.wire.TypeRef;

import static org.sonar.java.semsitter.SemaFacts.erase;
import static org.sonar.java.semsitter.SemaFacts.parameterKey;
import static org.sonar.java.semsitter.SemaFacts.text;

/** Builds types from the type references written in facts and descriptors. */
final class FactTypes {

  private static final String OBJECT = "java.lang.Object";
  private static final String TERM = "java::";
  private static final String ARRAY_TERM = "{array}(";
  private static final String INSTANCE_TERM = "{instance}(";
  private static final String WILDCARD_TERM = "{wildcard}(";
  private final JSema sema;
  private final Map<String, Symbol> placeholders = new HashMap<>();
  private final Map<String, List<Type>> descriptorParameters = new HashMap<>();

  @Nullable
  private Map<String, List<String>> typeVariablesByOwner;

  FactTypes(JSema sema) {
    this.sema = sema;
  }

  void invalidateDeclaredVariables() {
    typeVariablesByOwner = null;
  }

  JType typeFromFact(JsonObject fact) {
    return typeFromFact(fact, Map.of());
  }

  JType typeFromFact(JsonObject fact, Map<String, Type> substitution) {
    return typeFromFact(fact, substitution, false);
  }

  JType typeFromFact(JsonObject fact, Map<String, Type> substitution, boolean captureWildcard) {
    String kind = text(fact, "kind");
    if (JSema.ARRAY.equals(kind) && fact.getAsJsonObject("elem") != null) {
      return JType.array(sema, typeFromFact(fact.getAsJsonObject("elem"), substitution, captureWildcard));
    }
    if (JSema.WILDCARD.equals(kind)) {
      return wildcardFromFact(fact, substitution, captureWildcard);
    }
    if ("typevar".equals(kind)) {
      return typeVariable(text(fact, "id"), substitution);
    }
    if ("unknown".equals(kind)) {
      return JType.unknown(sema);
    }
    String id = text(fact, "id");
    if (id == null) {
      return JType.unknown(sema);
    }
    List<JType> args = new ArrayList<>();
    if (fact.has("args")) {
      for (JsonElement arg : fact.getAsJsonArray("args")) {
        if (arg.isJsonObject()) {
          args.add(typeFromFact(arg.getAsJsonObject(), substitution, captureWildcard));
        }
      }
    }
    return namedType(id, args, captureWildcard);
  }

  /** The type a document declares for a symbol; its wildcards are unbounded. */
  JType typeFromRef(TypeRef type) {
    String kind = type.getKind();
    if (JSema.ARRAY.equals(kind) && type.hasElement()) {
      return JType.array(sema, typeFromRef(type.getElement()));
    }
    if (JSema.WILDCARD.equals(kind)) {
      return JType.wildcard(sema, sema.asJType(sema.getClassType(OBJECT)));
    }
    if ("typevar".equals(kind)) {
      return typeVariable(text(type.getId()), Map.of());
    }
    if ("unknown".equals(kind) || type.getId().isEmpty()) {
      return JType.unknown(sema);
    }
    List<JType> args = new ArrayList<>();
    for (TypeRef argument : type.getArgumentsList()) {
      args.add(typeFromRef(argument));
    }
    return namedType(type.getId(), args, false);
  }

  /** A supertype fact: the loaded raw type, parameterized when the fact has type arguments. */
  Type supertypeFromFact(JsonObject fact) {
    Type raw = sema.getClassType(erase(Objects.requireNonNull(text(fact, "id"))));
    JsonArray args = fact.getAsJsonArray("args");
    if (args == null || args.isEmpty() || !(raw instanceof JType rawType)) {
      return raw;
    }
    List<JType> resolved = new ArrayList<>();
    for (JsonElement arg : args) {
      if (arg.isJsonObject()) {
        resolved.add(typeFromFact(arg.getAsJsonObject()));
      }
    }
    return JType.named(sema, rawType.fullyQualifiedName(), resolved);
  }

  static List<JsonObject> objects(JsonObject object, String key) {
    if (!object.has(key) || !object.get(key).isJsonArray()) {
      return List.of();
    }
    List<JsonObject> values = new ArrayList<>();
    for (JsonElement item : object.getAsJsonArray(key)) {
      if (item.isJsonObject()) {
        values.add(item.getAsJsonObject());
      }
    }
    return values;
  }

  /**
   * The type a fact names: a class, a primitive, a type variable item, an array or a structured SemSitter type term
   * ({@code {array}(...)}, {@code {instance}(...)}, {@code {wildcard}(...)}). Unrecognized {@code {...}} terms stay unknown.
   */
  Type typeFromName(String id) {
    String name = id.startsWith(TERM) ? id.substring(TERM.length()) : id;
    if (name.startsWith("{")) {
      return typeFromTerm(name);
    }
    if (name.endsWith(SemaFacts.ARRAY_SUFFIX)) {
      return JType.array(sema, sema.asJType(typeFromName(name.substring(0, name.length() - SemaFacts.ARRAY_SUFFIX.length()))));
    }
    if (SemaFacts.isTypeParameterId(name)) {
      if (sema.resolve(name) instanceof JTypeSymbol variable && variable.isTypeParameter()) {
        if (variable.type().isUnknown()) {
          variable.type(JType.typeVar(sema, variable.name(), name));
        }
        return variable.type();
      }
      String varName = name.substring(name.lastIndexOf("::<") + 3, name.length() - 1);
      return JType.typeVar(sema, varName, name);
    }
    JTypeSymbol variable = typeParameterItem(name);
    if (variable != null) {
      return variable.type();
    }
    String erased = erase(name);
    if (JSema.PRIMITIVES.contains(erased)) {
      return sema.primitiveType(erased);
    }
    return sema.getClassType(erased);
  }

  private Type typeFromTerm(String term) {
    if (!term.endsWith(")")) {
      return JType.unknown(sema);
    }
    if (term.startsWith(ARRAY_TERM)) {
      String element = term.substring(ARRAY_TERM.length(), term.length() - 1);
      return JType.array(sema, sema.asJType(typeFromName(element)));
    }
    if (term.startsWith(INSTANCE_TERM)) {
      return instanceFromTerm(term.substring(INSTANCE_TERM.length(), term.length() - 1));
    }
    if (term.startsWith(WILDCARD_TERM)) {
      return wildcardFromTerm(term.substring(WILDCARD_TERM.length(), term.length() - 1));
    }
    return JType.unknown(sema);
  }

  private Type instanceFromTerm(String body) {
    List<String> parts = splitTermArgs(body);
    if (parts.isEmpty()) {
      return JType.unknown(sema);
    }
    List<JType> args = new ArrayList<>(Math.max(0, parts.size() - 1));
    for (int i = 1; i < parts.size(); i++) {
      args.add(sema.asJType(typeFromName(parts.get(i))));
    }
    return namedType(parts.get(0), args, false);
  }

  private Type wildcardFromTerm(String body) {
    List<String> parts = splitTermArgs(body);
    if (parts.size() == 1 && "@bound_kind=unbounded".equals(parts.get(0))) {
      return JType.wildcard(sema, sema.asJType(sema.getClassType(OBJECT)));
    }
    if (parts.size() == 2 && "@bound_kind=extends".equals(parts.get(1))) {
      return JType.wildcard(sema, sema.asJType(typeFromName(parts.get(0))));
    }
    if (parts.size() == 2 && "@bound_kind=super".equals(parts.get(1))) {
      return JType.superWildcard(sema, sema.asJType(typeFromName(parts.get(0))));
    }
    return JType.unknown(sema);
  }

  private static List<String> splitTermArgs(String body) {
    if (body.isEmpty()) {
      return List.of();
    }
    List<String> parts = new ArrayList<>();
    int depth = 0;
    int start = 0;
    for (int i = 0; i < body.length(); i++) {
      char c = body.charAt(i);
      if (c == '(') {
        depth++;
      } else if (c == ')') {
        depth--;
      } else if (c == ';' && depth == 0) {
        parts.add(body.substring(start, i));
        start = i + 1;
      }
    }
    parts.add(body.substring(start));
    return parts;
  }

  /** The parameter of a method no source declares: one symbol per method and position, whichever call it is seen from. */
  Symbol parameterPlaceholder(JMethodSymbol method, int index, Type type) {
    String key = method.id + "#" + index + "#" + type.fullyQualifiedName();
    if (method.id != null && sema.declaredMembers.libraryAnnotations.containsKey(parameterKey(method.id, index))) {
      return placeholders.computeIfAbsent(key, k -> {
        JVariableSymbol annotated = new JVariableSymbol(sema, parameterKey(method.id, index), "arg" + index, "param");
        annotated.owner(method);
        annotated.type(type);
        return annotated;
      });
    }
    return method.id == null ? new JVariableSymbol.ParameterPlaceholderSymbol(index, method, type)
      : placeholders.computeIfAbsent(key, k -> new JVariableSymbol.ParameterPlaceholderSymbol(index, method, type));
  }

  List<Type> parameterTypesOf(String descriptor) {
    List<Type> cached = descriptorParameters.get(descriptor);
    if (cached != null) {
      return cached;
    }
    List<Type> types = new ArrayList<>();
    int[] index = {1};
    while (index[0] < descriptor.length() && descriptor.charAt(index[0]) != ')') {
      types.add(readDescriptor(descriptor, index));
    }
    List<Type> immutable = List.copyOf(types);
    descriptorParameters.put(descriptor, immutable);
    return immutable;
  }

  Type returnTypeOf(String descriptor) {
    int close = descriptor.indexOf(')');
    return close < 0 || close + 1 >= descriptor.length() ? JType.unknown(sema) : readDescriptor(descriptor, new int[] {close + 1});
  }

  Type readDescriptor(String descriptor, int[] index) {
    int array = 0;
    while (descriptor.charAt(index[0]) == '[') {
      array++;
      index[0]++;
    }
    Type type;
    char kind = descriptor.charAt(index[0]);
    if (kind == 'L') {
      int semi = descriptor.indexOf(';', index[0]);
      String binary = descriptor.substring(index[0] + 1, semi).replace('/', '.');
      index[0] = semi + 1;
      type = sema.getClassType(binary);
    } else {
      index[0]++;
      type = sema.primitiveType(switch (kind) {
        case 'B' -> "byte";
        case 'C' -> "char";
        case 'D' -> "double";
        case 'F' -> "float";
        case 'I' -> "int";
        case 'J' -> "long";
        case 'S' -> "short";
        case 'Z' -> "boolean";
        default -> "void";
      });
    }
    for (int i = 0; i < array; i++) {
      type = JType.array(sema, sema.asJType(type));
    }
    return type;
  }

  private JType typeVariable(@Nullable String id, Map<String, Type> substitution) {
    Type substituted = substitution.get(id);
    if (substituted != null) {
      return sema.asJType(substituted);
    }
    int open = id == null ? -1 : id.lastIndexOf('<');
    String name = open >= 0 && id.endsWith(">") ? id.substring(open + 1, id.length() - 1) : id;
    return JType.typeVar(sema, name == null ? "" : name, id);
  }

  private JType namedType(String id, List<JType> args, boolean captureWildcard) {
    String erased = erase(id);
    if (JSema.PRIMITIVES.contains(erased)) {
      return sema.primitiveType(erased);
    }
    if (captureWildcard) {
      boundCaptures(erased, args);
    }
    return JType.named(sema, erased, args);
  }

  /** An unbounded wildcard argument is captured with the bound its type parameter declares. */
  private void boundCaptures(String owner, List<JType> arguments) {
    for (int i = 0; i < arguments.size(); i++) {
      JType argument = arguments.get(i);
      if (argument.isCapture() && argument.element != null && argument.element.is(OBJECT)) {
        JType bound = declaredBound(owner, i);
        if (bound != null) {
          arguments.set(i, JType.capture(sema, bound));
        }
      }
    }
  }

  /** The class bound the {@code index}th type parameter of {@code owner} declares, when it is more than Object. */
  @Nullable
  private JType declaredBound(String owner, int index) {
    JsonObject info = sema.typeInfos.get(sema.sourceName(owner));
    if (info == null || !(info.get("typeVarBounds") instanceof JsonArray bounds) || bounds.size() <= index
      || !(bounds.get(index) instanceof JsonArray list) || list.isEmpty() || !(list.get(0) instanceof JsonObject fact)) {
      return null;
    }
    JType bound = typeFromFact(fact);
    return bound.isUnknown() || bound.is(OBJECT) ? null : bound;
  }

  private JType wildcardFromFact(JsonObject fact, Map<String, Type> substitution, boolean capture) {
    JType object = sema.asJType(sema.getClassType(OBJECT));
    JType upper = fact.get(JSema.EXTENDS) instanceof JsonObject bound ? typeFromFact(bound, substitution) : object;
    if (capture) {
      return JType.capture(sema, upper.isUnknown() ? object : upper);
    }
    if (fact.get("super") instanceof JsonObject bound) {
      return JType.superWildcard(sema, typeFromFact(bound, substitution));
    }
    return JType.wildcard(sema, upper);
  }

  /**
   * The type variable a result names as {@code <owner>::``<position>} for a callable, the position-th variable the dump
   * declares as {@code <owner><name>}, or as {@code <owner>::`<position>} for a class, where the variables of the
   * enclosing classes come first.
   */
  @Nullable
  private JTypeSymbol typeParameterItem(String name) {
    int marker = name.lastIndexOf("::`");
    boolean callable = marker >= 0 && name.startsWith("::``", marker);
    int digits = -1;
    if (marker >= 0) {
      digits = marker + (callable ? 4 : 3);
    }
    if (marker <= 0 || name.length() == digits || !name.substring(digits).chars().allMatch(Character::isDigit)) {
      return null;
    }
    String owner = name.substring(0, marker);
    int position = Integer.parseInt(name.substring(digits));
    List<String> variables = new ArrayList<>();
    if (!callable) {
      for (int nested = owner.indexOf('$'); nested > 0; nested = owner.indexOf('$', nested + 1)) {
        variables.addAll(declaredVariables(owner.substring(0, nested)));
      }
    }
    variables.addAll(declaredVariables(owner));
    if (position >= variables.size() || !(sema.resolve(variables.get(position)) instanceof JTypeSymbol variable) || !variable.isTypeParameter()) {
      return null;
    }
    if (variable.type().isUnknown()) {
      variable.type(JType.typeVar(sema, variable.name(), variables.get(position)));
    }
    return variable;
  }

  private List<String> declaredVariables(String owner) {
    if (typeVariablesByOwner == null) {
      typeVariablesByOwner = indexDeclaredVariables();
    }
    List<String> direct = typeVariablesByOwner.get(owner);
    String erased = erase(owner);
    if (erased.equals(owner)) {
      return direct == null ? List.of() : direct;
    }
    List<String> byErased = typeVariablesByOwner.get(erased);
    if (direct == null) {
      return byErased == null ? List.of() : byErased;
    }
    if (byErased == null) {
      return direct;
    }
    List<String> combined = new ArrayList<>(direct.size() + byErased.size());
    combined.addAll(direct);
    combined.addAll(byErased);
    return combined;
  }

  private Map<String, List<String>> indexDeclaredVariables() {
    Map<String, List<String>> index = new HashMap<>();
    for (Map.Entry<String, org.sonarsource.semsitter.wire.Symbol> entry : sema.dumpSymbols.entrySet()) {
      String key = entry.getKey();
      if (SemaFacts.isDeclaredTypeParameter(entry.getValue(), sema.facts.get(key))) {
        int sep = key.lastIndexOf("::<");
        int open = key.lastIndexOf('<');
        int ownerEnd = sep > 0 ? sep : open;
        if (ownerEnd > 0 && open == SemaFacts.matchingAngleOpen(key)) {
          index.computeIfAbsent(key.substring(0, ownerEnd), k -> new ArrayList<>()).add(key);
        }
      }
    }
    return index;
  }
}
