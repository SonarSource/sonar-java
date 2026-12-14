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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Sema;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonarsource.semsitter.wire.Document;
import org.sonarsource.semsitter.wire.Fact;
import org.sonarsource.semsitter.wire.FactEntry;
import org.sonarsource.semsitter.wire.TypeRef;

import static org.sonar.java.semsitter.SemaFacts.addTypeName;
import static org.sonar.java.semsitter.SemaFacts.collectFactNames;
import static org.sonar.java.semsitter.SemaFacts.erase;
import static org.sonar.java.semsitter.SemaFacts.isWellKnown;
import static org.sonar.java.semsitter.SemaFacts.packageName;
import static org.sonar.java.semsitter.SemaFacts.simpleName;
import static org.sonar.java.semsitter.SemaFacts.text;
import static org.sonar.java.semsitter.SemaFacts.typeFact;

/**
 * Semantic model of one translated file. Symbols are created from the SemSitter dump and from the
 * {@code types} response (project graph, classpath declarations including the JDK image, embedded JDK table).
 */
final class JSema implements Sema {

  static final String ANNOTATIONS = "annotations";
  static final String EXTENDS = "extends";
  static final String WILDCARD = "wildcard";
  static final String MEMBERS = "members";
  static final String STATIC = "static";
  static final String ABSTRACT = "abstract";
  static final String RECORD = "record";
  static final String ARRAY = "array";
  static final Set<String> PRIMITIVES = Set.of("byte", "short", "int", "long", "char", "float", "double", "boolean", "void");
  final Map<String, Fact> facts = new HashMap<>();
  final Map<String, org.sonarsource.semsitter.wire.Symbol> dumpSymbols = new LinkedHashMap<>();
  final Map<String, JsonObject> typeInfos = new HashMap<>();
  final DeclaredMembers declaredMembers = new DeclaredMembers();
  final Map<String, JSymbol> symbols = new HashMap<>();
  final Map<String, JTypeSymbol> typesByName = new HashMap<>();
  final Map<String, Tree> declarations = new HashMap<>();
  final Map<String, List<IdentifierTree>> usages = new HashMap<>();
  Function<Set<String>, JsonObject> typeLoader = names -> new JsonObject();
  final JSymbol unknownSymbol = new JVariableSymbol(this, null, "", "local");

  /**
   * Types of the built-in library and JDK tables, which are not on the analyzed classpath: off by default, so that they stay
   * unresolved as they do for ECJ.
   */
  private static final boolean FRAMEWORK_TYPES = Boolean.parseBoolean(System.getProperty("sonar.java.semsitter.frameworkTypes", "false"));

  private static final MemberId NOT_A_MEMBER = new MemberId("", "", null, false, -1, List.of());

  private record SubtypeKey(JType sub, JType sup) {
  }

  enum PackagePresence {
    PRESENT, ABSENT, UNKNOWN;

    static PackagePresence of(@Nullable Boolean present) {
      if (present == null) {
        return UNKNOWN;
      }
      return present ? PRESENT : ABSENT;
    }
  }

  private static final class Caches {
    private final Map<String, JType> rawTypes = new HashMap<>();
    private final Map<JType, JType> parameterizedTypes = new HashMap<>();
    private final BinaryNames binaryNames = new BinaryNames();
    private final Set<String> requestedTypes = new HashSet<>();
    private final Set<JProblem> undefinedTypes = new HashSet<>();
    private final Map<SubtypeKey, Boolean> subtypeCache = new HashMap<>();
    private final Map<String, MemberId> parsedMemberIds = new HashMap<>();
    private Function<String, PackagePresence> packageLoader = name -> PackagePresence.UNKNOWN;
    private int typeRevision;
    private boolean noLibraries;
    private int release;
    private boolean typesLoaded;
    @Nullable
    private Boolean jdkOnClasspath;
  }

  private final Caches caches = new Caches();
  private final SemaAnnotations annotationFacts = new SemaAnnotations(this);
  private final Substitution substitution = new Substitution(this);
  private final Inference inference = new Inference(this);
  private final FunctionalInference functionalInference = new FunctionalInference(this);
  private final LibraryMembers libraryMembers = new LibraryMembers(this);
  private final MemberFactory memberFactory = new MemberFactory(this);
  private final MemberLookup lookup = new MemberLookup(this);
  private final FactTypes factTypes = new FactTypes(this);

  JSema() {
    unknownSymbol.unknown(true);
  }

  SemaAnnotations annotationFacts() {
    return annotationFacts;
  }

  Substitution substitution() {
    return substitution;
  }

  Inference inference() {
    return inference;
  }

  FunctionalInference functionalInference() {
    return functionalInference;
  }

  LibraryMembers libraryMembers() {
    return libraryMembers;
  }

