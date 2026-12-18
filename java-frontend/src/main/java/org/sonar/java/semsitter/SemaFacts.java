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

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonarsource.semsitter.wire.Fact;
import org.sonarsource.semsitter.wire.FactValue;
import org.sonarsource.semsitter.wire.Prop;
import org.sonarsource.semsitter.wire.TypeRef;

/** Stateless readers of the facts and member ids served by SemSitter. */
public final class SemaFacts {

  public static final String ARRAY_SUFFIX = "[]";
  public static final String SCOPE_SEPARATOR = "::";
  public static final String CONSTRUCTOR_NAME = "<init>";
  public static final String NULL_TYPE_NAME = "<nulltype>";
  public static final String UNKNOWN_TYPE_NAME = "!Unknown!";
  public static final String OBJECT_TYPE = "java.lang.Object";
  public static final String DEPRECATED_ANNOTATION = "java.lang.Deprecated";

  private SemaFacts() {
  }

  /** The name a member symbol created from {@code id} gets, or null when the id names no member. */
  @Nullable
  public static String memberName(String id) {
    MemberId parsed = parseMember(id);
    return parsed == null ? null : parsed.name();
  }

  /** The declared type a document gives a symbol, or null when it gives none. */
  @Nullable
  public static TypeRef typeFact(org.sonarsource.semsitter.wire.Symbol symbol) {
    FactValue value = symbol.getFactsMap().get("type");
    return value != null && value.hasType() ? value.getType() : null;
  }

  public static void addTypeName(Set<String> names, @Nullable String id) {
    if (id == null || id.isEmpty()) {
      return;
    }
    int hash = id.indexOf('#');
    String owner = hash < 0 ? id : id.substring(0, hash);
    if (owner.indexOf('%') >= 0 || owner.indexOf('(') >= 0 || isTypeParameterId(owner)) {
      return;
    }
    String erased = erase(owner);
    if (!erased.isEmpty() && !JSema.PRIMITIVES.contains(erased) && erased.indexOf(' ') < 0) {
      names.add(erased);
    }
  }

  public static void collectFactNames(Set<String> names, TypeRef type) {
    addTypeName(names, type.getId());
    for (TypeRef argument : type.getArgumentsList()) {
      collectFactNames(names, argument);
    }
    if (type.hasElement()) {
      collectFactNames(names, type.getElement());
    }
  }

  public static boolean isWellKnown(String fqn) {
    return OBJECT_TYPE.equals(fqn) || "java.lang.Cloneable".equals(fqn) || "java.io.Serializable".equals(fqn);
  }

  /** Whether {@code fqn} is a plain class name rather than a primitive, type parameter, array or synthetic scope name. */
  public static boolean isPlainTypeName(String fqn) {
    return !JSema.PRIMITIVES.contains(fqn) && fqn.indexOf('<') < 0 && !fqn.endsWith(ARRAY_SUFFIX) && !fqn.contains(SCOPE_SEPARATOR);
  }

  /** The graph fact a {@code types} answer gives a project member, in the shape a document gives it. */
  public static Fact fact(JsonObject json) {
    Objects.requireNonNull(json);
    Fact.Builder fact = Fact.newBuilder()
      .setKind(Objects.requireNonNullElse(text(json, "kind"), ""))
      .setParent(Objects.requireNonNullElse(text(json, "parent"), ""))
      .addAllExtends(strings(json, JSema.EXTENDS))
      .addAllImplements(strings(json, "implements"))
      .addAllReturns(strings(json, "returns"))
      .addAllType(strings(json, "type"))
      .addAllParams(strings(json, "params"))
      .addAllAnnotations(strings(json, JSema.ANNOTATIONS));
    if (json.get("props") instanceof JsonObject props) {
      for (String name : props.keySet()) {
        fact.addProps(Prop.newBuilder().setName(name).addAllValues(strings(props, name)));
      }
    }
    return fact.build();
  }

  public static String parameterKey(String methodId, int index) {
    return methodId + "@param" + index;
  }

  /** A constant spelled as text, as the boxed value of the field's primitive type. */
  public static Object constantOf(@Nullable Type type, String text) {
    String name = type == null ? "" : type.fullyQualifiedName();
    try {
      return switch (name) {
        case "int" -> Integer.valueOf(text);
        case "long" -> Long.valueOf(text);
        case "short" -> Short.valueOf(text);
        case "byte" -> Byte.valueOf(text);
        case "float" -> Float.valueOf(text);
        case "double" -> Double.valueOf(text);
        case "boolean" -> Boolean.valueOf(text);
        case "char" -> text.length() == 1 ? Integer.valueOf(text.charAt(0)) : text;
        default -> text;
      };
    } catch (NumberFormatException e) {
      return text;
    }
  }

  public static boolean isTypeFact(Fact fact) {
    String kind = fact.getKind();
    return "class".equals(kind) || "interface".equals(kind) || "enum".equals(kind) || JSema.RECORD.equals(kind)
      || "annotation".equals(kind) || "exception".equals(kind);
  }

  public static void applyMemberFlags(JSymbol symbol, JsonObject member) {
    List<String> modifiers = new ArrayList<>();
    if (truth(member, JSema.STATIC)) {
      modifiers.add(JSema.STATIC);
    }
    if (truth(member, "final")) {
      modifiers.add("final");
    }
    if (truth(member, "synchronized")) {
      modifiers.add("synchronized");
    }
    if (truth(member, JSema.ABSTRACT)) {
      modifiers.add(JSema.ABSTRACT);
    }
    String visibility = text(member, "vis");
    if (visibility != null && !"package".equals(visibility)) {
      modifiers.add(visibility);
    }
    symbol.addModifiers(modifiers);
  }

