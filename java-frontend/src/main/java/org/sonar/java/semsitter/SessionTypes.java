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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;

/**
 * The type declarations a server session answered so far. The server sends a declaration once per session, while each
 * file is translated against its own semantic model, so a declaration sent for one file is kept to be given again to
 * the next files that name it.
 */
final class SessionTypes {

  private static final String[] SUPERTYPE_KEYS = {"super", "interfaces"};

  private final Function<Set<String>, JsonObject> server;
  private final Map<String, JsonObject> declarations = new HashMap<>();
  private final Set<String> undeclared = new HashSet<>();

  SessionTypes(Function<Set<String>, JsonObject> server) {
    this.server = server;
  }

  /**
   * The declarations of {@code names} and of their supertypes. Only the names never asked before go to the server; a
   * name it does not declare is not asked again.
   */
  JsonObject get(Set<String> names) {
    Set<String> missing = new LinkedHashSet<>();
    for (String name : names) {
      String erased = erase(name);
      if (!declarations.containsKey(erased) && !undeclared.contains(erased)) {
        missing.add(erased);
      }
    }
    if (!missing.isEmpty()) {
      for (Map.Entry<String, JsonElement> entry : server.apply(missing).entrySet()) {
        declarations.put(erase(entry.getKey()), entry.getValue().getAsJsonObject());
      }
      missing.stream().filter(name -> !declarations.containsKey(name)).forEach(undeclared::add);
    }
    JsonObject found = new JsonObject();
    Deque<String> queue = new ArrayDeque<>();
    names.forEach(name -> queue.add(erase(name)));
    while (!queue.isEmpty()) {
      String name = queue.poll();
      JsonObject declaration = declarations.get(name);
      if (declaration == null || found.has(name)) {
        continue;
      }
      found.add(name, declaration);
      for (String key : SUPERTYPE_KEYS) {
        supertypes(declaration.get(key)).forEach(supertype -> queue.add(erase(supertype)));
      }
    }
    return found;
  }

  private static List<String> supertypes(@Nullable JsonElement value) {
    List<String> names = new ArrayList<>();
    if (value == null || value.isJsonNull()) {
      return names;
    }
    if (value.isJsonArray()) {
      value.getAsJsonArray().forEach(element -> {
        if (element.isJsonPrimitive()) {
          names.add(element.getAsString());
        }
      });
    } else if (value.isJsonPrimitive()) {
      names.add(value.getAsString());
    }
    return names;
  }

  /** The name without the generic arity ({@code `1}) or type-parameter head ({@code <T>}) SemSitter ids may carry. */
  static String erase(String name) {
    if (name.indexOf('`') < 0 && name.indexOf('<') < 0) {
      return name;
    }
    StringBuilder out = new StringBuilder(name.length());
    int i = 0;
    while (i < name.length()) {
      char current = name.charAt(i);
      if (current == '`') {
        i++;
        while (i < name.length() && Character.isDigit(name.charAt(i))) {
          i++;
        }
      } else if (current == '<' && !isSpecialAngleToken(name, i)) {
        i = skipAngleGroup(name, i);
      } else {
        out.append(current);
        i++;
      }
    }
    return out.toString();
  }

  private static boolean isSpecialAngleToken(String text, int start) {
    return (start >= 2 && text.charAt(start - 1) == ':' && text.charAt(start - 2) == ':')
      || text.startsWith("<init>", start)
      || text.startsWith("<clinit>", start)
      || text.startsWith("<module>", start);
  }

  private static int skipAngleGroup(String text, int start) {
    int depth = 1;
    int i = start + 1;
    while (i < text.length() && depth > 0) {
      char c = text.charAt(i);
      if (c == '<') {
        depth++;
      } else if (c == '>') {
        depth--;
      }
      i++;
    }
    return i;
  }
}
