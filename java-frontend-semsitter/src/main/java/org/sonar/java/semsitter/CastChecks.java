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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import javax.annotation.CheckForNull;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.Arguments;
import org.sonar.plugins.java.api.tree.ArrayAccessExpressionTree;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.BlockTree;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodReferenceTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.ParenthesizedTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypeCastTree;
import org.sonar.plugins.java.api.tree.VarTypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;

/** Static checks behind the redundant cast warning: widening, promotion and the casts that change overload or target typing. */
final class CastChecks {

  private static final Pattern LEADING_DIGITS = Pattern.compile("^\\d++");

  private static final Map<String, Integer> NUMERIC_RANK = Map.of("byte", 0, "short", 1, "char", 1, "int", 2, "long", 3, "float", 4, "double", 5);

  private CastChecks() {
  }

  /**
   * Whether the cast is an argument of a generic method, names another type than the operand has, and the parameter it is passed to
   * mentions a type variable: it can fix what the call infers.
   */
  static boolean fixesInference(TypeCastTree cast, Type operand) {
    Tree child = cast;
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree) {
      child = parent;
      parent = parent.parent();
    }
    return parent instanceof Arguments arguments && calledMethod(arguments) instanceof Symbol.MethodSymbol method
      && method.isParametrizedMethod() && !displayName(cast.symbolType()).equals(displayName(operand))
      && parameterMayDependOnTypeVariable(method, arguments.indexOf(child));
  }

  private static boolean parameterMayDependOnTypeVariable(Symbol.MethodSymbol method, int index) {
    List<Type> parameters = method.parameterTypes();
    return method.isVarArgsMethod() || index < 0 || index >= parameters.size() || parameters.get(index).isUnknown()
      || Substitution.mentionsTypeVariable(parameters.get(index));
  }

  /**
   * Whether the operand calls a generic method that returns one of its type variables, and the cast names both the type the call
   * infers and the type its context expects: ECJ reads such a cast as part of the inference and does not report it.
   */
  static boolean namesInferredResult(TypeCastTree cast, Type operand) {
    ExpressionTree expression = ExpressionUtils.skipParentheses(cast.expression());
    String named = displayName(cast.symbolType());
    return expression instanceof MethodInvocationTree call && call.methodSymbol() instanceof JMethodSymbol method && method.isParametrizedMethod()
      && named.equals(displayName(operand)) && returnsTypeVariable(method) && assignedTo(cast).filter(target -> named.equals(displayName(target))).isPresent();
  }

  private static boolean returnsTypeVariable(JMethodSymbol method) {
    if (method.declaration() instanceof MethodTree declaration) {
      return declaration.returnType() != null && Substitution.mentionsTypeVariable(declaration.returnType().symbolType());
    }
    com.google.gson.JsonObject declared = method.sema.substitution().declaredReturn(method);
    return declared != null && Substitution.mentionsTypeVariable(method.sema.factTypes().typeFromFact(declared));
  }

  /**
   * Whether the cast is the receiver of a call to a method of a type the operand already is, so the call needs no cast.
   * Left out: {@code getClass}, whose result is typed after its receiver; a raw cast whose call takes arguments, which the
   * raw type may be needed to accept; and a cast to a type that brings its own declaration of the method.
   */
  static boolean isNeedlessReceiver(TypeCastTree cast, Type operand) {
    Tree child = cast;
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree) {
      child = parent;
      parent = parent.parent();
    }
    if (!(parent instanceof MemberSelectExpressionTree select) || select.expression() != child
      || !(select.parent() instanceof MethodInvocationTree call) || call.methodSelect() != select) {
      return false;
    }
    Symbol.MethodSymbol method = call.methodSymbol();
    Type target = cast.symbolType();
    return !method.isUnknown() && !"getClass".equals(method.name()) && !method.owner().isUnknown() && !operand.isUnknown() && !operand.isPrimitive() && !target.isUnknown()
      && !target.isParameterized() && cast.bounds().isEmpty() && !(target.isRawType() && !method.parameterTypes().isEmpty())
      && operand.isSubtypeOf(method.owner().type().erasure()) && !declaresBeyond(target, operand, method, new HashSet<>());
  }

  /** Whether {@code type} or one of its supertypes the operand is not declares a method of the same name and arity. */
  private static boolean declaresBeyond(Type type, Type operand, Symbol.MethodSymbol method, Set<String> visited) {
    Symbol.TypeSymbol symbol = type.symbol();
    if (type.isUnknown() || !visited.add(type.erasure().fullyQualifiedName()) || operand.isSubtypeOf(type.erasure())) {
      return false;
    }
    int arity = method.parameterTypes().size();
    if (symbol.lookupSymbols(method.name()).stream().anyMatch(member -> member instanceof Symbol.MethodSymbol declared && declared.parameterTypes().size() == arity)) {
      return true;
    }
    List<Type> supertypes = new ArrayList<>(symbol.interfaces());
    if (symbol.superClass() != null) {
      supertypes.add(symbol.superClass());
    }
    return supertypes.stream().anyMatch(supertype -> declaresBeyond(supertype, operand, method, visited));
  }

  /** Whether the cast is the result of a lambda passed as an argument: it can fix the type the call infers. */
  static boolean isResultOfArgumentLambda(TypeCastTree cast) {
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree || parent instanceof ReturnStatementTree) {
      parent = parent.parent();
    }
    if (parent instanceof BlockTree) {
      parent = parent.parent();
    }
    return parent instanceof LambdaExpressionTree lambda && lambda.parent() instanceof Arguments;
  }

  /** Whether the cast names a generic class without type arguments for {@code this}: the cast is an unchecked conversion. */
  static boolean isRawCastOfThis(TypeCastTree cast) {
    return cast.symbolType().isRawType() && ExpressionUtils.skipParentheses(cast.expression()) instanceof IdentifierTree identifier
      && "this".equals(identifier.name());
  }

  /** The innermost element type of an array type; the type itself otherwise. */
  static Type elementType(Type type) {
    Type element = type;
    while (element.isArray()) {
      element = ((Type.ArrayType) element).elementType();
    }
    return element;
  }

  /** Whether the cast is the array an element is read from. */
  static boolean isIndexedArray(TypeCastTree cast) {
    Tree child = cast;
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree) {
      child = parent;
      parent = parent.parent();
    }
    return parent instanceof ArrayAccessExpressionTree access && access.expression() == child;
  }

  /**
   * The type of the parameter {@code argument} is passed to, when no other method of the searched type or its supertypes could take
   * the call instead, or when the call without the cast resolves to the same method.
   */
  private static java.util.Optional<Type> soleParameterType(Arguments arguments, Tree argument) {
    Symbol.MethodSymbol method = calledMethod(arguments);
    int index = arguments.indexOf(argument);
    if (method == null || method.isUnknown() || index >= method.parameterTypes().size() || method.isVarArgsMethod() || !(method.owner() instanceof JTypeSymbol owner)) {
      return java.util.Optional.empty();
    }
    if (method instanceof JMethodSymbol library && library.declaration() == null && declaresParameterizedParameter(library, index)) {
      return java.util.Optional.empty();
    }
    JTypeSymbol searched = searchedType(arguments, owner);
    Map<List<String>, Symbol.MethodSymbol> sameArity = new java.util.LinkedHashMap<>();
    java.util.stream.Stream.concat(java.util.stream.Stream.of(searched.type()), searched.superTypes().stream())
      .map(Type::symbol)
      .filter(JTypeSymbol.class::isInstance)
      .flatMap(type -> ((JTypeSymbol) type).membersNamed(method.name()).stream())
      .filter(member -> member.isMethodSymbol() && ((Symbol.MethodSymbol) member).parameterTypes().size() == arguments.size())
      .map(Symbol.MethodSymbol.class::cast)
      .forEach(member -> sameArity.putIfAbsent(member.parameterTypes().stream().map(parameter -> parameter.erasure().fullyQualifiedName()).toList(), member));
    if (sameArity.size() == 1 || resolvesWithoutCast(method, List.copyOf(sameArity.values()), arguments, argument)) {
      return java.util.Optional.of(method.parameterTypes().get(index));
    }
    return java.util.Optional.empty();
  }

  /**
   * The type a call searches for overloads: its receiver, or the enclosing class of an unqualified call, since a subclass can
   * declare overloads its superclass's method does not see. Falls back to the method's owner.
   */
  private static JTypeSymbol searchedType(Arguments arguments, JTypeSymbol owner) {
    if (!(arguments.parent() instanceof MethodInvocationTree call)) {
      return owner;
    }
    Symbol receiver;
    if (call.methodSelect() instanceof MemberSelectExpressionTree select) {
      receiver = select.expression().symbolType().symbol();
    } else {
      Tree enclosing = call.parent();
      while (enclosing != null && !(enclosing instanceof ClassTree)) {
        enclosing = enclosing.parent();
      }
      receiver = enclosing instanceof ClassTree type ? type.symbol() : null;
    }
    return receiver instanceof JTypeSymbol type && !type.isUnknown() && type.type().isSubtypeOf(owner.type().erasure()) ? type : owner;
  }

  /** A library method's parameter types are erased; the declared one carries the type arguments the erased one cannot compare with. */
  private static boolean declaresParameterizedParameter(JMethodSymbol method, int index) {
    List<com.google.gson.JsonObject> declared = method.sema.substitution().declaredParameters(method);
    return index < declared.size() && declared.get(index).get("args") instanceof com.google.gson.JsonArray args && !args.isEmpty();
  }

  /**
   * Whether the call, with the cast argument typed as its operand, is still resolved to {@code method} by the strict and loose
   * phases. Like ECJ, the other reference casts among the arguments are dropped with it.
   */
  private static boolean resolvesWithoutCast(Symbol.MethodSymbol method, List<Symbol.MethodSymbol> candidates, Arguments arguments, Tree cast) {
    List<Type> types = typesWithoutCasts(arguments, cast);
    if (types == null) {
      return false;
    }
    for (int phase = 0; phase < 2; phase++) {
      int current = phase;
      List<Symbol.MethodSymbol> applicable = candidates.stream().filter(candidate -> OverloadRanking.applicable(candidate, types, current)).toList();
      if (!applicable.isEmpty()) {
        return applicable.stream().anyMatch(candidate -> sameParameters(candidate, method))
          && applicable.stream().allMatch(other -> sameParameters(other, method) || (OverloadRanking.moreSpecific(method, other) && !OverloadRanking.moreSpecific(other, method)));
      }
    }
    return false;
  }

  /** The argument types with the casts dropped, or null when one is not known or the checked cast is of a null argument. */
  @CheckForNull
  private static List<Type> typesWithoutCasts(Arguments arguments, Tree cast) {
    List<Type> types = new ArrayList<>();
    for (Tree written : arguments) {
      ExpressionTree expression = ExpressionUtils.skipParentheses((ExpressionTree) written);
      if (expression instanceof TypeCastTree typeCast && (written == cast || isReferenceCast(typeCast))) {
        if (written == cast && typeCast.expression().symbolType().isNullType()) {
          // the compiler tolerates a cast of a null argument
          return null;
        }
        expression = typeCast.expression();
      }
      Type type = expression.symbolType();
      if (type.isUnknown() || expression instanceof LambdaExpressionTree || expression instanceof MethodReferenceTree) {
        return null;
      }
      types.add(type);
    }
    return types;
  }

  private static boolean isReferenceCast(TypeCastTree cast) {
    Type operand = cast.expression().symbolType();
    return !cast.symbolType().isPrimitive() && !operand.isPrimitive() && !operand.isNullType();
  }

  private static boolean sameParameters(Symbol.MethodSymbol first, Symbol.MethodSymbol second) {
    List<Type> left = first.parameterTypes();
    List<Type> right = second.parameterTypes();
    for (int i = 0; i < left.size(); i++) {
      if (!left.get(i).erasure().fullyQualifiedName().equals(right.get(i).erasure().fullyQualifiedName())) {
        return false;
      }
    }
    return left.size() == right.size();
  }

  /** The declared return type of the method a return statement belongs to; none inside a lambda. */
  private static java.util.Optional<Type> returnedAs(Tree statement) {
    Tree enclosing = statement.parent();
    while (!(enclosing instanceof MethodTree) && !(enclosing instanceof LambdaExpressionTree)
      && !(enclosing instanceof ClassTree)) {
      enclosing = enclosing.parent();
    }
    if (enclosing instanceof MethodTree method && method.returnType() != null) {
      return java.util.Optional.of(method.returnType().symbolType());
    }
    return java.util.Optional.empty();
  }

  /** The result type of an expression lambda whose target type does not depend on inferring the call it is passed to. */
  private static java.util.Optional<Type> lambdaResult(LambdaExpressionTree lambda) {
    Symbol.MethodSymbol method = lambda.symbol();
    if (method == null || method.isUnknown()) {
      return java.util.Optional.empty();
    }
    if (lambda.parent() instanceof Arguments arguments
      && (isGenericCall(arguments) || soleParameterType(arguments, lambda).isEmpty())) {
      return java.util.Optional.empty();
    }
    return java.util.Optional.of(method.returnType().type());
  }

  private static boolean isGenericCall(Arguments arguments) {
    Symbol.MethodSymbol method = calledMethod(arguments);
    return method == null || method.isParametrizedMethod() || method.owner().type().isParameterized();
  }

  @CheckForNull
  private static Symbol.MethodSymbol calledMethod(Arguments arguments) {
    if (arguments.parent() instanceof MethodInvocationTree call) {
      return call.methodSymbol();
    }
    return arguments.parent() instanceof NewClassTree creation ? creation.methodSymbol() : null;
  }

  /** A primitive cast changes the value unless it is an identity or widening conversion of the operand; a reference cast never does. */
  static boolean castKeepsValue(Type operand, Type cast, Substitution substitution) {
    return !cast.isPrimitive() || isAssignable(operand, cast, substitution);
  }

  /** Whether a value of type {@code from} is assignable to {@code to} without a cast, boxing and unboxing included. */
  static boolean isAssignable(Type from, Type to, Substitution substitution) {
    if (from.isPrimitive() && to.isPrimitive()) {
      String fromName = from.fullyQualifiedName();
      String toName = to.fullyQualifiedName();
      return fromName.equals(toName) || (NUMERIC_RANK.containsKey(fromName) && NUMERIC_RANK.containsKey(toName) && isWidening(fromName, toName));
    }
    if (from.isPrimitive()) {
      Type boxed = from.primitiveWrapperType();
      return boxed != null && boxed.isSubtypeOf(to);
    }
    if (to.isPrimitive()) {
      Type unboxed = from.primitiveType();
      return unboxed != null && isAssignable(unboxed, to, substitution);
    }
    return from.isSubtypeOf(to) && substitution.preservesArguments(from, to);
  }

  /** The type as the compiler prints it: type arguments included, without spaces between them. */
  static String displayName(Type type) {
    if (type.isNullType()) {
      return "null";
    }
    if (type.isArray()) {
      return displayName(((Type.ArrayType) type).elementType()) + "[]";
    }
    if (type.isParameterized()) {
      return memberName(type.erasure()) + type.typeArguments().stream().map(CastChecks::displayName).collect(java.util.stream.Collectors.joining(",", "<", ">"));
    }
    return memberName(type);
  }

  /**
   * The bounds of an intersection type in the order the compiler keeps them: as written when the first one is a class,
   * otherwise sorted by qualified name.
   */
  static String intersectionName(List<Type> bounds) {
    List<Type> ordered = new ArrayList<>(bounds);
    if (!isClassType(ordered.get(0))) {
      ordered.sort(java.util.Comparator.comparing(CastChecks::readableName));
    }
    return ordered.stream().map(CastChecks::displayName).collect(java.util.stream.Collectors.joining(" & "));
  }

  private static boolean isClassType(Type type) {
    return type.isClass() && !type.symbol().isInterface();
  }

  private static String readableName(Type type) {
    if (type.isParameterized()) {
      return readableName(type.erasure()) + type.typeArguments().stream().map(CastChecks::readableName).collect(java.util.stream.Collectors.joining(",", "<", ">"));
    }
    return type.isTypeVar() ? type.name() : type.fullyQualifiedName().replace('$', '.');
  }

  /**
   * A member type is spelled with its enclosing types, as the compiler does in its messages. A local type starts its own
   * spelling, and an anonymous one has none.
   */
  private static String memberName(Type type) {
    String fqn = type.fullyQualifiedName();
    if (fqn.indexOf('$') < 0 || type.isTypeVar() || (type instanceof JType jType && jType.isWildcard())) {
      return type.name();
    }
    List<String> names = new ArrayList<>();
    for (String segment : fqn.substring(fqn.lastIndexOf('.') + 1).split("\\$")) {
      String name = LEADING_DIGITS.matcher(segment).replaceFirst("");
      if (name.length() != segment.length()) {
        names.clear();
      }
      names.add(name);
    }
    return String.join(".", names);
  }

  /** Whether the cast is the operand of another cast that the operand's own type cannot reach without it. */
  static boolean changesTypeFor(TypeCastTree cast, Type operand, Substitution substitution) {
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree) {
      parent = parent.parent();
    }
    if (!(parent instanceof TypeCastTree outer)) {
      return false;
    }
    Type target = outer.type().symbolType();
    return target.isParameterized() && operand.isParameterized()
      && !substitution.preservesArguments(operand, target) && !substitution.preservesArguments(target, operand);
  }

  /** The extra bounds of an intersection cast also have to hold for the operand. */
  static boolean satisfiesBounds(TypeCastTree cast, Type operand) {
    return cast.bounds().stream().allMatch(bound -> !bound.symbolType().isUnknown() && operand.isSubtypeOf(bound.symbolType()));
  }

  /** The declared type of the variable the cast initializes or is assigned to. */
  static java.util.Optional<Type> assignedTo(TypeCastTree cast) {
    Tree child = cast;
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree) {
      child = parent;
      parent = parent.parent();
    }
    if (parent instanceof VariableTree variable && variable.initializer() == child
      && !(variable.type() instanceof VarTypeTree)) {
      return java.util.Optional.of(variable.type().symbolType());
    }
    if (parent instanceof AssignmentExpressionTree assignment && assignment.is(Tree.Kind.ASSIGNMENT) && assignment.expression() == child) {
      return java.util.Optional.of(assignment.variable().symbolType());
    }
    if (parent instanceof Arguments arguments) {
      return soleParameterType(arguments, child);
    }
    if (parent instanceof ReturnStatementTree) {
      return returnedAs(parent);
    }
    if (parent instanceof LambdaExpressionTree lambda && lambda.body() == child) {
      return lambdaResult(lambda);
    }
    return java.util.Optional.empty();
  }

  static String castMessage(ExpressionTree cast) {
    return "Unnecessary cast from " + displayName(((TypeCastTree) cast).expression().symbolType()) + " to " + displayName(cast.symbolType());
  }

  /** Whether the operand is {@code new Type<>(..)}: its type arguments are inferred, so converting it to a parameterized type is unchecked. */
  static boolean isDiamondCreation(ExpressionTree tree) {
    ExpressionTree expression = tree;
    while (expression instanceof ParenthesizedTree parenthesized) {
      expression = parenthesized.expression();
    }
    return expression instanceof NewClassTree creation && creation.identifier() instanceof org.sonar.plugins.java.api.tree.ParameterizedTypeTree parameterized
      && parameterized.typeArguments().isEmpty();
  }

  static boolean isWideningPrimitiveCast(ExpressionTree tree) {
    if (!(tree instanceof TypeCastTree cast)) {
      return false;
    }
    String from = cast.expression().symbolType().fullyQualifiedName();
    String to = cast.type().symbolType().fullyQualifiedName();
    return NUMERIC_RANK.containsKey(from) && NUMERIC_RANK.containsKey(to) && (from.equals(to) || isWidening(from, to));
  }

  private static boolean isWidening(String from, String to) {
    if ("char".equals(to)) {
      return false;
    }
    if ("char".equals(from)) {
      return NUMERIC_RANK.get(to) >= NUMERIC_RANK.get("int");
    }
    return NUMERIC_RANK.get(from) < NUMERIC_RANK.get(to);
  }

  /** The type the operand has once its cast is dropped, or null when the operand is not a numeric primitive. */
  static String promotionInput(ExpressionTree operand, boolean dropCast) {
    Type type = dropCast ? ((TypeCastTree) operand).expression().symbolType() : operand.symbolType();
    String name = type.fullyQualifiedName();
    return NUMERIC_RANK.containsKey(name) ? name : null;
  }

  static boolean sameOperandTypes(Tree.Kind kind, String leftWithout, String rightWithout, ExpressionTree left, ExpressionTree right) {
    String leftWith = left.symbolType().fullyQualifiedName();
    String rightWith = right.symbolType().fullyQualifiedName();
    if (kind == Tree.Kind.LEFT_SHIFT || kind == Tree.Kind.RIGHT_SHIFT || kind == Tree.Kind.UNSIGNED_RIGHT_SHIFT) {
      return unaryPromoted(leftWith).equals(unaryPromoted(leftWithout)) && unaryPromoted(rightWith).equals(unaryPromoted(rightWithout));
    }
    return binaryPromoted(leftWith, rightWith).equals(binaryPromoted(leftWithout, rightWithout));
  }

  private static String unaryPromoted(String type) {
    return NUMERIC_RANK.get(type) < NUMERIC_RANK.get("int") ? "int" : type;
  }

  private static String binaryPromoted(String left, String right) {
    String a = unaryPromoted(left);
    String b = unaryPromoted(right);
    return NUMERIC_RANK.get(a) >= NUMERIC_RANK.get(b) ? a : b;
  }
}