  public static List<String> parents(JsonObject info) {
    List<String> parents = new ArrayList<>();
    String superName = text(info, "super");
    if (superName != null) {
      parents.add(superName);
    }
    parents.addAll(strings(info, "interfaces"));
    parents.addAll(strings(info, "super"));
    return parents;
  }

  @Nullable
  public static MemberId parseMember(String id) {
    int hash = id.indexOf('#');
    if (hash < 0) {
      return null;
    }
    String owner = id.substring(0, hash);
    String rest = id.substring(hash + 1);
    int paren = rest.endsWith(")") ? rest.lastIndexOf('(') : -1;
    if (paren < 0) {
      return new MemberId(owner, rest, null, false, -1, List.of());
    }
    String name = erase(rest.substring(0, paren));
    String params = rest.substring(paren + 1, rest.length() - 1);
    boolean arityOnly = !params.isEmpty() && params.chars().allMatch(Character::isDigit);
    List<String> paramList = splitParams(params);
    int arity = arityOnly ? Integer.parseInt(params) : paramList.size();
    return new MemberId(owner, name, params, arityOnly, arity, paramList);
  }

  public static String erase(String id) {
    return SessionTypes.erase(id);
  }

  /** Whether {@code id} names a type parameter (e.g. {@code p.Box<T>::<T>} or {@code p.A#f()::<T>}). */
  public static boolean isTypeParameterId(String id) {
    return id.contains("::<") && id.endsWith(">");
  }

  /** Whether a symbol in the document dump declares a type parameter rather than a class or interface. */
  public static boolean isDeclaredTypeParameter(org.sonarsource.semsitter.wire.Symbol dump, @Nullable Fact fact) {
    String id = dump.getId();
    if (!"type".equals(dump.getKind()) || !id.endsWith(">")) {
      return false;
    }
    if (isTypeParameterId(id)) {
      return true;
    }
    if (fact != null && !fact.getKind().isEmpty()) {
      return "type_parameter".equals(fact.getKind()) || "type_variable".equals(fact.getKind());
    }
    int open = matchingAngleOpen(id);
    String name = dump.getName();
    return open > 0 && !name.isEmpty() && id.substring(open + 1, id.length() - 1).startsWith(name);
  }

  public static int matchingAngleOpen(String id) {
    if (!id.endsWith(">")) {
      return -1;
    }
    int depth = 0;
    for (int i = id.length() - 1; i >= 0; i--) {
      char c = id.charAt(i);
      if (c == '>') {
        depth++;
      } else if (c == '<') {
        depth--;
        if (depth == 0) {
          return i;
        }
      }
    }
    return -1;
  }

  public static String simpleName(String fqn) {
    int boundary = Math.max(fqn.lastIndexOf('.'), fqn.lastIndexOf('$'));
    String name = boundary < 0 ? fqn : fqn.substring(boundary + 1);
    return isAnonymousName(name) ? "" : name;
  }

  /** An anonymous class is named by its ordinal, which a source name never is. */
  public static boolean isAnonymousName(String name) {
    return !name.isEmpty() && name.chars().allMatch(Character::isDigit);
  }

  public static String packageName(String fqn) {
    String top = fqn;
    int nested = top.indexOf('$');
    if (nested >= 0) {
      top = top.substring(0, nested);
    }
    int dot = top.lastIndexOf('.');
    return dot < 0 ? "" : top.substring(0, dot);
  }

  @Nullable
  public static String text(@Nullable JsonObject object, String key) {
    JsonElement element = object == null ? null : object.get(key);
    return element != null && element.isJsonPrimitive() ? element.getAsString() : null;
  }

  @Nullable
  public static String text(String value) {
    return value.isEmpty() ? null : value;
  }

  /** The values of the last property named {@code name}, as a later key of a JSON object replaces an earlier one. */
  public static List<String> prop(Fact fact, String name) {
    List<String> values = List.of();
    for (Prop prop : fact.getPropsList()) {
      if (name.equals(prop.getName())) {
        values = prop.getValuesList();
      }
    }
    return values;
  }

  public static boolean truth(JsonObject object, String key) {
    return object.has(key) && object.get(key).isJsonPrimitive() && object.get(key).getAsBoolean();
  }

  public static List<String> strings(@Nullable JsonObject object, String key) {
    if (object == null || !object.has(key) || object.get(key).isJsonNull()) {
      return List.of();
    }
    JsonElement element = object.get(key);
    if (element.isJsonPrimitive()) {
      return List.of(element.getAsString());
    }
    if (!element.isJsonArray()) {
      return List.of();
    }
    List<String> values = new ArrayList<>();
    for (JsonElement item : element.getAsJsonArray()) {
      if (item.isJsonPrimitive()) {
        values.add(item.getAsString());
      }
    }
    return values;
  }

  public static List<String> flat(JsonObject object, String key) {
    return flat(strings(object, key));
  }

  public static List<String> flat(List<String> strings) {
    List<String> values = new ArrayList<>();
    for (String value : strings) {
      for (String part : splitParams(value)) {
        if (!part.isBlank()) {
          values.add(part.trim());
        }
      }
    }
    return values;
  }

  private static List<String> splitParams(String params) {
    if (params.isEmpty()) {
      return List.of();
    }
    List<String> result = new ArrayList<>();
    int depth = 0;
    int start = 0;
    for (int i = 0; i < params.length(); i++) {
      char current = params.charAt(i);
      if (current == '<' || current == '(') {
        depth++;
      } else if (current == '>' || current == ')') {
        depth--;
      } else if (current == ',' && depth == 0) {
        result.add(params.substring(start, i));
        start = i + 1;
      }
    }
    result.add(params.substring(start));
    return result;
  }
}
