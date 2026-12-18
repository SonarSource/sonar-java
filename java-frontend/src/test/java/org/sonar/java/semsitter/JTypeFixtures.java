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
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sonarsource.scanner.engine.sensor.test.fixtures.TestInputFileBuilder;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.java.model.JParser;
import org.sonar.java.model.JParseResult;
import org.sonar.java.model.JavaVersionImpl;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonarsource.semsitter.wire.Document;

/**
 * A semantic model holding JDK types queried from the pinned SemSitter server, plus types written as JSON by a test,
 * with shortcuts to build types and find library methods.
 */
public final class JTypeFixtures {

  private static final Set<String> JDK_TYPES = Set.of(
    "java.lang.Object",
    "java.lang.String",
    "java.lang.CharSequence",
    "java.lang.Comparable",
    "java.lang.Number",
    "java.lang.Integer",
    "java.lang.Long",
    "java.lang.Double",
    "java.lang.Float",
    "java.lang.Short",
    "java.lang.Byte",
    "java.lang.Boolean",
    "java.lang.Character",
    "java.lang.Enum",
    "java.lang.Throwable",
    "java.lang.Exception",
    "java.lang.RuntimeException",
    "java.lang.IllegalArgumentException",
    "java.lang.IllegalStateException",
    "java.lang.Error",
    "java.lang.Iterable",
    "java.lang.Cloneable",
    "java.lang.Record",
    "java.lang.Class",
    "java.lang.annotation.Annotation",
    "java.io.Serializable",
    "java.io.IOException",
    "java.util.Arrays",
    "java.util.Collection",
    "java.util.Collections",
    "java.util.Objects",
    "java.util.List",
    "java.util.ArrayList",
    "java.util.LinkedList",
    "java.util.Set",
    "java.util.HashSet",
    "java.util.Map",
    "java.util.HashMap",
    "java.util.Optional",
    "java.util.Iterator",
    "java.util.Comparator",
    "java.util.function.Function",
    "java.util.function.BiFunction",
    "java.util.function.Supplier",
    "java.util.function.Consumer",
    "java.util.function.BiConsumer",
    "java.util.function.Predicate",
    "java.util.function.UnaryOperator",
    "java.util.stream.Stream",
    "java.util.stream.Collectors"
  );

  private static JsonObject jdk;

  final JSema sema;

  JTypeFixtures(String... types) {
    sema = new JSema();
    sema.loadTypes(names -> new JsonObject());
    sema.ingestTypes(loadJdk().deepCopy());
    for (String json : types) {
      sema.ingestTypes(json(json));
    }
  }

