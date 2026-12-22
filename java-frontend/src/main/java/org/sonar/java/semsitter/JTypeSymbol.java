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
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.CheckForNull;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;

public final class JTypeSymbol extends JSymbol implements Symbol.TypeSymbol {

  private static final String ENUM = "java.lang.Enum";
  private static final String OBJECT = "java.lang.Object";
  private final boolean typeParameter;
  private int typeParameterCount;
  private JType declaringType;

  @Nullable
  private String superName;

  private List<String> interfaceNames = List.of();

  @Nullable
  private JsonObject superTypeFact;

  private List<JsonObject> interfaceTypeFacts = List.of();
  private List<JsonObject> memberFacts = List.of();

  @Nullable
  private String elementFqn;

  private List<TypeTree> boundTrees = List.of();

  private static final class HierarchyCache {
    @Nullable
    private Type superClass;
    private int superClassRevision = -1;
    @Nullable
    private List<Type> interfaces;
    private int interfacesRevision = -1;
    @Nullable
    private Set<Type> superTypes;
    private int superTypesRevision = -1;
  }

  private static final class MemberIndex {
    @Nullable
    private Map<String, List<Symbol>> byName;
    @Nullable
    private Map<String, List<JsonObject>> factsByName;
    @Nullable
    private List<JsonObject> unindexedFacts;
    @Nullable
    private Map<String, List<Symbol>> resolvedByName;
  }

  private Collection<Symbol> members;
  private Collection<Symbol> parameterizedMembers;
  private int parameterizedMembersRevision;
  private final Map<Symbol, Symbol> memberViews = new IdentityHashMap<>();
  private int memberViewsRevision;
  private final MemberIndex memberIndex = new MemberIndex();

  @Nullable
  private Type declaredSuperClass;

  private List<Type> declaredInterfaces = List.of();

  @Nullable
  private JTypeSymbol generic;

  private final HierarchyCache hierarchy = new HierarchyCache();

  public JTypeSymbol(JSema sema, @Nullable String id, String name, boolean typeParameter) {
    super(sema, Kind.TYPE, id, name);
    this.typeParameter = typeParameter;
  }

  @Override
  public void unknown(boolean unknown) {
    if (isUnknown() != unknown) {
      super.unknown(unknown);
      sema.invalidateTypeCaches();
    }
  }

  /**
   * A view of this generic type symbol whose {@link #type()} is the given parameterization,
   * so that {@code type.symbol().type()} keeps the type arguments.
   */
  public JTypeSymbol parameterizedAs(JType parameterized) {
    JTypeSymbol view = new JTypeSymbol(sema, id, name(), typeParameter);
    view.copyStateFrom(this);
    view.type(parameterized);
    view.typeParameterCount = typeParameterCount;
    view.superName = superName;
    view.interfaceNames = interfaceNames;
    view.superTypeFact = superTypeFact;
    view.interfaceTypeFacts = interfaceTypeFacts;
    view.memberFacts = memberFacts;
    view.elementFqn = elementFqn;
    view.declaredSuperClass = declaredSuperClass;
    view.declaredInterfaces = declaredInterfaces;
    view.generic = this;
    return view;
  }

  public void declaredSupertypes(@Nullable Type superClass, List<Type> interfaces) {
    this.declaredSuperClass = superClass;
    this.declaredInterfaces = List.copyOf(interfaces);
    sema.invalidateTypeCaches();
  }

  public boolean isTypeParameter() {
    return typeParameter;
  }

  public void boundTrees(List<TypeTree> bounds) {
    this.boundTrees = List.copyOf(bounds);
    sema.invalidateTypeCaches();
  }

  /** The first declared bound of a type parameter, or {@code null} when it has none. */
  @Nullable
  public Type firstBound() {
    return boundTrees.isEmpty() ? null : boundTrees.get(0).symbolType();
  }

  /** Every declared bound of a type parameter. */
  public List<Type> bounds() {
    return boundTrees.stream().map(TypeTree::symbolType).toList();
  }