  MemberFactory memberFactory() {
    return memberFactory;
  }

  MemberLookup lookup() {
    return lookup;
  }

  OverloadRanking overloads() {
    return lookup.overloads();
  }

  FactTypes factTypes() {
    return factTypes;
  }

  JType interned(JType type) {
    return caches.parameterizedTypes.computeIfAbsent(type, key -> key);
  }

  int typeRevision() {
    return caches.typeRevision;
  }

  boolean typesLoaded() {
    return caches.typesLoaded;
  }

  void invalidateTypeCaches() {
    caches.typeRevision++;
    caches.subtypeCache.clear();
    lookup.invalidateFunctionalMethods();
  }

  boolean isSubtype(JType sub, Type sup) {
    if (!(sup instanceof JType target) || sub.kind == JType.Kind.CAPTURE || target.kind == JType.Kind.CAPTURE
      || sub.kind == JType.Kind.TYPEVAR || target.kind == JType.Kind.TYPEVAR) {
      return Subtyping.isSubtype(sub, sup, new HashSet<>());
    }
    SubtypeKey key = new SubtypeKey(sub, target);
    Boolean cached = caches.subtypeCache.get(key);
    if (cached != null) {
      return cached;
    }
    boolean result = Subtyping.isSubtype(sub, target, new HashSet<>());
    caches.subtypeCache.put(key, result);
    return result;
  }

  @Nullable
  MemberId parseMember(String id) {
    MemberId cached = caches.parsedMemberIds.computeIfAbsent(id, key -> {
      MemberId parsed = SemaFacts.parseMember(key);
      return parsed == null ? NOT_A_MEMBER : parsed;
    });
    return cached == NOT_A_MEMBER ? null : cached;
  }

  @Nullable
  String memberName(String id) {
    MemberId parsed = parseMember(id);
    return parsed == null ? null : parsed.name();
  }

  /**
   * Reads the symbols and graph facts of one CST document. Type declarations already known by
   * erased name are reused, so a later {@link #ingestTypes} call fills them in instead of
   * creating a second symbol.
   */
  void ingestDocument(Document document) {
    for (FactEntry entry : document.getFactsList()) {
      facts.put(entry.getKey(), entry.getValue());
    }
    for (org.sonarsource.semsitter.wire.Symbol element : document.getSymbolsList()) {
      String id = element.getId();
      if (!id.isEmpty()) {
        dumpSymbols.put(id, element);
        if ("type".equals(element.getKind()) && !SemaFacts.isTypeParameterId(id)) {
          caches.binaryNames.binaryName(erase(id));
        }
      }
    }
    for (String id : dumpSymbols.keySet()) {
      libraryMembers().createDumpSymbol(id);
    }
    for (String id : new ArrayList<>(dumpSymbols.keySet())) {
      libraryMembers().linkDumpSymbol(id);
    }
  }

  String sourceName(String fqn) {
    return caches.binaryNames.sourceName(fqn);
  }

  /** Whether the document of this file declares the symbol {@code id}. */
  boolean inDocument(String id) {
    return dumpSymbols.containsKey(id);
  }

  /** Asks whether a package is declared. */
  void loadPackages(Function<String, PackagePresence> loader) {
    caches.packageLoader = loader;
  }

  /**
   * Loads the declarations of every type the document references, then keeps {@code loader} to
   * fetch the types reached later, like the return type of a library method.
   */
  void loadTypes(Function<Set<String>, JsonObject> loader) {
    typeLoader = names -> {
      JsonObject answer = loader.apply(names);
      return answer == null ? new JsonObject() : answer;
    };
    Set<String> names = referencedTypeNames();
    caches.requestedTypes.addAll(names);
    ingestTypes(typeLoader.apply(names));
    markUndeclared();
  }

  void ingestTypes(JsonObject types) {
    caches.typesLoaded = true;
    boolean changed = false;
    for (Map.Entry<String, JsonElement> entry : types.entrySet()) {
      JsonObject info = entry.getValue().getAsJsonObject();
      String origin = text(info, "origin");
      if (!FRAMEWORK_TYPES && ("framework-db".equals(origin) || ("jdk".equals(origin) && jdkOnClasspath(types)))) {
        continue;
      }
      changed = true;
      typeInfos.put(entry.getKey(), info);
      lookup().invalidate(entry.getKey());
      libraryMembers().registerProjectMembers(info);
      libraryMembers().markDeprecatedMembers(entry.getKey(), info);
      JTypeSymbol symbol = typesByName.get(entry.getKey());
      if (symbol == null) {
        symbol = new JTypeSymbol(this, entry.getKey(), simpleName(entry.getKey()), false);
        symbol.owner(ownerOf(entry.getKey()));
        symbol.type(rawNamed(entry.getKey()));
        typesByName.put(entry.getKey(), symbol);
        symbols.putIfAbsent(entry.getKey(), symbol);
      }
      memberFactory().applyTypeInfo(symbol, info);
    }
    if (changed) {
      invalidateTypeCaches();
    }
  }

