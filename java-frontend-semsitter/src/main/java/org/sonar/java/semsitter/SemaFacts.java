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
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonarsource.semsitter.wire.Fact;
import org.sonarsource.semsitter.wire.FactValue;
import org.sonarsource.semsitter.wire.Prop;
import org.sonarsource.semsitter.wire.TypeRef;

/** Stateless readers of the facts and member ids served by SemSitter. */
final class SemaFacts {

  static final String ARRAY_SUFFIX = "[]";
  static final String SCOPE_SEPARATOR = "::";
  static final String CONSTRUCTOR_NAME = "<init>";
  static final String NULL_TYPE_NAME = "<nulltype>";
  static final String UNKNOWN_TYPE_NAME = "!Unknown!";
  static final String OBJECT_TYPE = "java.lang.Object";
  private static final Pattern DESCRIPTOR_RESULT = Pattern.compile("\\[*(?:[VZBCSIJFD]|L[^;()]+;)");
  private static final Map<String, String> PRIMITIVE_DESCRIPTORS = Map.of("B", "byte", "C", "char", "D", "double", "F", "float", "I", "int", "J", "long", "S", "short",
    "Z", "boolean");
  static final String INSTANCE_TERM = "java::{instance}(";
  static final String ARRAY_TERM = "java::{array}(";
  static final String DEPRECATED_ANNOTATION = "java.lang.Deprecated";

  private SemaFacts() {
  }

  /** The name a member symbol created from {@code id} gets, or null when the id names no member. */
  @Nullable
  static String memberName(String id) {
    MemberId parsed = parseMember(id);
    return parsed == null ? null : parsed.name();
  }

  /** The declared type a document gives a symbol, or null when it gives none. */
  @Nullable
  static TypeRef typeFact(org.sonarsource.semsitter.wire.Symbol symbol) {
    FactValue value = symbol.getFactsMap().get("type");
    return value != null && value.hasType() ? value.getType() : null;
  }

  static void addTypeName(Set<String> names, @Nullable String id) {
    if (id == null || id.isEmpty()) {
      return;
    }
    int hash = id.indexOf('#');
    String owner = hash < 0 ? id : id.substring(0, hash);
    if (owner.indexOf('%') >= 0 || owner.indexOf('(') >= 0 || (hash < 0 && isTypeParameterId(owner))) {
      return;
    }
    String erased = erase(owner);
    if (!erased.isEmpty() && !JSema.PRIMITIVES.contains(erased) && erased.indexOf(' ') < 0) {
      names.add(erased);
    }
  }

  static void collectFactNames(Set<String> names, TypeRef type) {
    addTypeName(names, type.getId());
    for (TypeRef argument : type.getArgumentsList()) {
      collectFactNames(names, argument);
    }
    if (type.hasElement()) {
      collectFactNames(names, type.getElement());
    }
  }

  static boolean isWellKnown(String fqn) {
    return OBJECT_TYPE.equals(fqn) || "java.lang.Cloneable".equals(fqn) || "java.io.Serializable".equals(fqn);
  }

  /** Whether {@code fqn} is a plain class name rather than a primitive, type parameter, array or synthetic scope name. */
  static boolean isPlainTypeName(String fqn) {
    return !JSema.PRIMITIVES.contains(fqn) && fqn.indexOf('<') < 0 && !fqn.endsWith(ARRAY_SUFFIX) && !fqn.contains(SCOPE_SEPARATOR);
  }