  /** The generic declaration of a raw use of this type: its type parameters as arguments, one instance per symbol. */
  public JType declaringType(JType raw) {
    if (declaringType == null) {
      List<JType> variables = new ArrayList<>();
      for (int i = 0; i < typeParameterCount; i++) {
        variables.add(JType.typeVar(sema, "T" + i, raw.fqn + "`" + typeParameterCount + "<T" + i + ">"));
      }
      declaringType = JType.named(sema, raw.fqn, variables);
    }
    return declaringType;
  }

  public int typeParameterCount() {
    return typeParameterCount;
  }

  public void typeParameterCount(int typeParameterCount) {
    this.typeParameterCount = typeParameterCount;
  }

  @Nullable
  public String superName() {
    return superName;
  }

  public void superName(@Nullable String superName) {
    this.superName = superName;
    sema.invalidateTypeCaches();
  }

  public void interfaceNames(List<String> interfaceNames) {
    this.interfaceNames = interfaceNames;
    sema.invalidateTypeCaches();
  }

  /** Supertypes with their type arguments, used when they name the same classes as the erased ones. */
  public void genericSupertypes(@Nullable JsonObject superType, List<JsonObject> interfaceTypes) {
    this.superTypeFact = superType;
    this.interfaceTypeFacts = interfaceTypes;
    sema.invalidateTypeCaches();
  }

  /** The parameterization an anonymous class takes from a diamond on its named supertype. */
  public void declaredSupertype(Type inferred) {
    if (inferred.symbol().isInterface()) {
      declaredInterfaces = List.of(inferred);
    } else {
      declaredSuperClass = inferred;
    }
    sema.invalidateTypeCaches();
  }

  public void memberFacts(List<JsonObject> memberFacts) {
    this.memberFacts = memberFacts;
    memberIndex.factsByName = null;
    memberIndex.unindexedFacts = null;
    invalidateMembers();
  }

  public void invalidateMembers() {
    this.members = null;
    memberIndex.byName = null;
    memberIndex.resolvedByName = null;
  }

  public void elementFqn(@Nullable String elementFqn) {
    this.elementFqn = elementFqn;
  }

  @CheckForNull
  @Override
  public Type superClass() {
    int revision = sema.typeRevision();
    if (hierarchy.superClassRevision == revision) {
      return hierarchy.superClass;
    }
    Type computed = computeSuperClass();
    if (computed != null && generic != null && type().isParameterized()) {
      computed = sema.substitution().instantiateSupertype(type(), computed);
    }
    hierarchy.superClass = computed;
    hierarchy.superClassRevision = sema.typeRevision();
    return computed;
  }

  @Override
  public List<Type> interfaces() {
    int revision = sema.typeRevision();
    if (hierarchy.interfaces != null && hierarchy.interfacesRevision == revision) {
      return hierarchy.interfaces;
    }
    List<Type> declared = ownInterfaces();
    List<Type> computed = (generic == null || !type().isParameterized())
      ? List.copyOf(declared)
      : declared.stream().map(iface -> sema.substitution().instantiateSupertype(type(), iface)).toList();
    hierarchy.interfaces = computed;
    hierarchy.interfacesRevision = sema.typeRevision();
    return computed;
  }

  @Override
  public Collection<Symbol> memberSymbols() {
    if (generic != null) {
      return parameterizedMembers();
    }
    if (members == null) {
      List<Symbol> resolved = new ArrayList<>();
      for (JsonObject member : memberFacts) {
        if (!isTypeParameterFact(member)) {
          resolved.add(sema.libraryMembers().memberFromTypeInfo(this, member));
        }
      }
      addImplicitConstructor(resolved);
      addImplicitEnumMethods(resolved);
      addDeclaredMembers(resolved);
      members = resolved;
    }
    return members;
  }

  /** The methods of the generic declaration as they read for this view's type arguments, as ECJ states the members of a parameterized type. */
  private Collection<Symbol> parameterizedMembers() {
    Collection<Symbol> declared = generic.memberSymbols();
    if (!type().isParameterized()) {
      return declared;
    }
    if (parameterizedMembers == null || parameterizedMembersRevision != sema.typeRevision()) {
      List<Symbol> viewed = new ArrayList<>(declared.size());
      boolean changed = false;
      for (Symbol member : declared) {
        Symbol view = viewOfMember(member);
        changed |= view != member;
        viewed.add(view);
      }
      parameterizedMembers = changed ? viewed : declared;
      parameterizedMembersRevision = sema.typeRevision();
    }
    return parameterizedMembers;
  }

