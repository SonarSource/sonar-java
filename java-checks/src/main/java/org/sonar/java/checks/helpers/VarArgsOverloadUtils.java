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
package org.sonar.java.checks.helpers;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.Tree;

public final class VarArgsOverloadUtils {

  private static final Tree.Kind[] CLASS_KINDS = {Tree.Kind.CLASS, Tree.Kind.ENUM, Tree.Kind.INTERFACE, Tree.Kind.RECORD};
  private static final String CONSTRUCTOR_NAME = "<init>";
  private static final Map<String, Set<String>> WIDENING_TARGETS = Map.of(
    "byte", Set.of("short", "int", "long", "float", "double"),
    "short", Set.of("int", "long", "float", "double"),
    "char", Set.of("int", "long", "float", "double"),
    "int", Set.of("long", "float", "double"),
    "long", Set.of("float", "double"),
    "float", Set.of("double"));

  private VarArgsOverloadUtils() {
  }

  /**
   * Tells whether spreading the arguments of {@code call} over the variable arity parameter of {@code method}
   * would not resolve to {@code method} anymore, either because another applicable overload is more specific
   * or because no overload is more specific than all the others.
   * The overloads are looked up in the method owner and in the type the method is called on, along with all their
   * supertypes, ignoring private overloads which are not accessible from the call. For constructors, only the owner is considered.
   */
  public static boolean changesOverloadResolutionWhenSpread(Symbol.MethodSymbol method, Tree call, List<Type> argumentTypes) {
    List<Symbol.MethodSymbol> applicable = Stream.concat(
      Stream.of(method),
      candidateOverloads(method, call).filter(candidate -> isApplicableByVariableArity(candidate, argumentTypes))).toList();
    return !isUniqueMostSpecific(method, applicable, argumentTypes.size());
  }

  private static boolean isUniqueMostSpecific(Symbol.MethodSymbol method, List<Symbol.MethodSymbol> applicable, int argumentCount) {
    return applicable.stream()
      .allMatch(other -> other == method || (isMoreSpecific(method, other, argumentCount) && !isMoreSpecific(other, method, argumentCount)));
  }

  private static Stream<Symbol.MethodSymbol> candidateOverloads(Symbol.MethodSymbol method, Tree call) {
    Symbol.TypeSymbol owner = method.enclosingClass();
    boolean isConstructor = CONSTRUCTOR_NAME.equals(method.name());
    Symbol.TypeSymbol scope = isConstructor ? owner : callScope(call, owner);
    Stream<Symbol.TypeSymbol> declaringTypes = isConstructor ? Stream.of(owner) : Stream.of(owner, scope).flatMap(VarArgsOverloadUtils::withSuperTypes);
    Map<List<String>, Symbol.MethodSymbol> overloadsBySignature = declaringTypes
      .flatMap(type -> type.memberSymbols().stream())
      .filter(Symbol::isMethodSymbol)
      .map(Symbol.MethodSymbol.class::cast)
      .filter(candidate -> candidate.isVarArgsMethod() && candidate.name().equals(method.name()))
      .filter(candidate -> !candidate.isPrivate() || isPrivateMemberOfScopeAccessible(candidate, scope, call))
      .collect(Collectors.toMap(VarArgsOverloadUtils::parameterSignature, Function.identity(), (first, second) -> first));
    overloadsBySignature.remove(parameterSignature(method));
    return overloadsBySignature.values().stream();
  }

  private static Stream<Symbol.TypeSymbol> withSuperTypes(Symbol.TypeSymbol type) {
    return Stream.concat(Stream.of(type), type.superTypes().stream().map(Type::symbol));
  }

  private static boolean isPrivateMemberOfScopeAccessible(Symbol.MethodSymbol candidate, Symbol.TypeSymbol scope, Tree call) {
    Symbol.TypeSymbol declaringClass = candidate.enclosingClass();
    return declaringClass.equals(scope) && enclosingClassesOf(call).anyMatch(enclosing -> enclosing.outermostClass().equals(declaringClass.outermostClass()));
  }

  private static Symbol.TypeSymbol callScope(Tree call, Symbol.TypeSymbol owner) {
    if (call instanceof MethodInvocationTree mit && mit.methodSelect() instanceof MemberSelectExpressionTree memberSelect) {
      return memberSelect.expression().symbolType().symbol();
    }
    return enclosingClassesOf(call)
      .filter(enclosingClass -> enclosingClass.type().isSubtypeOf(owner.type()))
      .findFirst()
      .orElse(owner);
  }

  private static Stream<Symbol.TypeSymbol> enclosingClassesOf(Tree tree) {
    return Stream.iterate(ExpressionUtils.getParentOfType(tree, CLASS_KINDS), Objects::nonNull, enclosing -> ExpressionUtils.getParentOfType(enclosing, CLASS_KINDS))
      .map(enclosing -> ((ClassTree) enclosing).symbol());
  }

  private static List<String> parameterSignature(Symbol.MethodSymbol method) {
    return method.parameterTypes().stream().map(Type::fullyQualifiedName).toList();
  }

  private static boolean isApplicableByVariableArity(Symbol.MethodSymbol candidate, List<Type> argumentTypes) {
    return argumentTypes.size() >= candidate.parameterTypes().size() - 1
      && IntStream.range(0, argumentTypes.size())
        .allMatch(i -> isLooselyConvertible(argumentTypes.get(i), variableArityParameterType(candidate, i)));
  }

  private static boolean isMoreSpecific(Symbol.MethodSymbol method, Symbol.MethodSymbol other, int argumentCount) {
    int parameterCount = Math.max(method.parameterTypes().size(), other.parameterTypes().size());
    return IntStream.range(0, Math.max(argumentCount, parameterCount))
      .allMatch(i -> isSubtypeOrWidening(variableArityParameterType(method, i), variableArityParameterType(other, i)));
  }

  private static Type variableArityParameterType(Symbol.MethodSymbol method, int index) {
    List<Type> parameterTypes = method.parameterTypes();
    int lastIndex = parameterTypes.size() - 1;
    return index < lastIndex ? parameterTypes.get(index) : ((Type.ArrayType) parameterTypes.get(lastIndex)).elementType();
  }

  private static boolean isLooselyConvertible(Type from, Type to) {
    if (isSubtypeOrWidening(from, to)) {
      return true;
    }
    return from.isPrimitive() && from.primitiveWrapperType().isSubtypeOf(to);
  }

  private static boolean isSubtypeOrWidening(Type from, Type to) {
    return from.isSubtypeOf(to) || isWideningPrimitive(from, to);
  }

  private static boolean isWideningPrimitive(Type from, Type to) {
    return WIDENING_TARGETS.getOrDefault(from.fullyQualifiedName(), Set.of()).contains(to.fullyQualifiedName());
  }
}