  public static JParseResult parseWithEcj(Path baseDir, String name, String source) {
    try {
      Path file = baseDir.resolve(name + ".java");
      if (file.getParent() != null) {
        Files.createDirectories(file.getParent());
      }
      Files.writeString(file, source);
      InputFile inputFile = new TestInputFileBuilder("module", name + ".java")
        .setModuleBaseDir(baseDir)
        .setCharset(StandardCharsets.UTF_8)
        .setLanguage("java")
        .setContents(source)
        .build();
      return JParseResult.success(JParser.parse(inputFile, List.of(), new JavaVersionImpl()));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static JsonObject json(String json) {
    return JsonParser.parseString(json).getAsJsonObject();
  }

  /**
   * The type information of a classpath class {@code name}, as {@code {"name": {...}}}: a public class extending
   * {@code Object} with no type parameters, unless {@code fields} (the inside of a JSON object) says otherwise.
   */
  static String library(String name, String fields, String... members) {
    JsonObject info = json("""
      {"origin": "classpath", "kind": "class", "modifiers": ["public"], "super": "java.lang.Object", "superType": {"id": "java.lang.Object", "args": []},
       "interfaces": [], "interfaceTypes": [], "typeParameters": 0, "typeVars": [], "typeVarBounds": []}
      """);
    json("{" + fields + "}").entrySet().forEach(entry -> info.add(entry.getKey(), entry.getValue()));
    JsonArray array = new JsonArray();
    Arrays.stream(members).map(JTypeFixtures::json).forEach(array::add);
    info.add("members", array);
    JsonObject type = new JsonObject();
    type.add(name, info);
    return type.toString();
  }

  /** A public instance method of a library class, with no parameters nor type variables unless {@code fields} says otherwise. */
  static String member(String name, String descriptor, String fields) {
    JsonObject member = json("""
      {"k": "m", "vis": "public", "abstract": false, "final": false, "static": false, "synchronized": false, "varargs": false, "retSelf": false,
       "throws": [], "paramTypes": [], "paramVars": [], "typeVars": []}
      """);
    member.addProperty("name", name);
    member.addProperty("desc", descriptor);
    json("{" + fields + "}").entrySet().forEach(entry -> member.add(entry.getKey(), entry.getValue()));
    return member.toString();
  }

  /** The raw type {@code fqn}, or its parameterization with {@code arguments}. */
  JType type(String fqn, JType... arguments) {
    return arguments.length == 0 ? (JType) sema.getClassType(fqn) : JType.named(sema, fqn, List.of(arguments));
  }

  /** The type a symbol fact such as {@code {"id": "java.util.List", "args": [...]}} describes. */
  JType fact(String json) {
    return sema.factTypes().typeFromFact(json(json));
  }

  JType string() {
    return type("java.lang.String");
  }

  JType object() {
    return type("java.lang.Object");
  }

  JType integer() {
    return type("java.lang.Integer");
  }

  JType primitive(String name) {
    return sema.primitiveType(name);
  }

  JType extending(JType bound) {
    return JType.wildcard(sema, bound);
  }

  JType capture(JType bound) {
    return JType.capture(sema, bound);
  }

  /** The method {@code name} of {@code owner} whose parameters erase to {@code parameters}. */
  JMethodSymbol method(String owner, String name, String... parameters) {
    for (Symbol member : sema.getClassType(owner).symbol().lookupSymbols(name)) {
      List<String> erased = ((Symbol.MethodSymbol) member).parameterTypes().stream().map(Type::erasure).map(Type::fullyQualifiedName).toList();
      if (member instanceof JMethodSymbol method && erased.equals(Arrays.asList(parameters))) {
        return method;
      }
    }
    throw new IllegalArgumentException(owner + "#" + name + Arrays.toString(parameters));
  }

  public record ServerDocument(Document document, Function<Set<String>, JsonObject> types) {
  }

  public static ServerDocument parseWithServer(String relativePath, String source, int javaVersion) {
    try {
      Path tempDir = Files.createTempDirectory("semsitter-converter-test");
      Path file = tempDir.resolve(relativePath);
      if (file.getParent() != null) {
        Files.createDirectories(file.getParent());
      }
      Files.writeString(file, source);
      try (SemSitterClient client = SemSitterClient.start(SemSitterTestServer.executableOrSkip(), tempDir)) {
        client.setSettings(SemSitterSettings.of(new JavaVersionImpl(javaVersion), List.of(), Path.of(System.getProperty("java.home"))));
        client.fullGen(List.of(relativePath));
        Document doc = client.getFile(relativePath, 0);
        JsonObject allTypes = new JsonObject();
        SessionTypes session = new SessionTypes(names -> {
          try {
            String raw = new String(client.getTypes(names), StandardCharsets.UTF_8);
            return JsonParser.parseString(raw).getAsJsonObject();
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        });
        JSema probe = new JSema();
        probe.ingestDocument(doc);
        probe.loadTypes(names -> {
          JsonObject loaded = session.get(names);
          loaded.entrySet().forEach(entry -> allTypes.add(entry.getKey(), entry.getValue()));
          return loaded;
        });
        // Also merge core JDK types so mutated documents referencing JDK types have them available.
        loadJdk().entrySet().forEach(entry -> {
          if (!allTypes.has(entry.getKey())) {
            allTypes.add(entry.getKey(), entry.getValue());
          }
        });
        SessionTypes offline = new SessionTypes(names -> {
          JsonObject answer = new JsonObject();
          names.stream().filter(allTypes::has).forEach(name -> answer.add(name, allTypes.get(name)));
          return answer;
        });
        return new ServerDocument(doc, offline::get);
      } finally {
        try (var paths = Files.walk(tempDir)) {
          paths.sorted(Comparator.reverseOrder()).forEach(path -> {
            try {
              Files.deleteIfExists(path);
            } catch (IOException ignored) {
              // best-effort temp cleanup
            }
          });
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static JsonObject loadJdk() {
    if (jdk != null) {
      return jdk;
    }
    try {
      Path tempDir = Files.createTempDirectory("semsitter-jdk-fixtures");
      try (SemSitterClient client = SemSitterClient.start(SemSitterTestServer.executableOrSkip(), tempDir)) {
        client.setSettings(SemSitterSettings.of(new JavaVersionImpl(17), List.of(), Path.of(System.getProperty("java.home"))));
        client.fullGen(List.of());
        String raw = new String(client.getTypes(JDK_TYPES), StandardCharsets.UTF_8);
        jdk = JsonParser.parseString(raw).getAsJsonObject();
        return jdk;
      } finally {
        Files.deleteIfExists(tempDir);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
