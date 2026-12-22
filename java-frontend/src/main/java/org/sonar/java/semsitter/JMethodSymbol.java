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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.SymbolMetadata;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.ArrayTypeTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.TypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;

public final class JMethodSymbol extends JSymbol implements Symbol.MethodSymbol {

  private static final String DEFAULT = "default";
  private static final String NATIVE = "native";
  private static final String SYNCHRONIZED = "synchronized";
  private List<Type> parameterTypes = List.of();
  private TypeSymbol returnTypeSymbol = TypeSymbol.UNKNOWN_TYPE;
  private boolean varArgs;
  private boolean varArgsKnown;
  private boolean parametrized;
  private boolean rawMember;
  private final String signature;
  @Nullable
  private Integer returnTypeParameter;
  private boolean returnsSelf;

  @Nullable
  private List<String> parameterVariables;
  @Nullable
  private List<JsonObject> declaredParameters;
  private boolean declaredReturnLoaded;
  @Nullable
  private JsonObject declaredReturn;

  private List<MethodSymbol> overridden;

  @Nullable
  private JMethodSymbol origin;

  @Nullable
  private List<Type> thrownTypes;

  @Nullable
  private String descriptorSignature;

  @Nullable
  private List<Type> genericParameterTypes;

  private boolean signatureView;

  public JMethodSymbol(JSema sema, @Nullable String id, String name) {
    super(sema, Kind.METHOD, id, name);
    owner(Symbol.TypeSymbol.UNKNOWN_TYPE);
    this.signature = id == null ? name : SemaFacts.erase(id);
  }

  public void parameterTypes(List<Type> parameterTypes) {
    this.parameterTypes = List.copyOf(parameterTypes);
  }

  public void returnTypeSymbol(TypeSymbol returnTypeSymbol) {
    this.returnTypeSymbol = returnTypeSymbol;
  }

  public void varArgs(boolean varArgs) {
    this.varArgs = varArgs;
  }

  /** The declaring answer says whether the method is variable arity, so a trailing array parameter proves nothing. */
  public void varArgsKnown(boolean known) {
    this.varArgsKnown = known;
  }

  public void parametrized(boolean parametrized) {
    this.parametrized = parametrized;
  }

  public void returnTypeParameter(@Nullable Integer returnTypeParameter) {
    this.returnTypeParameter = returnTypeParameter;
  }

  @Nullable
  public Integer returnTypeParameter() {
    return returnTypeParameter;
  }

  public void returnsSelf(boolean returnsSelf) {
    this.returnsSelf = returnsSelf;
  }

  public boolean returnsSelf() {
    return returnsSelf;
  }

  public boolean substitutes(List<Type> parameters, Type returned) {
    return !returned.equals(returnTypeSymbol.type()) || !parameters.equals(parameterTypes);
  }

  public void parameterVariables(List<String> parameterVariables) {
    this.parameterVariables = parameterVariables;
  }

  @Nullable
  public List<String> parameterVariables() {
    return parameterVariables;
  }

  public void declaredParameters(List<JsonObject> declaredParameters) {
    this.declaredParameters = declaredParameters;
  }

  @Nullable
  public List<JsonObject> declaredParameters() {
    return declaredParameters;
  }

  public void declaredReturn(@Nullable JsonObject declaredReturn) {
    this.declaredReturnLoaded = true;
    this.declaredReturn = declaredReturn;
  }

  public boolean declaredReturnLoaded() {
    return declaredReturnLoaded;
  }

  @Nullable
  public JsonObject declaredReturn() {
    return declaredReturn;
  }

  /**
   * A per-invocation view with substituted parameter and return types. Equality stays on the SemSitter id,
   * so the view still denotes the same method as the declaration.
   */
  public JMethodSymbol withSignature(List<Type> parameterTypes, Type returnType) {
    return withSignature(id, parameterTypes, returnType);
  }

  /** The view of the functional method a lambda implements, with an identity of its own: two lambdas are never the same symbol. */
  public JMethodSymbol lambdaView(String lambdaId) {
    return withSignature(lambdaId, parameterTypes, returnTypeSymbol.type());
  }

  /** The view a call on a raw receiver sees: like any member of a raw type, its signature is erased, so it is not generic. */
  public JMethodSymbol asRawMember() {
    JMethodSymbol view = withSignature(parameterTypes, returnTypeSymbol.type());
    view.rawMember = true;
    return view;
  }