  /** The graph fact a {@code types} answer gives a project member, in the shape a document gives it. */
  static Fact fact(JsonObject json) {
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

  static String parameterKey(String methodId, int index) {
    return methodId + "@param" + index;
  }

  /** A constant spelled as text, as the boxed value of the field's primitive type. */
  static Object constantOf(@Nullable Type type, String text) {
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

  static boolean isTypeFact(Fact fact) {
    String kind = fact.getKind();
    return "class".equals(kind) || "interface".equals(kind) || "enum".equals(kind) || JSema.RECORD.equals(kind)
      || "annotation".equals(kind) || "exception".equals(kind);
  }

  static void applyMemberFlags(JSymbol symbol, JsonObject member) {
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

  static List<String> parents(JsonObject info) {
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
  static MemberId parseMember(String id) {
    int hash = id.indexOf('#');
    if (hash < 0) {
      return null;
    }
    String owner = id.substring(0, hash);
    String rest = id.substring(hash + 1);
    MemberId described = parseDescriptorMember(owner, rest);
    if (described != null) {
      return described;
    }
    int paren = rest.endsWith(")") ? rest.lastIndexOf('(') : -1;
    if (paren < 0) {
      return new MemberId(owner, rest, null, false, -1, List.of());
    }
    String name = rest.substring(0, paren);
    String params = rest.substring(paren + 1, rest.length() - 1);
    boolean arityOnly = !params.isEmpty() && params.chars().allMatch(Character::isDigit);
    List<String> paramList = splitParams(params);
    int arity = arityOnly ? Integer.parseInt(params) : paramList.size();
    return new MemberId(owner, name, params, arityOnly, arity, paramList);
  }

  /** A member spelled with its JVM descriptor, {@code name(Ljava/lang/String;I)V}, read as its name and parameter type names. */
  @Nullable
  private static MemberId parseDescriptorMember(String owner, String rest) {
    int open = rest.indexOf('(');
    int close = rest.lastIndexOf(')');
    if (open <= 0 || close < open || close == rest.length() - 1 || !DESCRIPTOR_RESULT.matcher(rest.substring(close + 1)).matches()) {
      return null;
    }
    String descriptor = rest.substring(open, close + 1);
    List<String> names = new ArrayList<>();
    int index = 1;
    while (index < descriptor.length() - 1) {
      int start = index;
      while (descriptor.charAt(index) == '[') {
        index++;
      }
      index = descriptor.charAt(index) == 'L' ? (descriptor.indexOf(';', index) + 1) : (index + 1);
      if (index <= start || index > descriptor.length() - 1) {
        return null;
      }
      names.add(descriptorName(descriptor.substring(start, index)));
    }
    return new MemberId(owner, rest.substring(0, open), String.join(",", names), false, names.size(), names);
  }

  private static String descriptorName(String descriptor) {
    int dimensions = 0;
    while (descriptor.charAt(dimensions) == '[') {
      dimensions++;
    }
    String element = descriptor.substring(dimensions);
    String name = element.startsWith("L") ? element.substring(1, element.length() - 1).replace('/', '.') : PRIMITIVE_DESCRIPTORS.getOrDefault(element, element);
    return name + ARRAY_SUFFIX.repeat(dimensions);
  }

  /**
   * The id without the type parameter names of its types ({@code Owner<T>#m<E>(List<E>)} is {@code Owner#m<E>(List)}).
   * The head of a method and the {@code ::<T>} of a type parameter item are kept.
   */
  static String erase(String id) {
    if (id.startsWith(INSTANCE_TERM) && id.endsWith(")")) {
      return erase(operands(id.substring(INSTANCE_TERM.length(), id.length() - 1)).get(0));
    }
    if (id.indexOf('<') < 0) {
      return id;
    }
    StringBuilder out = new StringBuilder(id.length());
    boolean headAllowed = false;
    int i = 0;
    while (i < id.length()) {
      char current = id.charAt(i);
      if (current == '#') {
        headAllowed = true;
      } else if (current == '(') {
        headAllowed = false;
      }
      boolean kept = current != '<' || headAllowed || (i >= 2 && id.startsWith("::", i - 2));
      if (kept) {
        out.append(current);
        i++;
      } else {
        i = closingAngle(id, i) + 1;
      }
    }
    return out.toString();
  }

  private static int closingAngle(String id, int open) {
    int depth = 0;
    for (int i = open; i < id.length(); i++) {
      char current = id.charAt(i);
      if (current == '<') {
        depth++;
      } else if (current == '>' && id.charAt(i - 1) != '-') {
        depth--;
        if (depth == 0) {
          return i;
        }
      }
    }
    return id.length() - 1;
  }

  /** The operands of a type term body, split on the semicolons outside brackets. */
  static List<String> operands(String body) {
    List<String> parts = new ArrayList<>();
    int depth = 0;
    int start = 0;
    for (int i = 0; i < body.length(); i++) {
      char current = body.charAt(i);
      if (current == '<' || current == '(' || current == '{') {
        depth++;
      } else if ((current == '>' && (i == 0 || body.charAt(i - 1) != '-')) || current == ')' || current == '}') {
        depth--;
      } else if (current == ';' && depth == 0) {
        parts.add(body.substring(start, i));
        start = i + 1;
      }
    }
    parts.add(body.substring(start));
    return parts;
  }

  /** Whether the id is a type parameter item, {@code <owner>::<T>}. */
  static boolean isTypeParameterId(String id) {
    return id.endsWith(">") && id.lastIndexOf("::<") > 0;
  }

  static String simpleName(String id) {
    String fqn = erase(id);
    int boundary = Math.max(fqn.lastIndexOf('.'), fqn.lastIndexOf('$'));
    String name = boundary < 0 ? fqn : fqn.substring(boundary + 1);
    return isAnonymousName(name) ? "" : name;
  }

  /** An anonymous class is named by its ordinal, which a source name never is. */
  static boolean isAnonymousName(String name) {
    return !name.isEmpty() && name.chars().allMatch(Character::isDigit);
  }

  static String packageName(String fqn) {
    String top = fqn;
    int nested = top.indexOf('$');
    if (nested >= 0) {
      top = top.substring(0, nested);
    }
    int dot = top.lastIndexOf('.');
    return dot < 0 ? "" : top.substring(0, dot);
  }

  @Nullable
  static String text(@Nullable JsonObject object, String key) {
    JsonElement element = object == null ? null : object.get(key);
    return element != null && element.isJsonPrimitive() ? element.getAsString() : null;
  }

  @Nullable
  static String text(String value) {
    return value.isEmpty() ? null : value;
  }

  /** The values of the last property named {@code name}, as a later key of a JSON object replaces an earlier one. */
  static List<String> prop(Fact fact, String name) {
    List<String> values = List.of();
    for (Prop prop : fact.getPropsList()) {
      if (name.equals(prop.getName())) {
        values = prop.getValuesList();
      }
    }
    return values;
  }

  static boolean truth(JsonObject object, String key) {
    return object.has(key) && object.get(key).isJsonPrimitive() && object.get(key).getAsBoolean();
  }

  static List<String> strings(JsonObject object, String key) {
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

  static List<String> flat(JsonObject object, String key) {
    return flat(strings(object, key));
  }

  static List<String> flat(List<String> strings) {
    List<String> values = new ArrayList<>();
    for (String value : strings) {
      for (String part : splitOutsideBrackets(value)) {
        if (!part.isBlank()) {
          values.add(part.trim());
        }
      }
    }
    return values;
  }

  /** The comma separated parts of {@code value}, apart from the commas inside the type arguments or parameters of an id. */
  private static List<String> splitOutsideBrackets(String value) {
    List<String> parts = new ArrayList<>();
    int depth = 0;
    int start = 0;
    for (int i = 0; i < value.length(); i++) {
      char current = value.charAt(i);
      if (current == '<' || current == '(' || current == '{') {
        depth++;
      } else if ((current == '>' && (i == 0 || value.charAt(i - 1) != '-')) || current == ')' || current == '}') {
        depth--;
      } else if (current == ',' && depth == 0) {
        parts.add(value.substring(start, i));
        start = i + 1;
      }
    }
    parts.add(value.substring(start));
    return parts;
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
      if (current == '<') {
        depth++;
      } else if (current == '>') {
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