  /** One view per member, so that a lookup by name and the list of all members hand out the same symbols. */
  private Symbol viewOfMember(Symbol member) {
    if (!(member instanceof JMethodSymbol method) || method.isStatic()) {
      return member;
    }
    if (memberViewsRevision != sema.typeRevision()) {
      memberViews.clear();
      memberViewsRevision = sema.typeRevision();
    }
    return memberViews.computeIfAbsent(member, key -> sema.substitution().memberView(method, this));
  }

  @Override
  public Collection<Symbol> lookupSymbols(String name) {
    return new HashSet<>(membersNamed(name));
  }

  /**
   * The members named {@code name}, in the order of {@link #memberSymbols()}. Of a type another file or a library declares,
   * only the members that may have that name are created, so a type with thousands of members costs a few per lookup.
   */
  public List<Symbol> membersNamed(String name) {
    if (generic != null) {
      List<Symbol> declared = generic.membersNamed(name);
      return type().isParameterized() ? declared.stream().map(this::viewOfMember).toList() : declared;
    }
    if (members != null || id == null || isDeclaredInDocument()) {
      if (memberIndex.byName == null) {
        memberIndex.byName = indexSymbolsByName(memberSymbols());
      }
      return memberIndex.byName.getOrDefault(name, List.of());
    }
    if (memberIndex.resolvedByName != null) {
      List<Symbol> cached = memberIndex.resolvedByName.get(name);
      if (cached != null) {
        return cached;
      }
    }
    List<Symbol> resolved = resolveMembersNamed(name);
    if (memberIndex.resolvedByName == null) {
      memberIndex.resolvedByName = new HashMap<>();
    }
    memberIndex.resolvedByName.put(name, resolved);
    return resolved;
  }

  /** True for a type the analyzed file declares, even before its declaration tree is attached. */
  public boolean isDeclaredInDocument() {
    return (id != null && sema.inDocument(id)) || declaration() != null;
  }

  @Nullable
  @Override
  public ClassTree declaration() {
    return super.declaration() instanceof ClassTree classTree ? classTree : null;
  }

  @Override
  public Set<Type> superTypes() {
    if (isUnknown()) {
      return Collections.emptySet();
    }
    int revision = sema.typeRevision();
    if (hierarchy.superTypes != null && hierarchy.superTypesRevision == revision) {
      return hierarchy.superTypes;
    }
    Set<Type> collected = new HashSet<>();
    collectSuperTypes(collected, new HashSet<>(), type());
    Set<Type> result = Collections.unmodifiableSet(collected);
    hierarchy.superTypes = result;
    hierarchy.superTypesRevision = sema.typeRevision();
    return result;
  }

  @Nullable
  @Override
  public TypeSymbol outermostClass() {
    Symbol current = this;
    Symbol result = this;
    while (!current.isPackageSymbol()) {
      result = current;
      current = current.owner();
    }
    return result instanceof TypeSymbol typeSymbol ? typeSymbol : this;
  }

  @Override
  public boolean isAnnotation() {
    return !isUnknown() && isAnnotationSymbol();
  }

  private boolean isEnumWithoutDeclaredSuper(boolean noSuper) {
    return isEnum() && superTypeFact == null && (noSuper || ENUM.equals(SemaFacts.erase(superName)));
  }