  JMethodSymbol withMetadata(SymbolMetadata extra) {
    JMethodSymbol view = withSignature(parameterTypes, returnTypeSymbol.type());
    view.metadata(JSymbolMetadata.overlay(metadata(), extra));
    return view;
  }

  /**
   * The parameter types as the method declares them, with their type variables, as ECJ states them. A method another file
   * or a library declares is described by its erased descriptor; the served generic parameters give the declared types.
   */
  @Override
  public List<Type> parameterTypes() {
    if (signatureView || declaration() != null || id == null || parameterTypes.isEmpty()) {
      return parameterTypes;
    }
    if (genericParameterTypes == null) {
      genericParameterTypes = declaredParameterTypes();
    }
    return genericParameterTypes;
  }

  /** The parameter types as the descriptor writes them, which is what resolution compares. */
  public List<Type> erasedParameterTypes() {
    return parameterTypes;
  }

  /** The erased parameter types of any method symbol, which resolution compares. */
  public static List<Type> erasedParameters(Symbol.MethodSymbol method) {
    return method instanceof JMethodSymbol jMethod ? jMethod.erasedParameterTypes() : method.parameterTypes();
  }

  private List<Type> declaredParameterTypes() {
    List<JsonObject> declared = sema.substitution().declaredParameters(this);
    if (declared.size() != parameterTypes.size()) {
      return parameterTypes;
    }
    List<Type> types = new ArrayList<>(declared.size());
    for (int i = 0; i < declared.size(); i++) {
      JType type = sema.factTypes().typeFromFact(declared.get(i));
      types.add(type.isUnknown() ? parameterTypes.get(i) : type);
    }
    return List.copyOf(types);
  }

  @Override
  public List<Symbol> declarationParameters() {
    if (declaration() instanceof MethodTree method && method.closeParenToken() != null) {
      return method.parameters().stream().<Symbol>map(VariableTree::symbol).toList();
    }
    List<Symbol> placeholders = new ArrayList<>();
    for (int i = 0; i < parameterTypes.size(); i++) {
      placeholders.add(sema.factTypes().parameterPlaceholder(this, i, parameterTypes.get(i)));
    }
    return placeholders;
  }

  @Override
  public TypeSymbol returnType() {
    return returnTypeSymbol;
  }

  public void thrownTypes(List<Type> thrownTypes) {
    this.thrownTypes = List.copyOf(thrownTypes);
  }

  @Override
  public List<Type> thrownTypes() {
    if (thrownTypes != null) {
      return thrownTypes;
    }
    MethodTree method = declaration();
    if (method == null) {
      List<Type> served = sema.libraryMembers().projectThrown(id);
      return served == null ? Collections.emptyList() : served;
    }
    return method.throwsClauses().stream().map(TypeTree::symbolType).toList();
  }

  @Override
  public List<MethodSymbol> overriddenSymbols() {
    if (origin != null) {
      return origin.overriddenSymbols();
    }
    if (overridden == null) {
      overridden = new OverriddenMethods(this).find();
    }
    return overridden;
  }

  /**
   * The ECJ form, {@code binaryOwner#name(descriptors)returnDescriptor}, from the erased parameter and return
   * types. Falls back to the SemSitter id when the owner is not a type.
   */
  @Override
  public String signature() {
    if (descriptorSignature == null) {
      descriptorSignature = descriptorSignature();
    }
    return descriptorSignature;
  }

  @Override
  public boolean isOverridable() {
    return !isUnknown() && !(isPrivate() || isStatic() || isFinal() || owner().isFinal());
  }

  @Override
  public boolean isParametrizedMethod() {
    return !isUnknown() && !rawMember && (parametrized || (declaration() instanceof MethodTree method && !method.typeParameters().isEmpty()));
  }

  @Override
  public boolean isDefaultMethod() {
    return !isUnknown() && hasModifier(DEFAULT);
  }

  @Override
  public boolean isSynchronizedMethod() {
    return !isUnknown() && hasModifier(SYNCHRONIZED);
  }

  @Override
  public boolean isVarArgsMethod() {
    if (isUnknown()) {
      return false;
    }
    if (varArgs) {
      return true;
    }
    if (varArgsKnown) {
      return false;
    }
    if (declaration() instanceof MethodTree method) {
      List<VariableTree> parameters = method.parameters();
      if (parameters.isEmpty()) {
        return false;
      }
      return parameters.get(parameters.size() - 1).type() instanceof ArrayTypeTree arrayType
        && arrayType.ellipsisToken() != null;
    }
    return !parameterTypes.isEmpty() && parameterTypes.get(parameterTypes.size() - 1).isArray();
  }