  Set<String> referencedTypeNames() {
    Set<String> names = new HashSet<>();
    for (String id : facts.keySet()) {
      addTypeName(names, id);
    }
    for (org.sonarsource.semsitter.wire.Symbol symbol : dumpSymbols.values()) {
      addTypeName(names, symbol.getId());
      TypeRef type = typeFact(symbol);
      if (type != null) {
        collectFactNames(names, type);
      }
    }
    return names;
  }

  void declare(String id, Tree tree) {
    declarations.put(id, tree);
    if (symbols.get(id) instanceof JTypeSymbol type) {
      type.invalidateMembers();
    }
  }

  void use(String id, IdentifierTree tree) {
    usages.computeIfAbsent(id, key -> new ArrayList<>()).add(tree);
  }

  /** Moves a recorded use of a method to another overload. */
  void moveUse(@Nullable String from, @Nullable String to, IdentifierTree use) {
    List<IdentifierTree> old = from == null ? null : usages.get(from);
    if (old != null) {
      old.remove(use);
    }
    if (to != null) {
      use(to, use);
    }
  }

  /** Sets the configured language level. */
  void release(int release) {
    caches.release = release;
  }

  /** The configured language level: {@code Integer.MAX_VALUE} when the project sets none, 0 before it is set. */
  int release() {
    return caches.release;
  }

  /** Without any library, a method of a type nothing declares is unknown instead of named after its written owner. */
  void noLibraries(boolean noLibraries) {
    caches.noLibraries = noLibraries;
  }

  boolean noLibraries() {
    return caches.noLibraries;
  }

  /**
   * Whether the JDK comes from a runtime image on the classpath. A type only the built-in JDK table knows, such as an API
   * newer than that image, is then missing, as it is for ECJ.
   */
  private boolean jdkOnClasspath(JsonObject batch) {
    if (caches.jdkOnClasspath == null) {
      JsonObject object = typeInfos.get(SemaFacts.OBJECT_TYPE);
      if (object == null && batch.get(SemaFacts.OBJECT_TYPE) instanceof JsonObject inBatch) {
        object = inBatch;
      }
      if (object == null && typeLoader.apply(Set.of(SemaFacts.OBJECT_TYPE)).get(SemaFacts.OBJECT_TYPE) instanceof JsonObject loaded) {
        object = loaded;
      }
      caches.jdkOnClasspath = object != null && "classpath".equals(text(object, "origin"));
    }
    return caches.jdkOnClasspath;
  }

  /** Whether a type no jar declares is answered from the built-in library table instead of staying unknown. */
  static boolean frameworkTypes() {
    return FRAMEWORK_TYPES;
  }

  Set<JProblem> undefinedTypes() {
    return caches.undefinedTypes;
  }

  @Override
  public Type getClassType(String fullyQualifiedName) {
    if (fullyQualifiedName == null || fullyQualifiedName.isBlank() || SemaFacts.UNKNOWN_TYPE_NAME.equals(fullyQualifiedName)) {
      return Type.UNKNOWN;
    }
    if (SemaFacts.NULL_TYPE_NAME.equals(fullyQualifiedName)) {
      return JType.nullType(this);
    }
    if (fullyQualifiedName.endsWith(SemaFacts.ARRAY_SUFFIX)) {
      JType element = asJType(getClassType(fullyQualifiedName.substring(0, fullyQualifiedName.length() - SemaFacts.ARRAY_SUFFIX.length())));
      return memberFactory().arraySymbol(element).type();
    }
    if (PRIMITIVES.contains(fullyQualifiedName)) {
      return primitiveType(fullyQualifiedName);
    }
    typeSymbol(fullyQualifiedName);
    return rawNamed(fullyQualifiedName);
  }

  JSymbol resolve(@Nullable String id) {
    if (id == null || id.isEmpty()) {
      return unknownSymbol;
    }
    JSymbol found = symbols.get(id);
    if (found != null) {
      return found;
    }
    if (dumpSymbols.containsKey(id)) {
      libraryMembers().createDumpSymbol(id);
      libraryMembers().linkDumpSymbol(id);
      return symbols.getOrDefault(id, unknownSymbol);
    }
    if (id.indexOf('#') >= 0) {
      return memberFactory().createMember(id);
    }
    if (SemaFacts.isTypeParameterId(id)) {
      return memberFactory().typeParameter(id);
    }
    return typeSymbol(erase(id));
  }