  @Nullable
  private Type computeSuperClass() {
    if (typeParameter) {
      return classBound();
    }
    if (elementFqn != null || isInterface()) {
      return sema.getClassType(OBJECT);
    }
    String erased = SemaFacts.erase(id == null ? name() : id);
    if (OBJECT.equals(erased)) {
      return null;
    }
    boolean noSuper = superName == null || superName.isEmpty();
    if (isEnumWithoutDeclaredSuper(noSuper) && type() instanceof JType self) {
      sema.getClassType(ENUM);
      return JType.named(sema, ENUM, List.of(self));
    }
    if (noSuper || inheritsFrom(erased) || interfaceDeclaredAsSuper() != null) {
      return sema.getClassType(OBJECT);
    }
    if (namesSameClass(superTypeFact, superName)) {
      return superClassFromFact();
    }
    return withDeclaredArguments(sema.getClassType(SemaFacts.erase(superName)), declaredSuperClass == null ? List.of() : List.of(declaredSuperClass));
  }

  private Type superClassFromFact() {
    Type fromFact = sema.factTypes().supertypeFromFact(superTypeFact);
    boolean declaredFits = declaredSuperClass != null && declaredSuperClass.isParameterized()
      && (fromFact.isUnknown() || declaredSuperClass.erasure().fullyQualifiedName().equals(fromFact.erasure().fullyQualifiedName()));
    return declaredFits && !fromFact.isParameterized() ? declaredSuperClass : fromFact;
  }

  /** The class a type parameter is bounded by, which its members and equals/hashCode come from, or Object when the bounds are interfaces. */
  private Type classBound() {
    for (Type bound : bounds()) {
      if (bound.isUnknown() || bound.symbol().isInterface()) {
        continue;
      }
      if (bound.isTypeVar()) {
        Type inherited = bound.symbol().superClass();
        if (inherited != null) {
          return inherited;
        }
      } else if (bound.isClass()) {
        return bound;
      }
    }
    return sema.getClassType(OBJECT);
  }

  private static Type withDeclaredArguments(Type erased, List<Type> declared) {
    return declared.stream().filter(type -> type.isParameterized() && type.erasure().equals(erased)).findFirst().orElse(erased);
  }

  private boolean inheritsFrom(String erasedSelf) {
    Set<String> visited = new HashSet<>();
    String current = SemaFacts.erase(superName);
    while (visited.add(current)) {
      if (current.equals(erasedSelf)) {
        return true;
      }
      if (!(sema.getClassType(current).symbol() instanceof JTypeSymbol parent) || parent.superName == null || parent.superName.isEmpty()) {
        return false;
      }
      current = SemaFacts.erase(parent.superName);
    }
    return false;
  }

  private List<Type> ownInterfaces() {
    List<Type> resolved = resolvedInterfaces();
    if (declaredInterfaces.isEmpty()) {
      return resolved;
    }
    Set<String> resolvedNames = HashSet.newHashSet(resolved.size());
    for (Type known : resolved) {
      resolvedNames.add(known.fullyQualifiedName());
    }
    List<Type> unresolved = declaredInterfaces.stream()
      .filter(Type::isUnknown)
      .filter(distinctByName(new HashSet<>()))
      .filter(declared -> !resolvedNames.contains(declared.fullyQualifiedName()))
      .toList();
    if (unresolved.isEmpty()) {
      return resolved;
    }
    List<Type> all = new ArrayList<>(resolved);
    all.addAll(unresolved);
    return all;
  }

  private static java.util.function.Predicate<Type> distinctByName(Set<String> seen) {
    return type -> seen.add(type.name());
  }

  private List<Type> resolvedInterfaces() {
    if (typeParameter) {
      return bounds().stream().filter(bound -> !bound.isUnknown() && bound.symbol().isInterface()).toList();
    }
    if (elementFqn != null) {
      return List.of(sema.getClassType("java.lang.Cloneable"), sema.getClassType("java.io.Serializable"));
    }
    if (interfaceNames.isEmpty()) {
      return withInterfaceSuper(isAnnotation() ? List.of(sema.getClassType("java.lang.annotation.Annotation")) : List.of());
    }
    boolean hasTypeFacts = interfaceTypeFacts.size() == interfaceNames.size();
    List<Type> types = new ArrayList<>();
    for (int i = 0; i < interfaceNames.size(); i++) {
      String name = interfaceNames.get(i);
      JsonObject fact = hasTypeFacts ? interfaceTypeFacts.get(i) : null;
      Type erased = sema.getClassType(SemaFacts.erase(name));
      types.add(namesSameClass(fact, name) ? sema.factTypes().supertypeFromFact(fact) : withDeclaredArguments(erased, declaredInterfaces));
    }
    return withInterfaceSuper(types);
  }

