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
package org.sonar.java.checks;

import org.sonar.check.Rule;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.java.model.LiteralUtils;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.Arguments;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.NewArrayTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.Tree;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Rule(key = "S3878")
public class ArrayForVarArgCheck extends IssuableSubscriptionVisitor {

  private static final String CONSTRUCTOR_NAME = "<init>";
  private static final Map<String, Set<String>> WIDENING_TARGETS = Map.of(
    "byte", Set.of("short", "int", "long", "float", "double"),
    "short", Set.of("int", "long", "float", "double"),
    "char", Set.of("int", "long", "float", "double"),
    "int", Set.of("long", "float", "double"),
    "long", Set.of("float", "double"),
    "float", Set.of("double"));

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return Arrays.asList(Tree.Kind.METHOD_INVOCATION, Tree.Kind.NEW_CLASS);
  }

  @Override
  public void visitNode(Tree tree) {
    Symbol.MethodSymbol sym;
    Arguments args;
    if (tree.is(Tree.Kind.NEW_CLASS)) {
      NewClassTree nct = (NewClassTree) tree;
      sym = nct.methodSymbol();
      args = nct.arguments();
    } else {
      MethodInvocationTree mit = (MethodInvocationTree) tree;
      sym = mit.methodSymbol();
      args = mit.arguments();
    }

    if (!sym.isUnknown() && isLastArgumentVarargs(sym, args)) {
      checkInvokedMethod(sym, args);
    }
  }

  private void checkInvokedMethod(Symbol.MethodSymbol methodSymbol, Arguments args) {
    ExpressionTree lastArg = args.get(args.size() - 1);
    if (lastArg.is(Tree.Kind.NEW_ARRAY)) {
      Type lastParamType = getLastParameterType(methodSymbol.parameterTypes());
      Type lastArgType = lastArg.symbolType();
      if (lastParamType.isUnknown() || lastArgType.isUnknown()) {
        return;
      }
      if ("java.lang.Object[]".equals(lastParamType.fullyQualifiedName())) {
        reportIssue(lastArg, "Disambiguate this call by either casting as \"Object\" or \"Object[]\".");
      } else if (lastArgType.isSubtypeOf(lastParamType) && !isUnpackedCallAmbiguous(methodSymbol, args)) {
        reportIssueForSameType(methodSymbol, (NewArrayTree) lastArg);
      }
    }
  }

  private void reportIssueForSameType(Symbol.MethodSymbol methodSymbol, NewArrayTree newArrayTree) {
    String message = "Remove this array creation";
    if (newArrayTree.openBraceToken() == null) {
      ExpressionTree expression = newArrayTree.dimensions().get(0).expression();
      Integer literalValue = LiteralUtils.intLiteralValue(expression);
      if (literalValue == null || literalValue != 0 || isCallingOverload(methodSymbol, newArrayTree)) {
        return;
      }
    } else if (!newArrayTree.initializers().isEmpty()) {
      message += " and simply pass the elements";
    }
    reportIssue(newArrayTree, message + ".");
  }

  private static boolean isUnpackedCallAmbiguous(Symbol.MethodSymbol methodSymbol, Arguments args) {
    List<Type> unpackedTypes = unpackedArgumentTypes(args);
    List<Symbol.MethodSymbol> applicable = Stream.concat(
      Stream.of(methodSymbol),
      candidateOverloads(methodSymbol).filter(candidate -> isApplicableByVariableArity(candidate, unpackedTypes))).toList();
    long mostSpecificCount = applicable.stream()
      .filter(method -> applicable.stream().allMatch(other -> other == method || isMoreSpecific(method, other, unpackedTypes.size())))
      .count();
    return applicable.size() > 1 && mostSpecificCount != 1;
  }

  private static Stream<Symbol.MethodSymbol> candidateOverloads(Symbol.MethodSymbol methodSymbol) {
    Stream<Symbol.TypeSymbol> declaringTypes = CONSTRUCTOR_NAME.equals(methodSymbol.name())
      ? Stream.of(methodSymbol.enclosingClass())
      : superClassChain(methodSymbol.enclosingClass());
    return declaringTypes
      .flatMap(type -> type.memberSymbols().stream())
      .filter(Symbol::isMethodSymbol)
      .map(Symbol.MethodSymbol.class::cast)
      .filter(candidate -> candidate != methodSymbol
        && candidate.isVarArgsMethod()
        && candidate.name().equals(methodSymbol.name())
        && !hasSameParameterTypes(candidate, methodSymbol));
  }

  private static Stream<Symbol.TypeSymbol> superClassChain(Symbol.TypeSymbol typeSymbol) {
    return Stream.iterate(typeSymbol, type -> type != null && !type.isUnknown(), type -> {
      Type superClass = type.superClass();
      return superClass == null ? null : superClass.symbol();
    });
  }

  private static List<Type> unpackedArgumentTypes(Arguments args) {
    List<Type> types = new ArrayList<>();
    for (int i = 0; i < args.size() - 1; i++) {
      types.add(args.get(i).symbolType());
    }
    ((NewArrayTree) args.get(args.size() - 1)).initializers().forEach(initializer -> types.add(initializer.symbolType()));
    return types;
  }

  private static boolean hasSameParameterTypes(Symbol.MethodSymbol first, Symbol.MethodSymbol second) {
    List<Type> firstTypes = first.parameterTypes();
    List<Type> secondTypes = second.parameterTypes();
    return firstTypes.size() == secondTypes.size()
      && IntStream.range(0, firstTypes.size()).allMatch(i -> firstTypes.get(i).fullyQualifiedName().equals(secondTypes.get(i).fullyQualifiedName()));
  }

  private static boolean isApplicableByVariableArity(Symbol.MethodSymbol candidate, List<Type> argumentTypes) {
    if (argumentTypes.size() < candidate.parameterTypes().size() - 1) {
      return false;
    }
    return IntStream.range(0, argumentTypes.size())
      .allMatch(i -> isLooselyConvertible(argumentTypes.get(i), variableArityParameterType(candidate, i)));
  }

  private static boolean isMoreSpecific(Symbol.MethodSymbol method, Symbol.MethodSymbol other, int argumentCount) {
    int comparedParameters = Math.max(argumentCount, Math.max(method.parameterTypes().size(), other.parameterTypes().size()));
    return IntStream.range(0, comparedParameters)
      .allMatch(i -> isSubtypeOrWidening(variableArityParameterType(method, i), variableArityParameterType(other, i)));
  }

  private static Type variableArityParameterType(Symbol.MethodSymbol method, int index) {
    List<Type> parameterTypes = method.parameterTypes();
    int lastIndex = parameterTypes.size() - 1;
    return index < lastIndex ? parameterTypes.get(index) : ((Type.ArrayType) parameterTypes.get(lastIndex)).elementType();
  }

  private static boolean isSubtypeOrWidening(Type from, Type to) {
    return from.isSubtypeOf(to) || isWideningPrimitive(from, to);
  }

  private static boolean isLooselyConvertible(Type from, Type to) {
    if (isSubtypeOrWidening(from, to)) {
      return true;
    }
    if (from.isPrimitive()) {
      return from.primitiveWrapperType().isSubtypeOf(to);
    }
    return from.isPrimitiveWrapper() && to.isPrimitive() && isWideningPrimitive(from.primitiveType(), to);
  }

  private static boolean isWideningPrimitive(Type from, Type to) {
    return WIDENING_TARGETS.getOrDefault(from.fullyQualifiedName(), Set.of()).contains(to.fullyQualifiedName());
  }

  private static boolean isLastArgumentVarargs(Symbol.MethodSymbol methodSymbol, Arguments args) {
    // If we have less arguments than parameter types, it means that no arguments was pass to the varargs.
    // If we have more, the last argument can not be an array.
    return !args.isEmpty() && methodSymbol.isVarArgsMethod() && args.size() == methodSymbol.parameterTypes().size();
  }

  private static Type getLastParameterType(List<? extends Type> list) {
    return list.get(list.size() - 1);
  }

  private static boolean isCallingOverload(Symbol.MethodSymbol methodSymbol, ExpressionTree lastArg) {
    MethodTree enclosing = ExpressionUtils.getEnclosingMethod(lastArg);
    return enclosing != null && haveSameParamButLast(enclosing.symbol(), methodSymbol);
  }

  private static boolean haveSameParamButLast(Symbol.MethodSymbol enclosing, Symbol.MethodSymbol methodSymbol) {
    return enclosing.name().equals(methodSymbol.name())
      && IntStream.range(0, enclosing.parameterTypes().size()).allMatch(i -> enclosing.parameterTypes().get(i) == methodSymbol.parameterTypes().get(i));
  }
}
