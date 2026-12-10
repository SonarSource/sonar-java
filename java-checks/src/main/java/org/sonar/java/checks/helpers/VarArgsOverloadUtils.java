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
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;

public final class VarArgsOverloadUtils {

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
   * Tells whether calling {@code method} with the given argument types, spread over its variable arity parameter,
   * would not resolve to a single most specific varargs overload. Only overloads declared in the method's own class
   * (or in its superclasses, except for constructors) are considered.
   */
  public static boolean isAmbiguousWhenSpread(Symbol.MethodSymbol method, List<Type> argumentTypes) {
    List<Symbol.MethodSymbol> applicable = Stream.concat(
      Stream.of(method),
      candidateOverloads(method).filter(candidate -> isApplicableByVariableArity(candidate, argumentTypes))).toList();
    return applicable.size() > 1 && !hasUniqueMostSpecific(applicable, argumentTypes.size());
  }

  private static boolean hasUniqueMostSpecific(List<Symbol.MethodSymbol> methods, int argumentCount) {
    return methods.stream()
      .filter(method -> methods.stream().allMatch(other -> other == method || isMoreSpecific(method, other, argumentCount)))
      .count() == 1;
  }

  private static Stream<Symbol.MethodSymbol> candidateOverloads(Symbol.MethodSymbol method) {
    Symbol.TypeSymbol owner = method.enclosingClass();
    Stream<Symbol.TypeSymbol> declaringTypes = CONSTRUCTOR_NAME.equals(method.name()) ? Stream.of(owner) : superClassChain(owner);
    return declaringTypes
      .flatMap(type -> type.memberSymbols().stream())
      .filter(Symbol::isMethodSymbol)
      .map(Symbol.MethodSymbol.class::cast)
      .filter(candidate -> candidate != method
        && candidate.isVarArgsMethod()
        && candidate.name().equals(method.name())
        && !hasSameParameterTypes(candidate, method));
  }

  private static Stream<Symbol.TypeSymbol> superClassChain(Symbol.TypeSymbol typeSymbol) {
    return Stream.iterate(typeSymbol, type -> type != null && !type.isUnknown(), type -> {
      Type superClass = type.superClass();
      return superClass == null ? null : superClass.symbol();
    });
  }

  private static boolean hasSameParameterTypes(Symbol.MethodSymbol first, Symbol.MethodSymbol second) {
    List<Type> firstTypes = first.parameterTypes();
    List<Type> secondTypes = second.parameterTypes();
    return firstTypes.size() == secondTypes.size()
      && IntStream.range(0, firstTypes.size()).allMatch(i -> firstTypes.get(i).fullyQualifiedName().equals(secondTypes.get(i).fullyQualifiedName()));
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