  @Nullable
  @Override
  public MethodTree declaration() {
    return (MethodTree) super.declaration();
  }

  @Nullable
  @Override
  public Object annotationElementDefaultValue() {
    MethodTree method = declaration();
    if (method == null) {
      return sema.annotationFacts().annotationDefault(this);
    }
    if (method.defaultValue() == null) {
      return null;
    }
    Object value = TreeAnnotation.literal(sema, method.defaultValue());
    return value instanceof Object[] || !returnType().type().isArray() ? value : new Object[] {value};
  }

  @Override
  public boolean isNativeMethod() {
    return !isUnknown() && hasModifier(NATIVE);
  }

  private JMethodSymbol withSignature(@Nullable String viewId, List<Type> parameterTypes, Type returnType) {
    JMethodSymbol view = new JMethodSymbol(sema, viewId, name());
    view.owner(owner());
    view.addModifiers(modifiers());
    view.parameterTypes = List.copyOf(parameterTypes);
    view.signatureView = true;
    view.parameterVariables = parameterVariables;
    view.declaredParameters = declaredParameters;
    view.declaredReturnLoaded = declaredReturnLoaded;
    view.declaredReturn = declaredReturn;
    view.returnTypeSymbol = returnType.symbol();
    view.varArgs = varArgs;
    view.varArgsKnown = varArgsKnown;
    view.parametrized = parametrized || declaresTypeVariable();
    view.rawMember = rawMember;
    view.returnTypeParameter = returnTypeParameter;
    view.returnsSelf = returnsSelf;
    view.thrownTypes = thrownTypes;
    view.unknown(isUnknown());
    view.deprecated(isDeprecated());
    view.descriptorSignature = signature();
    view.origin = origin != null ? origin : this;
    return view;
  }

  /** Whether the declared signature is written with a type variable of this method itself, which makes it a generic method. */
  private boolean declaresTypeVariable() {
    if (id == null) {
      return false;
    }
    String prefix = id + "<";
    if (mentionsVariable(returnTypeSymbol.type(), prefix)) {
      return true;
    }
    return parameterTypes.stream().anyMatch(type -> mentionsVariable(type, prefix));
  }

  private static boolean mentionsVariable(Type type, String prefix) {
    if (type.isArray()) {
      return mentionsVariable(((Type.ArrayType) type).elementType(), prefix);
    }
    if (type instanceof JType jType && jType.typeVarId != null && jType.typeVarId.startsWith(prefix)) {
      return true;
    }
    if (type instanceof JType jType && jType.element != null && mentionsVariable(jType.element, prefix)) {
      return true;
    }
    return type.typeArguments().stream().anyMatch(argument -> mentionsVariable(argument, prefix));
  }

  private String descriptorSignature() {
    Symbol owner = owner();
    if (!(owner instanceof TypeSymbol ownerType) || isUnknown()) {
      return signature;
    }
    StringBuilder out = new StringBuilder(ownerType.type().fullyQualifiedName()).append('#').append(name()).append('(');
    if (SemaFacts.CONSTRUCTOR_NAME.equals(name()) && ownerType.isEnum()) {
      out.append("Ljava/lang/String;I");
    } else if (SemaFacts.CONSTRUCTOR_NAME.equals(name()) && !ownerType.isStatic() && ownerType.owner() instanceof TypeSymbol enclosing) {
      out.append(descriptor(enclosing.type()));
    }
    parameterTypes.forEach(parameter -> out.append(descriptor(parameter)));
    out.append(')');
    if (SemaFacts.CONSTRUCTOR_NAME.equals(name())) {
      out.append('V');
    } else {
      out.append(descriptor(returnTypeSymbol.type()));
    }
    return out.toString();
  }

  private static String descriptor(@Nullable Type type) {
    if (type == null || type.isUnknown()) {
      return "Ljava/lang/Object;";
    }
    Type erased = type.erasure();
    if (erased.isArray()) {
      return "[" + descriptor(((Type.ArrayType) erased).elementType());
    }
    return switch (erased.fullyQualifiedName()) {
      case "byte" -> "B";
      case "char" -> "C";
      case "double" -> "D";
      case "float" -> "F";
      case "int" -> "I";
      case "long" -> "J";
      case "short" -> "S";
      case "boolean" -> "Z";
      case "void" -> "V";
      default -> "L" + erased.fullyQualifiedName().replace('.', '/') + ";";
    };
  }
}