  /**
   * An anonymous class whose named supertype is an interface is recorded with that interface as its superclass.
   * Java implements the interface and extends Object.
   */
  @Nullable
  private Type interfaceDeclaredAsSuper() {
    if (superName == null || superName.isEmpty() || isInterface() || typeParameter) {
      return null;
    }
    String erased = SemaFacts.erase(superName);
    JTypeSymbol parent = sema.typeSymbol(erased);
    if (!parent.isInterface() || parent.isUnknown()) {
      return null;
    }
    return withDeclaredArguments(sema.getClassType(erased), declaredInterfaces);
  }

  private List<Type> withInterfaceSuper(List<Type> interfaces) {
    Type superInterface = interfaceDeclaredAsSuper();
    if (superInterface == null || interfaces.stream().anyMatch(type -> type.erasure().equals(superInterface.erasure()))) {
      return interfaces;
    }
    List<Type> combined = new ArrayList<>(interfaces.size() + 1);
    combined.add(superInterface);
    combined.addAll(interfaces);
    return combined;
  }

  private static boolean namesSameClass(@Nullable JsonObject fact, String name) {
    return fact != null && fact.has("id") && fact.get("id").isJsonPrimitive()
      && SemaFacts.erase(fact.get("id").getAsString()).equals(SemaFacts.erase(name));
  }

  /** A local type has no member facts besides its constructor: its members are those its declaration writes. */
  private void addDeclaredMembers(List<Symbol> resolved) {
    if (!(declaration() instanceof ClassTree tree) || resolved.stream().anyMatch(member -> !member.name().endsWith(SemaFacts.CONSTRUCTOR_NAME))) {
      return;
    }
    tree.recordComponents().forEach(component -> resolved.add(component.symbol()));
    for (Tree member : tree.members()) {
      if (member instanceof VariableTree variable) {
        resolved.add(variable.symbol());
      } else if (member instanceof MethodTree method && !method.is(Tree.Kind.CONSTRUCTOR)) {
        resolved.add(method.symbol());
      }
    }
  }

  /** A type parameter is listed among the members of a project type but is not a member symbol. */
  private static boolean isTypeParameterFact(JsonObject member) {
    return member.get("facts") instanceof JsonObject facts && facts.get("kind") instanceof JsonPrimitive kind && "typeparameter".equals(kind.getAsString());
  }

  /** An enum declared in this file has the static methods {@code values()} and {@code valueOf(String)}. */
  private void addImplicitEnumMethods(List<Symbol> resolved) {
    if (id == null || isUnknown() || !isEnum() || declaration() == null || !(type() instanceof JType declared)) {
      return;
    }
    if (resolved.stream().noneMatch(member -> member.isMethodSymbol() && "values".equals(member.name()))) {
      JMethodSymbol values = implicitEnumMethod("values", List.of(), JType.array(sema, declared));
      resolved.add(values);
    }
    if (resolved.stream().noneMatch(member -> member.isMethodSymbol() && "valueOf".equals(member.name()))) {
      resolved.add(implicitEnumMethod("valueOf", List.of(sema.getClassType("java.lang.String")), declared));
    }
  }

  private JMethodSymbol implicitEnumMethod(String name, List<Type> parameters, Type returned) {
    JMethodSymbol method = new JMethodSymbol(sema, id + "#" + name + "(" + (parameters.isEmpty() ? "" : "java.lang.String") + ")", name);
    method.owner(this);
    method.addModifiers(List.of("public", "static"));
    method.parameterTypes(parameters);
    method.returnTypeSymbol(returned.symbol());
    return method;
  }

