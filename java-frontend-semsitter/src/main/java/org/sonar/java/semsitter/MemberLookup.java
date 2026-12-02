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
import java.util.Set;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;

import static org.sonar.java.semsitter.SemaFacts.erase;
import static org.sonar.java.semsitter.SemaFacts.parents;
import static org.sonar.java.semsitter.SemaFacts.text;

/** Finds declared methods and fields by name and arguments. */
final class MemberLookup {

  private final JSema sema;
  private final Map<String, Map<String, List<JsonObject>>> membersByTypeName = new HashMap<>();

  MemberLookup(JSema sema) {
    this.sema = sema;
  }

  void invalidate(String typeKey) {
    membersByTypeName.remove(typeKey);
  }

  List<JsonObject> membersNamed(String ownerFqn, String name) {
    String key = sema.sourceName(ownerFqn);
    JsonObject info = sema.typeInfos.get(key);
    if (info == null) {
      return List.of();
    }
    return membersByTypeName.computeIfAbsent(key, k -> indexMembers(info)).getOrDefault(name, List.of());
  }

  @Nullable
  Symbol.VariableSymbol enumConstant(@Nullable String typeName, @Nullable String constName) {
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
    sema.symbols.put(id, created);
    return created;
  }

  /** The type, among {@code ownerFqn} and its supertypes, whose members include {@code member}, or null when none does. */
  @Nullable
  String declaringType(String ownerFqn, JsonObject member, Set<String> seen) {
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
  JsonObject findMember(String ownerFqn, MemberId parsed, Set<String> seen, Match match) {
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

  enum Match {
    TYPED, ARITY, VARARGS
  }
}
