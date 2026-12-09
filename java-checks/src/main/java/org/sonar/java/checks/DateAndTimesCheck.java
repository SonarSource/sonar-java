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
import org.sonar.java.checks.helpers.ExpressionsHelper;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.JavaVersion;
import org.sonar.plugins.java.api.JavaVersionAwareVisitor;
import org.sonar.plugins.java.api.semantic.MethodMatchers;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.Arguments;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.ImportTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.ParenthesizedTree;
import org.sonar.plugins.java.api.tree.Tree;

@Rule(key = "S2143")
public class DateAndTimesCheck extends IssuableSubscriptionVisitor implements JavaVersionAwareVisitor {

  @Override
  public boolean isCompatibleWithJavaVersion(JavaVersion version) {
    return version.isJava8Compatible();
  }

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.COMPILATION_UNIT);
  }

  @Override
  public void visitNode(Tree tree) {
    LegacyUseVisitor visitor = new LegacyUseVisitor();
    tree.accept(visitor);
    if (visitor.shouldReport()) {
      addIssueOnFile("Use the \"java.time\" API for date and time.");
    }
  }

  private static final class LegacyUseVisitor extends BaseTreeVisitor {

    private static final String SQL_TIME = "java.sql.Time";
    private static final String SQL_DATE = "java.sql.Date";
    private static final String UTIL_DATE = "java.util.Date";
    private static final String CALENDAR = "java.util.Calendar";
    private static final String GREGORIAN_CALENDAR = "java.util.GregorianCalendar";

    private static final Set<String> LEGACY_TYPES = Set.of(SQL_TIME, SQL_DATE, UTIL_DATE, CALENDAR, GREGORIAN_CALENDAR);

    private static final MethodMatchers DATE_CONSTRUCTOR = MethodMatchers.create()
      .ofTypes(SQL_TIME, SQL_DATE, UTIL_DATE)
      .constructor()
      .withAnyParameters()
      .build();

    private static final MethodMatchers CALENDAR_GET_INSTANCE = MethodMatchers.create()
      .ofSubTypes(CALENDAR)
      .names("getInstance")
      .withAnyParameters()
      .build();

    private static final MethodMatchers JAVA_TIME_CONVERSIONS = MethodMatchers.or(
      conversionMethod(SQL_TIME, "valueOf", "java.time.LocalTime"),
      conversionMethod(SQL_DATE, "valueOf", "java.time.LocalDate"),
      conversionMethod(UTIL_DATE, "from", "java.time.Instant"),
      conversionMethod(GREGORIAN_CALENDAR, "from", "java.time.ZonedDateTime"));

    private final Set<String> legacyImports = new HashSet<>();
    private final Set<String> conversionImports = new HashSet<>();
    private boolean createsLegacyValue;
    private boolean otherLegacyUse;

    private static MethodMatchers conversionMethod(String owner, String method, String parameter) {
      return MethodMatchers.create().ofTypes(owner).names(method).addParametersMatcher(parameter).build();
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

    private static boolean isLegacyArgument(MethodInvocationTree conversion) {
      ExpressionTree argument = conversion;
      while (argument.parent() instanceof ParenthesizedTree parentheses) {
        argument = parentheses;
      }
      if (!(argument.parent() instanceof Arguments arguments)) {
        return false;
      }
      Symbol.MethodSymbol target;
      if (arguments.parent() instanceof MethodInvocationTree method) {
        target = method.methodSymbol();
      } else if (arguments.parent() instanceof NewClassTree constructor) {
        target = constructor.methodSymbol();
      } else {
        return false;
      }
      if (target.isUnknown()) {
        return false;
      }
      return acceptsLegacyType(target, arguments.indexOf(argument), conversion.symbolType());
    }

    /**
     * Checks that a type from the legacy Date API is expected as a parameter at a given index by a method symbol.
     */
    private static boolean acceptsLegacyType(Symbol.MethodSymbol target, int index, Type convertedType) {
      List<Symbol> parameters = target.declarationParameters();
      int lastParameter = parameters.size() - 1;
      int parameterIndex = Math.min(index, lastParameter);
      Symbol.MethodSymbol declaration = (Symbol.MethodSymbol) parameters.get(parameterIndex).owner();
      Type parameterType = declaration.parameterTypes().get(parameterIndex);
      if (index >= lastParameter && target.isVarArgsMethod()) {
        parameterType = ((Type.ArrayType) parameterType).elementType();
      }
      Type requiredType = parameterType.erasure();
      return isLegacyType(requiredType) && convertedType.isSubtypeOf(requiredType);
    }

    private boolean shouldReport() {
      return createsLegacyValue || (!legacyImports.isEmpty() && (otherLegacyUse || !conversionImports.containsAll(legacyImports)));
    }

    @Override
    public void visitImport(ImportTree tree) {
      String name = ExpressionsHelper.concatenate((ExpressionTree) tree.qualifiedIdentifier());
      int separator = name.lastIndexOf('.');
      String importedType = tree.isStatic() && separator >= 0 ? name.substring(0, separator) : name;
      if (LEGACY_TYPES.stream().anyMatch(known -> importedType.equals(known) || importedType.startsWith(known + "."))) {
        legacyImports.add(name);
      }
    }

    @Override
    public void visitIdentifier(IdentifierTree tree) {
      Symbol symbol = tree.symbol();
      Symbol owner = symbol.owner();
      if (containsLegacyType(symbol.type()) || (symbol.isStatic() && owner != null && isLegacyType(owner.type()))) {
        otherLegacyUse = true;
      }
      super.visitIdentifier(tree);
    }

    @Override
    public void visitNewClass(NewClassTree tree) {
      createsLegacyValue |= DATE_CONSTRUCTOR.matches(tree);
      super.visitNewClass(tree);
    }

    @Override
    public void visitMethodInvocation(MethodInvocationTree tree) {
      if (JAVA_TIME_CONVERSIONS.matches(tree) && isLegacyArgument(tree) && recordConversionImport(tree)) {
        scan(tree.typeArguments());
        scan(tree.arguments());
      } else {
        createsLegacyValue |= CALENDAR_GET_INSTANCE.matches(tree);
        otherLegacyUse |= containsLegacyType(tree.symbolType());
        super.visitMethodInvocation(tree);
      }
    }

    private boolean recordConversionImport(MethodInvocationTree tree) {
      Symbol.MethodSymbol method = tree.methodSymbol();
      String owner = method.owner().type().fullyQualifiedName();
      if (tree.methodSelect() instanceof MemberSelectExpressionTree select) {
        ExpressionTree qualifier = select.expression();
        IdentifierTree typeName = typeName(qualifier);
        if (typeName == null || !typeName.symbol().isTypeSymbol() || !typeName.symbol().type().is(owner)) {
          return false;
        }
        if (qualifier instanceof IdentifierTree) {
          conversionImports.add(owner);
        }
      } else {
        conversionImports.add(owner + "." + method.name());
        conversionImports.add(owner + ".*");
      }
      return true;
    }

    @Nullable
    private static IdentifierTree typeName(ExpressionTree tree) {
      if (tree instanceof MemberSelectExpressionTree select) {
        return select.identifier();
      }
      return tree instanceof IdentifierTree identifier ? identifier : null;
    }
  }
}