  /** A class of this file that declares no constructor still has the default one as a member. */
  private void addImplicitConstructor(List<Symbol> resolved) {
    if (id == null || isUnknown() || isTypeParameter() || isInterface() || declaration() == null
      || resolved.stream().anyMatch(member -> member.isMethodSymbol() && SemaFacts.CONSTRUCTOR_NAME.equals(member.name()))) {
      return;
    }
    Symbol constructor = sema.resolve(id + "#<init>()");
    if (!constructor.isUnknown()) {
      resolved.add(constructor);
    }
  }

  private List<Symbol> resolveMembersNamed(String name) {
    if (memberIndex.factsByName == null || memberIndex.unindexedFacts == null) {
      indexMemberFacts();
    }
    List<JsonObject> named = memberIndex.factsByName.getOrDefault(name, List.of());
    List<JsonObject> unindexed = memberIndex.unindexedFacts;
    List<Symbol> found = new ArrayList<>();
    for (JsonObject member : named) {
      Symbol symbol = sema.libraryMembers().memberFromTypeInfo(this, member);
      if (name.equals(symbol.name())) {
        found.add(symbol);
      }
    }
    for (JsonObject member : unindexed) {
      Symbol symbol = sema.libraryMembers().memberFromTypeInfo(this, member);
      if (name.equals(symbol.name())) {
        found.add(symbol);
      }
    }
    return List.copyOf(found);
  }

  private void indexMemberFacts() {
    memberIndex.factsByName = new HashMap<>();
    memberIndex.unindexedFacts = new ArrayList<>();
    for (JsonObject member : memberFacts) {
      if (isTypeParameterFact(member)) {
        continue;
      }
      String simple = indexedFactName(member);
      if (simple != null) {
        memberIndex.factsByName.computeIfAbsent(simple, key -> new ArrayList<>()).add(member);
      } else {
        memberIndex.unindexedFacts.add(member);
      }
    }
  }

  @Nullable
  private String indexedFactName(JsonObject member) {
    if (member.get("id") instanceof JsonPrimitive memberId) {
      String simple = sema.memberName(memberId.getAsString());
      return simple != null && isIdentifier(simple) ? simple : null;
    }
    return member.get("name") instanceof JsonPrimitive written ? written.getAsString() : null;
  }

  private static Map<String, List<Symbol>> indexSymbolsByName(Collection<Symbol> symbols) {
    Map<String, List<Symbol>> indexed = new HashMap<>();
    for (Symbol member : symbols) {
      indexed.computeIfAbsent(member.name(), key -> new ArrayList<>()).add(member);
    }
    return indexed;
  }

  private static boolean isIdentifier(String text) {
    if (text.isEmpty() || !Character.isJavaIdentifierStart(text.charAt(0))) {
      return false;
    }
    for (int i = 1; i < text.length(); i++) {
      if (!Character.isJavaIdentifierPart(text.charAt(i))) {
        return false;
      }
    }
    return true;
  }

  /** Collects the supertypes, each seen with the type arguments {@code from} gives the type declaring it. */
  private void collectSuperTypes(Set<Type> collected, Set<String> visited, Type from) {
    if (!visited.add(SemaFacts.erase(id == null ? name() : id))) {
      return;
    }
    Type superClass = superClass();
    if (superClass != null && isRecovered(superClass)) {
      collected.add(superClass);
    } else if (superClass != null && !superClass.isUnknown()) {
      Type instantiated = sema.substitution().instantiateSupertype(from, superClass);
      collected.add(instantiated);
      if (superClass.symbol() instanceof JTypeSymbol parent) {
        parent.collectSuperTypes(collected, visited, instantiated);
      }
    }
    for (Type iface : interfaces()) {
      if (isRecovered(iface)) {
        collected.add(iface);
      } else if (!iface.isUnknown()) {
        Type instantiated = sema.substitution().instantiateSupertype(from, iface);
        collected.add(instantiated);
        if (iface.symbol() instanceof JTypeSymbol parent) {
          parent.collectSuperTypes(collected, visited, instantiated);
        }
      }
    }
  }

  /** A type the sources name but nothing declares: it is kept among supertypes, unlike the unknown type itself. */
  private static boolean isRecovered(Type type) {
    return type.isUnknown() && !type.name().isEmpty() && !type.fullyQualifiedName().startsWith("!");
  }
}
