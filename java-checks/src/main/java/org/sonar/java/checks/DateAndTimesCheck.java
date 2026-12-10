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

import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.sonar.check.Rule;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.plugins.java.api.JavaFileScanner;
import org.sonar.plugins.java.api.JavaFileScannerContext;
import org.sonar.plugins.java.api.JavaVersion;
import org.sonar.plugins.java.api.JavaVersionAwareVisitor;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Symbol.MethodSymbol;
import org.sonar.plugins.java.api.semantic.Symbol.TypeSymbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.Arguments;
import org.sonar.plugins.java.api.tree.ArrayAccessExpressionTree;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.BinaryExpressionTree;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.ConditionalExpressionTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.ListTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.NewArrayTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.ParenthesizedTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.SwitchExpressionTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypeCastTree;
import org.sonar.plugins.java.api.tree.TypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;
import org.sonar.plugins.java.api.tree.YieldStatementTree;

@Rule(key = "S2143")
public class DateAndTimesCheck implements JavaFileScanner, JavaVersionAwareVisitor {

  private static final String MESSAGE = "Use the \"java.time\" API for date and time.";
  private static final Set<String> LEGACY_TYPES = Set.of(
    "java.util.Date", "java.util.Calendar", "java.util.GregorianCalendar", "java.sql.Date", "java.sql.Time",
    "java.text.DateFormat", "java.text.SimpleDateFormat");

  @Override
  public boolean isCompatibleWithJavaVersion(JavaVersion version) {
    return version.isJava8Compatible();
  }

  @Override
  public void scanFile(JavaFileScannerContext context) {
    new Scan(context).scan(context.getTree());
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
    return !(arguments.isEmpty() && bounds.isEmpty()) && visited.add(type)
      && Stream.concat(arguments.stream(), bounds.stream()).anyMatch(nested -> containsLegacyType(nested, visited));
  }

  private static boolean isExternalType(@Nullable TypeSymbol owner, Type declaringType) {
    return owner != null && !owner.isUnknown() && !declaringType.isUnknown()
      && !owner.type().erasure().equals(declaringType)
      && !isLegacyType(owner.type().erasure()) && !isLegacyType(owner.outermostClass().type());
  }

  private static Collection<Symbol> declaredMembers(Symbol member) {
    TypeSymbol owner = member.enclosingClass();
    return owner == null ? Set.of() : owner.type().erasure().symbol().lookupSymbols(member.name());
  }

  @Nullable
  private static MethodSymbol declaredMethod(MethodSymbol method) {
    return declaredMembers(method).stream()
      .filter(MethodSymbol.class::isInstance)
      .map(MethodSymbol.class::cast)
      .filter(candidate -> candidate.signature().equals(method.signature()))
      .findFirst().orElse(null);
  }

  private static boolean requiresLegacyType(MethodSymbol method, Arguments arguments, ExpressionTree argument) {
    if (method.isUnknown()) {
      return false;
    }
    List<Type> parameters = method.parameterTypes();
    int last = parameters.size() - 1;
    int index = arguments.indexOf(argument);
    boolean varargs = method.isVarArgsMethod();
    if (last < 0 || index < 0 || (varargs ? (arguments.size() < last) : (arguments.size() != parameters.size()))) {
      return false;
    }
    MethodSymbol declared = declaredMethod(method);
    if (declared == null) {
      return false;
    }
    int parameterIndex = Math.min(index, last);
    Type formal = declared.parameterTypes().get(parameterIndex);
    Type actual = parameters.get(parameterIndex);
    Type value = argument.symbolType();
    if (varargs && index >= last && actual.isArray() && !value.isSubtypeOf(actual)) {
      return formal.isArray() && containsLegacyType(((Type.ArrayType) formal).elementType())
        && value.isSubtypeOf(((Type.ArrayType) actual).elementType());
    }
    return containsLegacyType(formal) && value.isSubtypeOf(actual);
  }

  private static ExpressionTree enclosingParentheses(ExpressionTree expression) {
    while (expression.parent() instanceof ParenthesizedTree parent) {
      expression = parent;
    }
    return expression;
  }

  private static ExpressionTree reference(IdentifierTree usage) {
    if (usage.parent() instanceof MemberSelectExpressionTree select && select.identifier() == usage) {
      return enclosingParentheses(select);
    }
    return enclosingParentheses(usage);
  }

  private static boolean isPassedToExternalApi(ExpressionTree reference, Type declaringType) {
    if (!(reference.parent() instanceof Arguments args)) {
      return false;
    }
    MethodSymbol method = switch (args.parent()) {
      case MethodInvocationTree call -> call.methodSymbol();
      case NewClassTree creation -> creation.methodSymbol();
      case null, default -> null;
    };
    return method != null && isExternalType(method.enclosingClass(), declaringType) && requiresLegacyType(method, args, reference);
  }