  /** The type a member type ({@code a.Outer$Inner}) belongs to, as ECJ owns it; the package of a top-level or anonymous type. */
  private Symbol ownerOf(String fqn) {
    int nested = fqn.lastIndexOf('$');
    if (nested > fqn.lastIndexOf('.') + 1 && nested < fqn.length() - 1 && !Character.isDigit(fqn.charAt(nested + 1))) {
      return typeSymbol(fqn.substring(0, nested));
    }
    return packageSymbol(packageName(fqn));
  }

  Symbol.TypeSymbol resolveTypeSymbol(@Nullable String id) {
    JSymbol symbol = resolve(id);
    return symbol instanceof Symbol.TypeSymbol typeSymbol ? typeSymbol : Symbol.TypeSymbol.UNKNOWN_TYPE;
  }

  JTypeSymbol typeSymbol(String name) {
    String fqn = sourceName(name);
    JTypeSymbol found = typesByName.get(fqn);
    if (found != null) {
      return found;
    }
    JTypeSymbol created = new JTypeSymbol(this, fqn, simpleName(fqn), false);
    created.owner(ownerOf(fqn));
    created.type(rawNamed(fqn));
    typesByName.put(fqn, created);
    symbols.putIfAbsent(fqn, created);
    if (caches.typesLoaded && caches.requestedTypes.add(fqn)) {
      JsonObject loaded = typeLoader.apply(Set.of(fqn));
      if (loaded == null) {
        return created;
      }
      ingestTypes(loaded);
      if (typeInfos.containsKey(fqn)) {
        return created;
      }
    }
    if (caches.typesLoaded && !isWellKnown(fqn)) {
      created.unknown(true);
      caches.undefinedTypes.add(JProblem.undefinedType(fqn));
    }
    return created;
  }

  JType primitiveType(String name) {
    return caches.rawTypes.computeIfAbsent(name, key -> JType.primitive(this, key));
  }

  JType asJType(Type type) {
    return type instanceof JType jType ? jType : JType.unknown(this);
  }

  JType rawNamed(String fqn) {
    return caches.rawTypes.computeIfAbsent(sourceName(fqn), name -> JType.named(this, caches.binaryNames.binaryOf(name), List.of()));
  }

  /** Whether the project, the classpath or the JDK declares the type {@code fqn}. */
  boolean declaresType(String name) {
    String fqn = sourceName(name);
    if (!typeInfos.containsKey(fqn) && caches.typesLoaded && caches.requestedTypes.add(fqn)) {
      ingestTypes(typeLoader.apply(Set.of(fqn)));
    }
    return typeInfos.containsKey(fqn);
  }

  /** Whether a type of the package {@code name} is known, which is how a package shows itself. */
  boolean knowsPackage(String name) {
    PackagePresence declared = caches.typesLoaded ? caches.packageLoader.apply(name) : PackagePresence.UNKNOWN;
    if (declared != null && declared != PackagePresence.UNKNOWN) {
      return declared == PackagePresence.PRESENT;
    }
    String prefix = sourceName(name) + ".";
    return typeInfos.keySet().stream().anyMatch(type -> type.startsWith(prefix) && type.indexOf('.', prefix.length()) < 0);
  }

  Symbol packageSymbol(String name) {
    if (name == null || name.isEmpty()) {
      return Symbol.ROOT_PACKAGE;
    }
    String key = "pkg:" + name;
    JSymbol found = symbols.get(key);
    if (found != null) {
      return found;
    }
    JPackageSymbol pkg = new JPackageSymbol(this, name);
    symbols.put(key, pkg);
    pkg.owner(Symbol.ROOT_PACKAGE);
    return pkg;
  }

  /** A type some symbol names that no answer declares and the file does not declare is unknown, whenever its symbol was created. */
  private void markUndeclared() {
    Set<String> missing = new HashSet<>();
    for (Map.Entry<String, JTypeSymbol> entry : typesByName.entrySet()) {
      String fqn = entry.getKey();
      JTypeSymbol symbol = entry.getValue();
      if (!typeInfos.containsKey(fqn) && !isWellKnown(fqn) && !facts.containsKey(fqn) && !dumpSymbols.containsKey(fqn) && !symbol.isUnknown()
        && !symbol.isTypeParameter() && SemaFacts.isPlainTypeName(fqn)) {
        missing.add(fqn);
      }
    }
    Set<String> fresh = new HashSet<>(missing);
    fresh.removeIf(name -> !caches.requestedTypes.add(name));
    if (!fresh.isEmpty()) {
      ingestTypes(typeLoader.apply(fresh));
    }
    for (String fqn : missing) {
      if (!typeInfos.containsKey(fqn)) {
        typesByName.get(fqn).unknown(true);
        caches.undefinedTypes.add(JProblem.undefinedType(fqn));
      }
    }
  }
}
