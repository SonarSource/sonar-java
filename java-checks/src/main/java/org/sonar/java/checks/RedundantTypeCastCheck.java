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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.CheckForNull;
import org.sonar.check.Rule;
import org.sonar.java.checks.helpers.NumericConversionUtils;
import org.sonar.java.checks.helpers.QuickFixHelper;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.java.reporting.AnalyzerMessage;
import org.sonar.java.reporting.JavaQuickFix;
import org.sonar.java.reporting.JavaTextEdit;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.Arguments;
import org.sonar.plugins.java.api.tree.ArrayAccessExpressionTree;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.BinaryExpressionTree;
import org.sonar.plugins.java.api.tree.BlockTree;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.ParenthesizedTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypeCastTree;
import org.sonar.plugins.java.api.tree.VarTypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;

import static org.sonar.java.model.ExpressionUtils.skipParenthesesUpwards;

@Rule(key = "S1905")
public class RedundantTypeCastCheck extends IssuableSubscriptionVisitor {

  private static final Map<String, Integer> NUMERIC_RANK = Map.of(
    "byte", 0, "short", 1, "char", 1, "int", 2, "long", 3, "float", 4, "double", 5);

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.TYPE_CAST);
  }

  @Override
  public void visitNode(Tree tree) {
    TypeCastTree typeCastTree = (TypeCastTree) tree;
    Type cast = typeCastTree.type().symbolType();
    if (isUnnecessaryCast(typeCastTree)) {
      String newType = cast.erasure().name();
      QuickFixHelper.newIssue(context)
        .forRule(this)
        .onRange(typeCastTree.openParenToken(), typeCastTree.closeParenToken())
        .withMessage("Remove this unnecessary cast to \"%s\".", newType)
        .withQuickFix(() ->
          JavaQuickFix.newQuickFix("Remove the cast to \"%s\"", newType)
            .addTextEdit(JavaTextEdit.removeTextSpan(
              AnalyzerMessage.textSpanBetween(
                typeCastTree.openParenToken(), true,
                typeCastTree.expression(), false)))
            .build())
        .report();
    }
  }

  public static Tree skipParentheses(Tree tree) {
    if (tree instanceof ExpressionTree expressionTree) {
      return ExpressionUtils.skipParentheses(expressionTree);
    }
    return tree;
  }

  private static boolean isUnnecessaryCast(TypeCastTree typeCastTree) {
    ExpressionTree castOperand = ExpressionUtils.skipParentheses(typeCastTree.expression());
    if (!castOperand.is(Tree.Kind.PLUS, Tree.Kind.MINUS, Tree.Kind.MULTIPLY, Tree.Kind.DIVIDE)
      && NumericConversionUtils.isPotentiallyLossyWideningConversion(castOperand, typeCastTree.type().symbolType())) {
      return false;
    }
    if (castOperand.is(Tree.Kind.LAMBDA_EXPRESSION, Tree.Kind.METHOD_REFERENCE)) {
      return false;
    }
    if (castOperand.is(Tree.Kind.NULL_LITERAL)) {
      Tree parentTree = skipParentheses(typeCastTree.parent());
      return !parentTree.is(Tree.Kind.ARGUMENTS);
    }
    if (isMethodInvocationReceiverOfGetClass(typeCastTree)) {
      return false;
    }
    return isRedundantCast(typeCastTree) || isRedundantBinaryPromotionCast(typeCastTree);
  }

  private static boolean isRedundantCast(TypeCastTree tree) {
    Type cast = tree.type().symbolType();
    Type operand = tree.expression().symbolType();
    if (cast.isUnknown() || operand.isUnknown()) {
      return false;
    }
    boolean widening = operand.isSubtypeOf(cast)
      && satisfiesBounds(tree, operand)
      && preservesArguments(operand, cast)
      && !changesTypeFor(tree, operand)
      && !isResultOfArgumentLambda(tree);
    boolean rawErasureCast = elementType(cast).isRawType() && !elementType(operand).isRawType();
    boolean identity = widening && !rawErasureCast && cast.equals(operand);
    boolean acceptedAsIs = !changesTypeFor(tree, operand)
      && satisfiesBounds(tree, operand)
      && castKeepsValue(operand, cast)
      && assignedTo(tree, operand)
        .filter(target -> !target.isUnknown()
          && (!cast.isPrimitive() || target.isPrimitive())
          && isAssignable(operand, target))
        .isPresent();
    return identity
      || acceptedAsIs
      || isRedundantReceiverCast(tree, operand, cast, rawErasureCast)
      || (widening && cast.isArray() && isIndexedArrayRead(tree));
  }

  private static boolean isRedundantReceiverCast(TypeCastTree tree, Type operand, Type cast, boolean rawErasureCast) {
    if (cast.isPrimitive() || operand.isPrimitive() || rawErasureCast || !satisfiesBounds(tree, operand)) {
      return false;
    }
    Tree child = tree;
    Tree parent = tree.parent();
    while (parent instanceof ParenthesizedTree) {
      child = parent;
      parent = parent.parent();
    }
    if (!(parent instanceof MemberSelectExpressionTree memberSelect)
      || memberSelect.expression() != child
      || !(memberSelect.parent() instanceof MethodInvocationTree call)) {
      return false;
    }
    Symbol.MethodSymbol method = call.methodSymbol();
    if (method.isUnknown() || method.isStatic() || method.isPrivate() || method.isVarArgsMethod()
      || !(method.owner() instanceof Symbol.TypeSymbol owner)) {
      return false;
    }
    Type ownerType = owner.type();
    if (!operand.isSubtypeOf(ownerType) || !preservesArguments(operand, ownerType)) {
      return false;
    }
    return operand.isSubtypeOf(cast) && countSameArityOverloads(operand, method.name(), call.arguments().size()) == 1;
  }

  private static boolean isRedundantBinaryPromotionCast(TypeCastTree tree) {
    if (!isWideningPrimitiveCast(tree)) {
      return false;
    }
    Tree parent = skipParenthesesUpwards(tree.parent());
    if (parent instanceof AssignmentExpressionTree assignment && isNumericCompoundAssignment(assignment)) {
      String lhsType = assignment.variable().symbolType().fullyQualifiedName();
      String castType = tree.type().symbolType().fullyQualifiedName();
      String operandType = tree.expression().symbolType().fullyQualifiedName();
      return NUMERIC_RANK.containsKey(lhsType)
        && binaryPromoted(lhsType, castType).equals(binaryPromoted(lhsType, operandType));
    }
    if (!(parent instanceof BinaryExpressionTree binary)) {
      return false;
    }
    ExpressionTree left = ExpressionUtils.skipParentheses(binary.leftOperand());
    ExpressionTree right = ExpressionUtils.skipParentheses(binary.rightOperand());
    boolean leftCast = isWideningPrimitiveCast(left);
    boolean rightCast = isWideningPrimitiveCast(right);
    String leftType = promotionInput(left, leftCast);
    String rightType = promotionInput(right, rightCast);
    return leftType != null && rightType != null && sameOperandTypes(binary.kind(), leftType, rightType, left, right);
  }

  private static boolean isNumericCompoundAssignment(AssignmentExpressionTree assignment) {
    return assignment.is(
      Tree.Kind.PLUS_ASSIGNMENT,
      Tree.Kind.MINUS_ASSIGNMENT,
      Tree.Kind.MULTIPLY_ASSIGNMENT,
      Tree.Kind.DIVIDE_ASSIGNMENT,
      Tree.Kind.REMAINDER_ASSIGNMENT,
      Tree.Kind.AND_ASSIGNMENT,
      Tree.Kind.OR_ASSIGNMENT,
      Tree.Kind.XOR_ASSIGNMENT
    );
  }

  private static boolean isMethodInvocationReceiverOfGetClass(TypeCastTree typeCastTree) {
    Tree parent = skipParenthesesUpwards(typeCastTree.parent());
    return parent instanceof MemberSelectExpressionTree memberSelect
      && "getClass".equals(memberSelect.identifier().name())
      && memberSelect.parent() instanceof MethodInvocationTree methodInvocation
      && methodInvocation.arguments().isEmpty();
  }

  private static boolean isResultOfArgumentLambda(TypeCastTree cast) {
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree || parent instanceof ReturnStatementTree) {
      parent = parent.parent();
    }
    if (parent instanceof BlockTree) {
      parent = parent.parent();
    }
    return parent instanceof LambdaExpressionTree lambda && lambda.parent() instanceof Arguments;
  }

  private static Type elementType(Type type) {
    Type element = type;
    while (element.isArray()) {
      element = ((Type.ArrayType) element).elementType();
    }
    return element;
  }

  private static boolean isIndexedArrayRead(TypeCastTree cast) {
    Tree child = cast;
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree) {
      child = parent;
      parent = parent.parent();
    }
    if (!(parent instanceof ArrayAccessExpressionTree access) || access.expression() != child) {
      return false;
    }
    Tree accessParent = skipParenthesesUpwards(access.parent());
    return !(accessParent instanceof AssignmentExpressionTree assignment && assignment.variable() == access);
  }

  private static boolean satisfiesBounds(TypeCastTree cast, Type operand) {
    return cast.bounds().stream().allMatch(bound -> !bound.symbolType().isUnknown() && operand.isSubtypeOf(bound.symbolType()));
  }

  private static boolean changesTypeFor(TypeCastTree cast, Type operand) {
    Tree parent = skipParenthesesUpwards(cast.parent());
    if (!(parent instanceof TypeCastTree outer)) {
      return false;
    }
    Type target = outer.type().symbolType();
    return target.isParameterized() && operand.isParameterized()
      && !preservesArguments(operand, target) && !preservesArguments(target, operand);
  }

  private static boolean castKeepsValue(Type operand, Type cast) {
    return !cast.isPrimitive() || isAssignable(operand, cast);
  }

  private static boolean isAssignable(Type from, Type to) {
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
      return unboxed != null && isAssignable(unboxed, to);
    }
    return from.isSubtypeOf(to) && preservesArguments(from, to);
  }

  private static boolean preservesArguments(Type from, Type to) {
    if (from.isArray() && to.isArray()) {
      return preservesArguments(((Type.ArrayType) from).elementType(), ((Type.ArrayType) to).elementType());
    }
    if (!to.isParameterized()) {
      return true;
    }
    String targetFqn = to.erasure().fullyQualifiedName();
    Type aligned = findSuperType(from, targetFqn);
    if (aligned == null || !aligned.isParameterized() || aligned.typeArguments().size() != to.typeArguments().size()) {
      return false;
    }
    for (int i = 0; i < to.typeArguments().size(); i++) {
      Type written = to.typeArguments().get(i);
      if (!isWildcard(written) && !written.equals(aligned.typeArguments().get(i))) {
        return false;
      }
    }
    return true;
  }

  @CheckForNull
  private static Type findSuperType(Type from, String targetFqn) {
    if (from.erasure().fullyQualifiedName().equals(targetFqn)) {
      return from;
    }
    for (Type superType : from.symbol().superTypes()) {
      if (superType.erasure().fullyQualifiedName().equals(targetFqn)) {
        return superType;
      }
    }
    return null;
  }

  private static boolean isWildcard(Type type) {
    String name = type.name();
    return "?".equals(name) || name.startsWith("? ");
  }

  private static Optional<Type> assignedTo(TypeCastTree cast, Type operand) {
    Tree child = cast;
    Tree parent = cast.parent();
    while (parent instanceof ParenthesizedTree) {
      child = parent;
      parent = parent.parent();
    }
    if (parent instanceof VariableTree variable && variable.initializer() == child
      && !(variable.type() instanceof VarTypeTree)) {
      return Optional.of(variable.type().symbolType());
    }
    if (parent instanceof AssignmentExpressionTree assignment && assignment.is(Tree.Kind.ASSIGNMENT) && assignment.expression() == child) {
      return Optional.of(assignment.variable().symbolType());
    }
    if (parent instanceof Arguments arguments) {
      return soleParameterType(arguments, child, operand);
    }
    if (parent instanceof ReturnStatementTree) {
      return returnedAs(parent);
    }
    if (parent instanceof LambdaExpressionTree lambda && lambda.body() == child) {
      return lambdaResult(lambda);
    }
    return Optional.empty();
  }

  private static Optional<Type> soleParameterType(Arguments arguments, Tree argument, @CheckForNull Type operand) {
    Symbol.MethodSymbol method = calledMethod(arguments);
    int index = arguments.indexOf(argument);
    if (method == null || method.isUnknown() || index < 0 || index >= method.parameterTypes().size()
      || method.isVarArgsMethod() || !(method.owner() instanceof Symbol.TypeSymbol owner)) {
      return Optional.empty();
    }
    Type startType = receiverType(arguments, owner);
    List<Symbol.MethodSymbol> overloads = sameArityOverloads(startType, method.name(), arguments.size());
    if (isGenericCall(arguments)) {
      if (distinctErasedSignatures(overloads) != 1) {
        return Optional.empty();
      }
      if (method.isParametrizedMethod()
        && overloads.stream().anyMatch(candidate -> containsTypeVariable(candidate.parameterTypes().get(index)))) {
        return Optional.empty();
      }
      Type resolvedParam = method.parameterTypes().get(index);
      return containsTypeVariable(resolvedParam) ? Optional.empty() : Optional.of(resolvedParam);
    }
    long applicable = operand == null
      ? distinctErasedSignatures(overloads)
      : distinctErasedSignatures(overloads.stream()
        .filter(candidate -> isApplicableParameter(operand, candidate.parameterTypes().get(index)))
        .toList());
    return applicable == 1
      ? Optional.of(method.parameterTypes().get(index))
      : Optional.empty();
  }

  private static boolean isApplicableParameter(Type operand, Type parameterType) {
    return isAssignable(operand, containsTypeVariable(parameterType) ? parameterType.erasure() : parameterType);
  }

  private static boolean containsTypeVariable(Type type) {
    if (type.isTypeVar()) {
      return true;
    }
    if (type.isArray()) {
      return containsTypeVariable(((Type.ArrayType) type).elementType());
    }
    return type.isParameterized() && type.typeArguments().stream().anyMatch(RedundantTypeCastCheck::containsTypeVariable);
  }

  private static List<Symbol.MethodSymbol> sameArityOverloads(Type startType, String methodName, int arity) {
    return Stream.concat(Stream.of(startType), startType.symbol().superTypes().stream())
      .map(Type::symbol)
      .flatMap(type -> type.lookupSymbols(methodName).stream())
      .filter(member -> member.isMethodSymbol() && ((Symbol.MethodSymbol) member).parameterTypes().size() == arity)
      .map(Symbol.MethodSymbol.class::cast)
      .toList();
  }

  private static long distinctErasedSignatures(List<Symbol.MethodSymbol> methods) {
    return methods.stream()
      .map(member -> member.parameterTypes().stream().map(parameter -> parameter.erasure().fullyQualifiedName()).toList())
      .distinct()
      .count();
  }

  private static long countSameArityOverloads(Type startType, String methodName, int arity) {
    return distinctErasedSignatures(sameArityOverloads(startType, methodName, arity));
  }

  private static Type receiverType(Arguments arguments, Symbol.TypeSymbol owner) {
    if (!(arguments.parent() instanceof MethodInvocationTree call)) {
      return owner.type();
    }
    if (call.methodSelect() instanceof MemberSelectExpressionTree memberSelect) {
      Type receiver = memberSelect.expression().symbolType();
      return receiver.isUnknown() ? owner.type() : receiver;
    }
    Type ownerErasure = owner.type().erasure();
    for (Tree enclosing = call.parent(); enclosing != null; enclosing = enclosing.parent()) {
      if (enclosing instanceof ClassTree classTree) {
        Type enclosingType = classTree.symbol().type();
        if (!enclosingType.isUnknown() && enclosingType.isSubtypeOf(ownerErasure)) {
          return enclosingType;
        }
      }
    }
    return owner.type();
  }

  private static Optional<Type> returnedAs(Tree statement) {
    Tree enclosing = statement.parent();
    while (enclosing != null && !(enclosing instanceof MethodTree) && !(enclosing instanceof LambdaExpressionTree)
      && !(enclosing instanceof ClassTree)) {
      enclosing = enclosing.parent();
    }
    if (enclosing instanceof MethodTree method && method.returnType() != null) {
      return Optional.of(method.returnType().symbolType());
    }
    if (enclosing instanceof LambdaExpressionTree lambda) {
      return lambdaResult(lambda);
    }
    return Optional.empty();
  }

  private static Optional<Type> lambdaResult(LambdaExpressionTree lambda) {
    Symbol.MethodSymbol method = lambda.symbol();
    if (method == null || method.isUnknown()) {
      return Optional.empty();
    }
    if (lambda.parent() instanceof Arguments arguments
      && (isGenericCall(arguments) || soleParameterType(arguments, lambda, null).isEmpty())) {
      return Optional.empty();
    }
    return Optional.of(method.returnType().type());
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

  private static boolean isWideningPrimitiveCast(ExpressionTree tree) {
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

  @CheckForNull
  private static String promotionInput(ExpressionTree operand, boolean dropCast) {
    Type type = dropCast ? ((TypeCastTree) operand).expression().symbolType() : operand.symbolType();
    String name = type.fullyQualifiedName();
    return NUMERIC_RANK.containsKey(name) ? name : null;
  }

  private static boolean sameOperandTypes(Tree.Kind kind, String leftWithout, String rightWithout, ExpressionTree left, ExpressionTree right) {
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