  @Nullable
  private static ExpressionTree assignedValue(Tree reference) {
    if (reference.parent() instanceof AssignmentExpressionTree assignment && assignment.is(Tree.Kind.ASSIGNMENT) && assignment.variable() == reference) {
      return assignment.expression();
    }
    return null;
  }

  private static Symbol referencedSymbol(ExpressionTree expression) {
    if (expression instanceof IdentifierTree identifier) {
      return identifier.symbol();
    }
    if (expression instanceof MemberSelectExpressionTree select) {
      return select.identifier().symbol();
    }
    return Symbol.UNKNOWN_SYMBOL;
  }

  private static boolean isFromExternalApi(ExpressionTree value, Type declaringType, Type variableType) {
    ExpressionTree expression = ExpressionUtils.skipParentheses(value);
    if (!expression.symbolType().isSubtypeOf(variableType)) {
      return false;
    }
    if (expression instanceof MethodInvocationTree call) {
      MethodSymbol method = call.methodSymbol();
      if (method.isUnknown() || !isExternalType(method.enclosingClass(), declaringType)) {
        return false;
      }
      MethodSymbol declared = declaredMethod(method);
      return declared != null && containsLegacyType(declared.returnType().type());
    }
    Symbol field = referencedSymbol(expression);
    return field.isVariableSymbol() && !field.isUnknown() && field.owner() instanceof TypeSymbol owner
      && isExternalType(owner, declaringType)
      && declaredMembers(field).stream().anyMatch(member -> member.isVariableSymbol() && containsLegacyType(member.type()));
  }

  private static boolean isObtainedFromExternalApi(VariableTree variable, List<ExpressionTree> references, Type declaringType) {
    if (variable.symbol().isParameter()) {
      return false;
    }
    List<ExpressionTree> values = Stream.concat(Stream.ofNullable(variable.initializer()), references.stream().map(DateAndTimesCheck::assignedValue))
      .filter(Objects::nonNull)
      .filter(value -> !ExpressionUtils.isNullLiteral(value))
      .toList();
    return !values.isEmpty() && values.stream().allMatch(value -> isFromExternalApi(value, declaringType, variable.symbol().type()));
  }

  private static boolean isLegacyValue(ExpressionTree expression) {
    return switch (expression.kind()) {
      case IDENTIFIER, MEMBER_SELECT -> referencedSymbol(expression).isVariableSymbol() && containsLegacyType(expression.symbolType());
      case NEW_CLASS, NEW_ARRAY, METHOD_INVOCATION, ARRAY_ACCESS_EXPRESSION, TYPE_CAST -> containsLegacyType(expression.symbolType());
      default -> false;
    };
  }

  private static boolean expectsNonLegacyType(Type type) {
    return !type.isUnknown() && !type.isVoid() && !containsLegacyType(type);
  }

  private static boolean isArgumentInComputation(ExpressionTree value, Arguments arguments) {
    if (arguments.parent() instanceof MethodInvocationTree call) {
      MethodSymbol method = call.methodSymbol();
      return !method.isUnknown() && !call.symbolType().isUnknown() && !call.symbolType().isVoid()
        && !requiresLegacyType(method, arguments, value);
    }
    if (arguments.parent() instanceof NewClassTree creation) {
      MethodSymbol constructor = creation.methodSymbol();
      return !constructor.isUnknown() && !requiresLegacyType(constructor, arguments, value);
    }
    return false;
  }

  private static Type returnType(@Nullable Tree function) {
    if (function instanceof LambdaExpressionTree lambda) {
      return lambda.symbol().returnType().type();
    }
    if (function instanceof MethodTree method && method.returnType() != null) {
      return method.returnType().symbolType();
    }
    return Type.UNKNOWN;
  }

  private static ExpressionTree enclosingValue(ExpressionTree expression) {
    ExpressionTree value = enclosingParentheses(expression);
    while (true) {
      if (value.parent() instanceof ConditionalExpressionTree conditional && conditional.condition() != value) {
        value = enclosingParentheses(conditional);
      } else if (value.parent() instanceof YieldStatementTree yieldStmt
        && ExpressionUtils.getParentOfType(yieldStmt, Tree.Kind.SWITCH_EXPRESSION) instanceof SwitchExpressionTree switchExpression) {
        value = enclosingParentheses(switchExpression);
      } else {
        return value;
      }
    }
  }

