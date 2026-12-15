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

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import org.sonar.check.Rule;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.JavaVersion;
import org.sonar.plugins.java.api.JavaVersionAwareVisitor;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.Arguments;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.ConditionalExpressionTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.ParenthesizedTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypeCastTree;
import org.sonar.plugins.java.api.tree.TypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;

@Rule(key = "S2143")
public class DateAndTimesCheck extends IssuableSubscriptionVisitor implements JavaVersionAwareVisitor {

  private static final String MESSAGE = "Use the \"java.time\" API for date and time.";
  private static final Set<String> LEGACY_TYPES = Set.of(
    "java.util.Date", "java.util.Calendar", "java.util.Calendar$Builder", "java.util.GregorianCalendar", "java.text.DateFormat", "java.text.SimpleDateFormat");

  @Override
  public boolean isCompatibleWithJavaVersion(JavaVersion version) {
    return version.isJava8Compatible();
  }

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.VARIABLE, Tree.Kind.METHOD, Tree.Kind.NEW_CLASS, Tree.Kind.METHOD_INVOCATION);
  }

  @Override
  public void visitNode(Tree tree) {
    if (context.getSemanticModel() == null) {
      return;
    }
    switch (tree) {
      case VariableTree variable -> checkVariable(variable);
      case MethodTree method -> checkReturnType(method);
      case NewClassTree creation -> checkConstructor(creation);
      case MethodInvocationTree invocation -> checkFactory(invocation);
      default -> {
        // Do nothing
      }
    }
  }

  private void checkVariable(VariableTree variable) {
    Tree parent = variable.parent();
    if (parent.is(Tree.Kind.LAMBDA_EXPRESSION) && variable.type().is(Tree.Kind.INFERED_TYPE, Tree.Kind.VAR_TYPE)) {
      return;
    }
    if (parent instanceof MethodTree method && method.is(Tree.Kind.METHOD) && !Boolean.FALSE.equals(method.isOverriding())) {
      return;
    }
    if (shouldReportVariable(variable)) {
      reportIssue(variable.simpleName(), MESSAGE);
    }
  }

  private static boolean shouldReportVariable(VariableTree variable) {
    Symbol symbol = variable.symbol();
    return containsLegacyType(symbol.type()) && !isFromExternalApi(variable.initializer())
      && symbol.usages().stream().noneMatch(DateAndTimesCheck::isUsedWithExternalApi);
  }

  private void checkReturnType(MethodTree method) {
    TypeTree returnType = method.returnType();
    if (returnType != null && containsLegacyType(returnType.symbolType()) && Boolean.FALSE.equals(method.isOverriding())) {
      reportIssue(returnType, MESSAGE);
    }
  }

  private void checkConstructor(NewClassTree creation) {
    SyntaxToken newKeyword = creation.newKeyword();
    SyntaxToken closeParen = creation.arguments().closeParenToken();
    if (newKeyword != null && closeParen != null && isLegacyType(creation.identifier().symbolType()) && shouldReportCreation(creation)) {
      reportIssue(newKeyword, closeParen, MESSAGE);
    }
  }

  private void checkFactory(MethodInvocationTree invocation) {
    Symbol.MethodSymbol method = invocation.methodSymbol();
    if (!method.isUnknown() && method.isStatic() && isLegacyApi(method) && isLegacyType(invocation.symbolType()) && shouldReportCreation(invocation)) {
      reportIssue(invocation, MESSAGE);
    }
  }

  private static boolean shouldReportCreation(ExpressionTree creation) {
    ExpressionTree value = enclosingValue(creation);
    Tree parent = value.parent();
    if ((parent instanceof VariableTree variable && variable.initializer() == value)
      || (parent instanceof AssignmentExpressionTree assignment && assignment.is(Tree.Kind.ASSIGNMENT) && assignment.expression() == value)) {
      return false;
    }
    return !isRequiredByExternalApi(value) && !isLegacyVariableInitializer(value);
  }

  private static boolean isLegacyVariableInitializer(ExpressionTree value) {
    while (value.parent() instanceof MemberSelectExpressionTree select && select.expression() == value
      && select.parent() instanceof MethodInvocationTree invocation && invocation.methodSelect() == select
      && isLegacyType(invocation.symbolType()) && isLegacyApi(invocation.methodSymbol())) {
      value = enclosingValue(invocation);
    }
    return value.parent() instanceof VariableTree variable && variable.initializer() == value && containsLegacyType(variable.symbol().type());
  }

  private static boolean isUsedWithExternalApi(IdentifierTree usage) {
    ExpressionTree reference = usage.parent() instanceof MemberSelectExpressionTree select && select.identifier() == usage ? select : usage;
    ExpressionTree value = enclosingValue(reference);
    if (value.parent() instanceof AssignmentExpressionTree assignment && assignment.is(Tree.Kind.ASSIGNMENT) && assignment.variable() == value) {
      return isFromExternalApi(assignment.expression());
    }
    return isRequiredByExternalApi(value);
  }

  private static boolean isFromExternalApi(@Nullable ExpressionTree expression) {
    if (expression == null) {
      return false;
    }
    return switch (ExpressionUtils.skipParentheses(expression)) {
      case TypeCastTree cast -> isFromExternalApi(cast.expression());
      case ConditionalExpressionTree conditional -> isFromExternalApi(conditional.trueExpression()) || isFromExternalApi(conditional.falseExpression());
      case MethodInvocationTree invocation -> {
        Symbol.MethodSymbol method = invocation.methodSymbol();
        Type resultType = invocation.symbolType();
        yield method.isUnknown() || resultType.isUnknown()
          || (!isLegacyApi(method) && isLegacyReturnType(resultType) && isLegacyReturnType(declaredMethod(method).returnType().type()));
      }
      default -> false;
    };
  }

  private static boolean isLegacyReturnType(Type type) {
    return containsLegacyType(type) || LEGACY_TYPES.stream().anyMatch(type::isSubtypeOf);
  }

  private static ExpressionTree enclosingValue(ExpressionTree expression) {
    ExpressionTree value = expression;
    while (value.parent() instanceof ParenthesizedTree
      || (value.parent() instanceof TypeCastTree cast && cast.expression() == value)
      || (value.parent() instanceof ConditionalExpressionTree conditional && conditional.condition() != value)) {
      value = (ExpressionTree) value.parent();
    }
    return value;
  }

  private static boolean isRequiredByExternalApi(ExpressionTree argument) {
    if (!(argument.parent() instanceof Arguments arguments)) {
      return false;
    }
    Symbol.MethodSymbol target = switch (arguments.parent()) {
      case MethodInvocationTree invocation -> invocation.methodSymbol();
      case NewClassTree creation -> creation.methodSymbol();
      default -> null;
    };
    return target != null && (target.isUnknown() || (!isLegacyApi(target) && requiresLegacyType(target, arguments, argument)));
  }

  private static boolean requiresLegacyType(Symbol.MethodSymbol target, Arguments arguments, ExpressionTree argument) {
    List<Type> parameters = declaredMethod(target).parameterTypes();
    int index = arguments.indexOf(argument);
    int last = parameters.size() - 1;
    boolean varargs = target.isVarArgsMethod();
    if (index < 0 || last < 0 || (varargs ? (arguments.size() < last) : (arguments.size() != parameters.size()))) {
      return false;
    }
    Type argumentType = argument.symbolType();
    Type parameter = parameters.get(Math.min(index, last));
    if (varargs && index >= last && parameter.isArray()
      && (arguments.size() != parameters.size() || !argumentType.isSubtypeOf(parameter.erasure()))) {
      parameter = ((Type.ArrayType) parameter).elementType();
    }
    return containsLegacyType(parameter) && argumentType.isSubtypeOf(parameter.erasure());
  }

  private static Symbol.MethodSymbol declaredMethod(Symbol.MethodSymbol method) {
    MethodTree declaration = method.declaration();
    if (declaration != null) {
      return declaration.symbol();
    }
    Type owner = method.owner().type();
    if (method.isParametrizedMethod() || owner.isParameterized()) {
      return owner.erasure().symbol().lookupSymbols(method.name()).stream()
        .filter(Symbol.MethodSymbol.class::isInstance)
        .map(Symbol.MethodSymbol.class::cast)
        .filter(candidate -> candidate.signature().equals(method.signature()))
        .findFirst()
        .orElse(method);
    }
    return method;
  }

  private static boolean isLegacyApi(Symbol.MethodSymbol method) {
    Symbol.TypeSymbol owner = method.enclosingClass();
    return owner != null && isLegacyType(owner.outermostClass().type());
  }

  private static boolean isLegacyType(Type type) {
    return LEGACY_TYPES.stream().anyMatch(type::is);
  }

  private static boolean containsLegacyType(Type type) {
    return containsLegacyType(type, new HashSet<>());
  }

  private static boolean containsLegacyType(Type type, Set<Type> visited) {
    if (type.isUnknown()) {
      return false;
    }
    if (type.isArray()) {
      return containsLegacyType(((Type.ArrayType) type).elementType(), visited);
    }
    if (isLegacyType(type)) {
      return true;
    }
    List<Type> arguments = type.typeArguments();
    List<Type> bounds = type.bounds();
    if ((arguments.isEmpty() && bounds.isEmpty()) || !visited.add(type)) {
      return false;
    }
    return arguments.stream().anyMatch(argument -> containsLegacyType(argument, visited))
      || bounds.stream().anyMatch(bound -> containsLegacyType(bound, visited));
  }
}