  private static boolean hasReportableUse(ExpressionTree expression) {
    ExpressionTree value = enclosingValue(expression);
    return switch (value.parent()) {
      case VariableTree variable -> variable.initializer() == value && expectsNonLegacyType(variable.symbol().type());
      case AssignmentExpressionTree assignment -> assignment.expression() == value && expectsNonLegacyType(assignment.variable().symbolType());
      case ReturnStatementTree returned -> expectsNonLegacyType(returnType(ExpressionUtils.getParentOfType(returned, Tree.Kind.METHOD, Tree.Kind.LAMBDA_EXPRESSION)));
      case LambdaExpressionTree lambda -> lambda.body() == value && expectsNonLegacyType(returnType(lambda));
      case Arguments arguments -> isArgumentInComputation(value, arguments);
      case ListTree<?> list when list.parent() instanceof NewArrayTree array && array.initializers() == list ->
        array.symbolType().isArray() && expectsNonLegacyType(((Type.ArrayType) array.symbolType()).elementType());
      case MemberSelectExpressionTree select -> select.expression() == value && !select.identifier().symbol().isStatic() && isLegacyType(expression.symbolType().erasure());
      case TypeCastTree cast -> cast.expression() == value && expectsNonLegacyType(cast.symbolType());
      case BinaryExpressionTree ignored -> true;
      case ExpressionTree parent -> parent.is(Tree.Kind.INSTANCE_OF, Tree.Kind.PATTERN_INSTANCE_OF);
      case null, default -> false;
    };
  }

  @Nullable
  private static TypeTree legacyReturnType(MethodTree method) {
    TypeTree returnType = method.returnType();
    return returnType != null && containsLegacyType(returnType.symbolType()) ? returnType : null;
  }

  private static boolean shouldReportVariable(VariableTree variable) {
    Symbol symbol = variable.symbol();
    if (!containsLegacyType(symbol.type())) {
      return false;
    }
    TypeSymbol owner = symbol.enclosingClass();
    Type declaringType = owner == null ? Type.UNKNOWN : owner.type().erasure();
    List<ExpressionTree> references = symbol.usages().stream().map(DateAndTimesCheck::reference).toList();
    return references.stream().noneMatch(usage -> isPassedToExternalApi(usage, declaringType))
      && !isObtainedFromExternalApi(variable, references, declaringType);
  }

  private class Scan extends BaseTreeVisitor {
    private final JavaFileScannerContext context;
    private final Map<VariableTree, Boolean> reportableVariables = new IdentityHashMap<>();
    private int expressionIssues;

    private Scan(JavaFileScannerContext context) {
      this.context = context;
    }

    @Override
    public void visitMethod(MethodTree method) {
      TypeTree returnType = legacyReturnType(method);
      if (returnType != null) {
        context.reportIssue(DateAndTimesCheck.this, returnType, MESSAGE);
      }
      super.visitMethod(method);
    }

    @Override
    public void visitVariable(VariableTree variable) {
      if (isReportableVariable(variable)) {
        context.reportIssue(DateAndTimesCheck.this, variable.simpleName(), MESSAGE);
      }
      super.visitVariable(variable);
    }

    private boolean isReportableVariable(VariableTree variable) {
      return reportableVariables.computeIfAbsent(variable, DateAndTimesCheck::shouldReportVariable);
    }

    private boolean isCoveredByDeclaration(ExpressionTree expression) {
      return switch (ExpressionUtils.skipParentheses(expression)) {
        case IdentifierTree identifier -> isReportableVariableReference(identifier);
        case MemberSelectExpressionTree select -> isReportableVariableReference(select.identifier());
        case ArrayAccessExpressionTree access -> isCoveredByDeclaration(access.expression());
        case MethodInvocationTree call -> isCoveredMethodCall(call);
        default -> false;
      };
    }

    private boolean isReportableVariableReference(IdentifierTree identifier) {
      return identifier.symbol().declaration() instanceof VariableTree variable && isReportableVariable(variable);
    }

    private boolean isCoveredMethodCall(MethodInvocationTree call) {
      MethodTree declaration = call.methodSymbol().declaration();
      return (declaration != null && legacyReturnType(declaration) != null)
        || (!call.methodSymbol().isStatic() && call.methodSelect() instanceof MemberSelectExpressionTree select
          && containsLegacyType(select.expression().symbolType()) && isCoveredByDeclaration(select.expression()));
    }

    @Override
    protected void scan(@Nullable Tree tree) {
      if (tree instanceof ListTree<?> list) {
        list.forEach(this::scan);
        return;
      }
      int issuesBefore = expressionIssues;
      super.scan(tree);
      if (tree instanceof ClassTree || tree instanceof LambdaExpressionTree) {
        expressionIssues = issuesBefore;
      } else if (tree instanceof ExpressionTree expression && issuesBefore == expressionIssues
        && isLegacyValue(expression) && hasReportableUse(expression) && !isCoveredByDeclaration(expression)) {
        context.reportIssue(DateAndTimesCheck.this, expression, MESSAGE);
        expressionIssues++;
      }
    }
  }
}
