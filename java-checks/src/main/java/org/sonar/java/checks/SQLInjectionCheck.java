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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.sonar.check.Rule;
import org.sonar.java.checks.helpers.ExpressionsHelper;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.JavaFileScannerContext;
import org.sonar.plugins.java.api.semantic.MethodMatchers;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.BinaryExpressionTree;
import org.sonar.plugins.java.api.tree.ConditionalExpressionTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.Arguments;
import org.sonar.plugins.java.api.tree.ArrayTypeTree;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.BlockTree;
import org.sonar.plugins.java.api.tree.ExpressionStatementTree;
import org.sonar.plugins.java.api.tree.ForEachStatement;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.NewArrayTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.StatementTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.VariableTree;
import org.sonar.plugins.java.api.tree.YieldStatementTree;

import static org.sonar.java.checks.helpers.ReassignmentFinder.getInitializerOrExpression;
import static org.sonar.java.checks.helpers.ReassignmentFinder.getReassignments;
import static org.sonar.plugins.java.api.semantic.MethodMatchers.CONSTRUCTOR;

@Rule(key = "S2077")
public class SQLInjectionCheck extends IssuableSubscriptionVisitor {

  private static final String JAVA_SQL_STATEMENT = "java.sql.Statement";
  private static final String JAVA_SQL_CONNECTION = "java.sql.Connection";
  private static final String SPRING_JDBC_OPERATIONS = "org.springframework.jdbc.core.JdbcOperations";

  private static final MethodMatchers SQL_INJECTION_SUSPECTS = MethodMatchers.or(
    MethodMatchers.create()
      .ofSubTypes("org.hibernate.Session")
      .names("createQuery", "createSQLQuery")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofSubTypes(JAVA_SQL_STATEMENT)
      .names("executeQuery", "execute", "executeUpdate", "executeLargeUpdate", "addBatch")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofSubTypes(JAVA_SQL_CONNECTION)
      .names("prepareStatement", "prepareCall", "nativeSQL")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofTypes("javax.persistence.EntityManager", "jakarta.persistence.EntityManager")
      .names("createNativeQuery", "createQuery")
      .withAnyParameters()
      .build(),
    MethodMatchers.create().ofSubTypes(SPRING_JDBC_OPERATIONS, "org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate")
      .names("batchUpdate", "execute", "query", "queryForList", "queryForMap", "queryForObject",
        "queryForRowSet", "queryForInt", "queryForLong", "update", "queryForStream")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofTypes("org.springframework.jdbc.core.PreparedStatementCreatorFactory")
      .names(CONSTRUCTOR, "newPreparedStatementCreator")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofSubTypes("javax.jdo.PersistenceManager")
      .names("newQuery")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofSubTypes("javax.jdo.Query")
      .names("setFilter", "setGrouping")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofSubTypes("org.springframework.security.core.userdetails.jdbc.JdbcDaoImpl")
      .names("setAuthoritiesByUsernameQuery", "setGroupAuthoritiesByUsernameQuery", "setUsersByUsernameQuery")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofSubTypes("org.springframework.security.provisioning.JdbcUserDetailsManager")
      .names("setChangePasswordSql", "setCreateAuthoritySql", "setCreateUserSql", "setDeleteGroupAuthoritiesSql",
        "setDeleteGroupAuthoritySql", "setDeleteGroupMemberSql", "setDeleteGroupMembersSql", "setDeleteGroupSql",
        "setDeleteUserAuthoritiesSql", "setDeleteUserSql", "setFindAllGroupsSql", "setFindGroupIdSql", "setFindUsersInGroupSql",
        "setGroupAuthoritiesSql", "setInsertGroupAuthoritySql", "setInsertGroupMemberSql", "setInsertGroupSql", "setRenameGroupSql",
        "setUpdateUserSql", "setUserExistsSql")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofSubTypes("org.springframework.jdbc.core.simple.JdbcClient")
      .names("sql")
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofTypes("org.springframework.data.r2dbc.repository.query.StringBasedR2dbcQuery")
      .names(CONSTRUCTOR)
      .withAnyParameters()
      .build());

  private static final String JAVA_LANG_STRING = "java.lang.String";
  private static final String JAVA_UTIL_LOCALE = "java.util.Locale";
  private static final String BOOLEAN = "boolean";

  private static final MethodMatchers FORMAT_METHODS = MethodMatchers.create()
    .ofTypes(JAVA_LANG_STRING)
    .names("format", "formatted")
    .withAnyParameters()
    .build();

  private static final String JAVA_UTIL_STREAM = "java.util.stream.Stream";
  private static final String STRING_BUILDER = "java.lang.StringBuilder";
  private static final String STRING_BUFFER = "java.lang.StringBuffer";

  private static final MethodMatchers STRING_JOIN = MethodMatchers.create()
    .ofTypes(JAVA_LANG_STRING)
    .names("join")
    .withAnyParameters()
    .build();

  private static final String HEX_FORMAT = "java.util.HexFormat";

  private static final MethodMatchers HEX_FORMAT_OF = MethodMatchers.create()
    .ofTypes(HEX_FORMAT)
    .names("of")
    .addWithoutParametersMatcher()
    .build();

  private static final MethodMatchers HEX_FORMAT_OF_EMPTY_DELIMITER = MethodMatchers.create()
    .ofTypes(HEX_FORMAT)
    .names("ofDelimiter")
    .addParametersMatcher(JAVA_LANG_STRING)
    .build();

  private static final MethodMatchers HEX_FORMAT_WITH_CASE = MethodMatchers.create()
    .ofTypes(HEX_FORMAT)
    .names("withUpperCase", "withLowerCase")
    .addWithoutParametersMatcher()
    .build();

  private static final MethodMatchers HEX_FORMAT_FORMAT_HEX = MethodMatchers.create()
    .ofTypes(HEX_FORMAT)
    .names("formatHex")
    .withAnyParameters()
    .build();

  private static final MethodMatchers HEX_STRING_PRODUCERS = MethodMatchers.or(
    MethodMatchers.create()
      .ofTypes("org.apache.commons.codec.digest.DigestUtils")
      .name(name -> name.endsWith("Hex"))
      .withAnyParameters()
      .build(),
    MethodMatchers.create()
      .ofTypes("org.apache.commons.codec.binary.Hex")
      .names("encodeHexString")
      .withAnyParameters()
      .build());

  private static final MethodMatchers HEX_CHARS_PRODUCER = MethodMatchers.create()
    .ofTypes("org.apache.commons.codec.binary.Hex")
    .names("encodeHex")
    .addParametersMatcher("byte[]")
    .addParametersMatcher("byte[]", BOOLEAN)
    .addParametersMatcher("java.nio.ByteBuffer")
    .addParametersMatcher("java.nio.ByteBuffer", BOOLEAN)
    .build();

  private static final MethodMatchers IMMUTABLE_COLLECTION_FACTORIES = MethodMatchers.create()
    .ofTypes("java.util.List", "java.util.Set")
    .names("of")
    .withAnyParameters()
    .build();

  private static final MethodMatchers LITERAL_COLLECTION_FACTORIES = MethodMatchers.or(
    IMMUTABLE_COLLECTION_FACTORIES,
    MethodMatchers.create()
      .ofTypes("java.util.Arrays")
      .names("asList")
      .withAnyParameters()
      .build());

  private static final MethodMatchers FIXED_STRING_OPERATIONS = MethodMatchers.create()
    .ofTypes(JAVA_LANG_STRING)
    .names("join", "replace", "concat", "stripIndent", "trim", "strip", "toUpperCase", "toLowerCase")
    .withAnyParameters()
    .build();

  private static final MethodMatchers STRING_REPLACE = MethodMatchers.create()
    .ofTypes(JAVA_LANG_STRING)
    .names("replace")
    .withAnyParameters()
    .build();

  private static final MethodMatchers N_COPIES = MethodMatchers.create()
    .ofTypes("java.util.Collections")
    .names("nCopies")
    .withAnyParameters()
    .build();

  private static final MethodMatchers STREAM_MAP = MethodMatchers.create()
    .ofSubTypes(JAVA_UTIL_STREAM)
    .names("map")
    .withAnyParameters()
    .build();

  private static final MethodMatchers STREAM_COLLECT = MethodMatchers.create()
    .ofSubTypes(JAVA_UTIL_STREAM)
    .names("collect")
    .withAnyParameters()
    .build();

  private static final MethodMatchers COLLECTORS_JOINING = MethodMatchers.create()
    .ofTypes("java.util.stream.Collectors")
    .names("joining")
    .withAnyParameters()
    .build();

  private static final MethodMatchers BUILDER_APPEND = MethodMatchers.create()
    .ofTypes(STRING_BUILDER, STRING_BUFFER)
    .names("append")
    .withAnyParameters()
    .build();

  private static final MethodMatchers BUILDER_MUTATORS = MethodMatchers.create()
    .ofTypes(STRING_BUILDER, STRING_BUFFER)
    .names("append", "insert")
    .withAnyParameters()
    .build();

  private static final MethodMatchers BUILDER_TO_STRING = MethodMatchers.create()
    .ofTypes(STRING_BUILDER, STRING_BUFFER)
    .names("toString")
    .addWithoutParametersMatcher()
    .build();

  private static final MethodMatchers CLASS_NAME_METHODS = MethodMatchers.create()
    .ofTypes("java.lang.Class")
    .names("getName", "getSimpleName", "getCanonicalName", "getTypeName")
    .addWithoutParametersMatcher()
    .build();

  private static final MethodMatchers SAFE_CONCATENATION_METHODS = MethodMatchers.or(
    CLASS_NAME_METHODS,
    MethodMatchers.create()
      .ofSubTypes(JAVA_SQL_STATEMENT)
      .names("enquoteIdentifier")
      .addParametersMatcher(JAVA_LANG_STRING, BOOLEAN)
      .build());

  /**
   * Bounds the recursive analysis of helper methods, StringBuilder usages and static final fields: inside a helper body other
   * helpers are not followed, inside the arguments appended to a builder neither helpers nor other builders are followed,
   * and chains of static final fields, private method parameters and loop variables are followed up to MAX_DEPTH hops.
   * Quoted identifiers are only trusted while their quotes are kept: they are not trusted in the receiver of a replace.
   */
  private record Scope(boolean followsHelpers, boolean followsBuilders, boolean trustsQuotedIdentifiers, int depth) {
    private static final int MAX_DEPTH = 5;
    private static final Scope FULL = new Scope(true, true, true, 0);

    private boolean canFollow() {
      return depth < MAX_DEPTH;
    }

    private Scope following() {
      return new Scope(followsHelpers, followsBuilders, trustsQuotedIdentifiers, depth + 1);
    }

    private Scope inHelper() {
      return new Scope(false, true, trustsQuotedIdentifiers, 0);
    }

    private Scope inBuilder() {
      return new Scope(false, false, trustsQuotedIdentifiers, 0);
    }

    private Scope withoutQuotedIdentifiers() {
      return new Scope(followsHelpers, followsBuilders, false, depth);
    }

    private MethodMatchers safeConcatenationMethods() {
      return trustsQuotedIdentifiers ? SAFE_CONCATENATION_METHODS : CLASS_NAME_METHODS;
    }
  }

  private static final Pattern CHARACTER_CONVERSION = Pattern.compile("%[-#+ ,(<$\\d.]*[cC]");

  private static final String MAIN_MESSAGE = "Make sure using a dynamically formatted SQL query is safe here.";

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return Arrays.asList(Tree.Kind.METHOD_INVOCATION, Tree.Kind.NEW_CLASS);
  }

  @Override
  public void visitNode(Tree tree) {
    if (anyMatch(tree)) {
      Optional<ExpressionTree> sqlStringArg = arguments(tree)
        .filter(arg -> arg.symbolType().is(JAVA_LANG_STRING))
        .findFirst();

      if (sqlStringArg.isPresent()) {
        ExpressionTree sqlArg = sqlStringArg.get();
        if (isDynamicString(sqlArg)) {
          reportIssue(sqlArg, MAIN_MESSAGE);
        } else if (sqlArg.is(Tree.Kind.IDENTIFIER)) {
          IdentifierTree identifierTree = (IdentifierTree) sqlArg;
          Symbol symbol = identifierTree.symbol();
          ExpressionTree initializerOrExpression = getInitializerOrExpression(symbol.declaration());
          List<AssignmentExpressionTree> reassignments = getReassignments(symbol.owner().declaration(), symbol.usages());

          if ((initializerOrExpression != null && isDynamicString(initializerOrExpression)) ||
            reassignments.stream().anyMatch(SQLInjectionCheck::isDynamicPlusAssignment)) {
            reportIssue(sqlArg, MAIN_MESSAGE, secondaryLocations(initializerOrExpression, reassignments, identifierTree.name()), null);
          }
        }
      }
    }
  }

  private static List<JavaFileScannerContext.Location> secondaryLocations(@Nullable ExpressionTree initializerOrExpression,
    List<AssignmentExpressionTree> reassignments,
    String identifierName) {
    List<JavaFileScannerContext.Location> secondaryLocations = reassignments.stream()
      .map(assignment -> new JavaFileScannerContext.Location("SQL Query is assigned to '" + getVariableName(assignment) + "'",
        assignment.expression()))
      .collect(Collectors.toCollection(ArrayList::new));

    if (initializerOrExpression != null) {
      secondaryLocations.add(new JavaFileScannerContext.Location("SQL Query is dynamically formatted and assigned to '" + identifierName + "'",
        initializerOrExpression));
    }
    return secondaryLocations;
  }

  private static String getVariableName(AssignmentExpressionTree assignment) {
    ExpressionTree variable = assignment.variable();
    return ((IdentifierTree) variable).name();
  }

  private static Stream<ExpressionTree> arguments(Tree methodTree) {
    if (methodTree.is(Tree.Kind.METHOD_INVOCATION)) {
      return ((MethodInvocationTree) methodTree).arguments().stream();
    }
    if (methodTree.is(Tree.Kind.NEW_CLASS)) {
      return ((NewClassTree) methodTree).arguments().stream();
    }
    return Stream.empty();
  }

  private static boolean anyMatch(Tree tree) {
    if (!hasArguments(tree)) {
      return false;
    }
    if (tree.is(Tree.Kind.NEW_CLASS)) {
      return SQL_INJECTION_SUSPECTS.matches((NewClassTree) tree);
    }
    if (tree.is(Tree.Kind.METHOD_INVOCATION)) {
      return SQL_INJECTION_SUSPECTS.matches((MethodInvocationTree) tree);
    }
    return false;
  }

  private static boolean hasArguments(Tree tree) {
    return arguments(tree).findAny().isPresent();
  }

  private static boolean isDynamicPlusAssignment(ExpressionTree arg) {
    return arg.is(Tree.Kind.PLUS_ASSIGNMENT) && hasDynamicConcatenationOperand(((AssignmentExpressionTree) arg).expression());
  }

  private static boolean isDynamicString(ExpressionTree arg) {
    return isDynamicConcatenation(arg) || isDynamicFormat(arg) || isDynamicBuilderToString(arg);
  }

  /**
   * Detects toString() called on a StringBuilder or StringBuffer, directly or through a chain of appends, to which dynamic
   * content is appended. Builders that are not local variables of the analysed method are not followed.
   */
  private static boolean isDynamicBuilderToString(Tree tree) {
    return isDynamicBuilderToString(tree, new HashSet<>());
  }

  private static boolean isDynamicBuilderToString(Tree tree, Set<Symbol> visitedBuilders) {
    return tree instanceof MethodInvocationTree mit
      && BUILDER_TO_STRING.matches(mit)
      && mit.methodSelect() instanceof MemberSelectExpressionTree select
      && isDynamicBuilderExpression(select.expression(), visitedBuilders);
  }

  /**
   * A builder expression is a chain of append and insert calls ending in a new builder or a local builder variable. It is
   * dynamic when any call of the chain, the constructor, or the variable it ends in receives dynamic content.
   */
  private static boolean isDynamicBuilderExpression(ExpressionTree expression, Set<Symbol> visitedBuilders) {
    ExpressionTree root = ExpressionUtils.skipParentheses(expression);
    while (root instanceof MethodInvocationTree call && call.methodSelect() instanceof MemberSelectExpressionTree callSelect
      && BUILDER_MUTATORS.matches(call)) {
      if (hasDynamicArgument(call.arguments(), visitedBuilders)) {
        return true;
      }
      root = ExpressionUtils.skipParentheses(callSelect.expression());
    }
    if (root instanceof NewClassTree creation) {
      return isBuilder(creation.symbolType()) && hasDynamicArgument(creation.arguments(), visitedBuilders);
    }
    return root instanceof IdentifierTree identifier && isDynamicLocalBuilder(identifier.symbol(), visitedBuilders);
  }

  private static boolean isDynamicLocalBuilder(Symbol symbol, Set<Symbol> visitedBuilders) {
    if (!symbol.isLocalVariable() || symbol.isParameter() || !isBuilder(symbol.type()) || !(symbol.declaration() instanceof VariableTree variable)
      || !visitedBuilders.add(symbol)) {
      return false;
    }
    return (variable.initializer() != null && isDynamicBuilderExpression(variable.initializer(), visitedBuilders))
      || symbol.usages().stream().anyMatch(usage -> isDynamicallyMutated(usage, visitedBuilders) || isReassignedDynamically(usage, visitedBuilders));
  }

  private static boolean isBuilderToString(ExpressionTree expression) {
    return expression instanceof MethodInvocationTree mit && BUILDER_TO_STRING.matches(mit);
  }

  private static boolean isDynamicallyMutated(IdentifierTree usage, Set<Symbol> visitedBuilders) {
    Tree current = usage;
    while (ExpressionUtils.skipParenthesesUpwards(current.parent()) instanceof MemberSelectExpressionTree select && select.parent() instanceof MethodInvocationTree call
      && BUILDER_MUTATORS.matches(call)) {
      if (hasDynamicArgument(call.arguments(), visitedBuilders)) {
        return true;
      }
      current = call;
    }
    return false;
  }

  private static boolean isReassignedDynamically(IdentifierTree usage, Set<Symbol> visitedBuilders) {
    return usage.parent() instanceof AssignmentExpressionTree assignment
      && assignment.variable() == usage
      && isDynamicBuilderExpression(assignment.expression(), visitedBuilders);
  }

  /**
   * A builder appended to another builder is dynamic only when dynamic content was added to it, any other builder is ignored.
   */
  private static boolean hasDynamicArgument(List<ExpressionTree> arguments, Set<Symbol> visitedBuilders) {
    return arguments.stream().anyMatch(argument -> isDynamicArgument(ExpressionUtils.skipParentheses(argument), visitedBuilders));
  }

  private static boolean isDynamicArgument(ExpressionTree argument, Set<Symbol> visitedBuilders) {
    if (isBuilder(argument.symbolType())) {
      return isDynamicBuilderExpression(argument, visitedBuilders);
    }
    if (isDynamicBuilderToString(argument, visitedBuilders)) {
      return true;
    }
    return !isBuilderToString(argument) && hasDynamicConcatenationOperand(argument, Scope.FULL);
  }

  private static boolean isDynamicConcatenation(ExpressionTree arg) {
    return arg.is(Tree.Kind.PLUS) && hasDynamicConcatenationOperand(arg);
  }

  private static boolean hasDynamicConcatenationOperand(ExpressionTree arg) {
    return hasDynamicConcatenationOperand(arg, Scope.FULL);
  }

  private static boolean hasDynamicConcatenationOperand(ExpressionTree arg, Scope scope) {
    ExpressionTree expression = ExpressionUtils.skipParentheses(arg);
    if (expression.asConstant().isPresent() || isNumericOrBoolean(expression.symbolType())
      || isSafeExpression(expression, scope.safeConcatenationMethods(), new HashSet<>(), scope)) {
      return false;
    }
    if (expression instanceof ConditionalExpressionTree conditional) {
      return hasDynamicConcatenationOperand(conditional.trueExpression(), scope)
        || hasDynamicConcatenationOperand(conditional.falseExpression(), scope);
    }
    if (expression instanceof BinaryExpressionTree binaryExpression && expression.is(Tree.Kind.PLUS)) {
      return hasDynamicConcatenationOperand(binaryExpression.leftOperand(), scope)
        || hasDynamicConcatenationOperand(binaryExpression.rightOperand(), scope);
    }
    return true;
  }

  private static boolean isNumericOrBoolean(Type type) {
    return (type.isPrimitive() || type.isPrimitiveWrapper()) && !type.is("char") && !type.is("java.lang.Character");
  }

  private static boolean isIntegral(Type type) {
    return isNumericOrBoolean(type) && !type.is(BOOLEAN) && !type.is("java.lang.Boolean")
      && !type.is("float") && !type.is("java.lang.Float") && !type.is("double") && !type.is("java.lang.Double");
  }

  private static boolean isSafeExpression(ExpressionTree arg, MethodMatchers safeMethods, Set<Symbol> visitedSymbols, Scope scope) {
    ExpressionTree expression = ExpressionUtils.skipParentheses(arg);
    if (isHexEncodedString(expression)) {
      return true;
    }
    if (expression instanceof MethodInvocationTree methodInvocation) {
      return safeMethods.matches(methodInvocation) || hasFixedContent(methodInvocation, scope);
    }
    if (isFixedStaticFinalField(expression, scope)) {
      return true;
    }
    return expression instanceof IdentifierTree identifier && isSafeIdentifier(identifier.symbol(), safeMethods, visitedSymbols, scope);
  }

  private static boolean isSafeIdentifier(Symbol symbol, MethodMatchers safeMethods, Set<Symbol> visitedSymbols, Scope scope) {
    if (isFixedPrivateMethodParameter(symbol, scope) || isFixedForEachVariable(symbol, scope)) {
      return true;
    }
    if (!symbol.isLocalVariable() || symbol.isParameter() || !visitedSymbols.add(symbol)) {
      return false;
    }
    if (isBuilder(symbol.type())) {
      return scope.followsBuilders && isFixedContentBuilder(symbol, scope);
    }
    ExpressionTree singleWrite = ExpressionsHelper.getSingleWriteUsage(symbol);
    return singleWrite != null && (isSafeExpression(singleWrite, safeMethods, visitedSymbols, scope)
      || ((singleWrite.is(Tree.Kind.PLUS) || singleWrite.asConstant().isPresent()) && isFixed(singleWrite, scope)));
  }

  /**
   * A reference to a static final String field declared in the same file is fixed-content when its initializer is
   * fixed-content. Other fields and fields without an initializer are unknown.
   */
  private static boolean isFixedStaticFinalField(ExpressionTree expression, Scope scope) {
    Symbol symbol = fieldSymbol(expression);
    return symbol != null
      && scope.canFollow()
      && symbol.isStatic()
      && symbol.isFinal()
      && symbol.type().is(JAVA_LANG_STRING)
      && symbol.declaration() instanceof VariableTree variable
      && variable.initializer() != null
      && isFixed(variable.initializer(), scope.following());
  }

  /**
   * The variable of an enhanced for loop is fixed-content when it is never reassigned and the iterated expression is an array
   * initializer, a List.of/Set.of/Arrays.asList call, or a static final field initialized with one of them, all holding
   * fixed-content elements.
   */
  private static boolean isFixedForEachVariable(Symbol symbol, Scope scope) {
    return scope.canFollow()
      && symbol.isLocalVariable()
      && symbol.declaration() instanceof VariableTree variable
      && variable.parent() instanceof ForEachStatement forEach
      && !isReassigned(symbol)
      && isFixedLiteralIterable(forEach.expression(), scope.following());
  }

  private static boolean isReassigned(Symbol symbol) {
    return symbol.usages().stream().anyMatch(usage ->
      ExpressionUtils.skipParenthesesUpwards(usage.parent()) instanceof AssignmentExpressionTree assignment
        && ExpressionUtils.skipParentheses(assignment.variable()) == usage);
  }

  private static boolean isFixedLiteralIterable(ExpressionTree iterable, Scope scope) {
    ExpressionTree expression = ExpressionUtils.skipParentheses(iterable);
    if (expression instanceof NewArrayTree array) {
      return !array.initializers().isEmpty() && array.initializers().stream().allMatch(element -> isFixed(element, scope));
    }
    if (expression instanceof MethodInvocationTree call) {
      return LITERAL_COLLECTION_FACTORIES.matches(call) && call.arguments().stream().allMatch(argument -> isFixed(argument, scope));
    }
    Symbol field = fieldSymbol(expression);
    if (field != null && field.isParameter()) {
      return isFixedPrivateMethodArrayParameter(field, scope);
    }
    return field != null
      && scope.canFollow()
      && field.isStatic()
      && field.isFinal()
      && field.isPrivate()
      && field.declaration() instanceof VariableTree variable
      && variable.initializer() != null
      && (isImmutableLiteralCollection(variable.initializer()) || isOnlyIterated(field))
      && isFixedLiteralIterable(variable.initializer(), scope.following());
  }

  private static boolean isImmutableLiteralCollection(ExpressionTree initializer) {
    return ExpressionUtils.skipParentheses(initializer) instanceof MethodInvocationTree call && IMMUTABLE_COLLECTION_FACTORIES.matches(call);
  }

  /**
   * Arrays and Arrays.asList lists can be modified element by element, so a field holding one is only trusted when it is
   * private and used exclusively as the iterated expression of enhanced for loops.
   */
  private static boolean isOnlyIterated(Symbol field) {
    return field.usages().stream().allMatch(usage -> {
      Tree expression = usage.parent() instanceof MemberSelectExpressionTree select && select.identifier() == usage ? select : usage;
      return ExpressionUtils.skipParenthesesUpwards(expression.parent()) instanceof ForEachStatement forEach
        && ExpressionUtils.skipParentheses(forEach.expression()) == expression;
    });
  }

  /**
   * A parameter of a private method is fixed-content when it is never reassigned and every call of the method in the same file
   * passes a fixed-content argument for it. Any other use of the method, such as a method reference, makes it unknown.
   */
  private static boolean isFixedPrivateMethodParameter(Symbol symbol, Scope scope) {
    if (!scope.canFollow() || !symbol.isParameter() || symbol.type().isArray() || isReassigned(symbol)) {
      return false;
    }
    PrivateMethodCalls calls = privateMethodCalls(symbol);
    return calls != null && calls.calls().stream().allMatch(call -> isFixed(call.arguments().get(calls.index()), scope.following()));
  }

  /**
   * An array or varargs parameter of a private method holds fixed-content elements when it is only iterated and every call
   * of the method in the same file passes fixed-content elements for it.
   */
  private static boolean isFixedPrivateMethodArrayParameter(Symbol parameter, Scope scope) {
    if (!scope.canFollow() || !parameter.type().isArray() || !isOnlyIterated(parameter)) {
      return false;
    }
    PrivateMethodCalls calls = privateMethodCalls(parameter);
    if (calls == null) {
      return false;
    }
    int index = calls.index();
    boolean isVarArgs = calls.declaration().parameters().get(index).type() instanceof ArrayTypeTree arrayType && arrayType.ellipsisToken() != null;
    return calls.calls().stream().allMatch(call -> isVarArgs && !isArrayPassedAt(call, index)
      ? call.arguments().subList(index, call.arguments().size()).stream().allMatch(argument -> isFixed(argument, scope.following()))
      : isFixedLiteralIterable(call.arguments().get(index), scope.following()));
  }

  private static boolean isArrayPassedAt(MethodInvocationTree call, int index) {
    return call.arguments().size() == index + 1 && call.arguments().get(index).symbolType().isArray();
  }

  private record PrivateMethodCalls(MethodTree declaration, int index, List<MethodInvocationTree> calls) {
  }

  /**
   * The calls of the private method owning the given parameter, or null when the symbol is not a parameter of a private method
   * declared in the file with an explicit parameter list, the method is never called, or it is used in a way other than a direct call (method reference).
   */
  @Nullable
  private static PrivateMethodCalls privateMethodCalls(Symbol parameter) {
    if (!parameter.isParameter() || !parameter.owner().isMethodSymbol()) {
      return null;
    }
    Symbol.MethodSymbol method = (Symbol.MethodSymbol) parameter.owner();
    MethodTree declaration = method.declaration();
    if (declaration == null || !method.isPrivate() || method.usages().isEmpty()) {
      return null;
    }
    List<MethodInvocationTree> calls = new ArrayList<>();
    for (IdentifierTree usage : method.usages()) {
      Tree methodSelect = usage.parent() instanceof MemberSelectExpressionTree select && select.identifier() == usage ? select : usage;
      if (!(methodSelect.parent() instanceof MethodInvocationTree call) || call.methodSelect() != methodSelect) {
        return null;
      }
      calls.add(call);
    }
    int index = declaration.parameters().stream().map(VariableTree::symbol).toList().indexOf(parameter);
    return index < 0 ? null : new PrivateMethodCalls(declaration, index, calls);
  }

  @Nullable
  private static Symbol fieldSymbol(ExpressionTree expression) {
    if (expression instanceof IdentifierTree identifier) {
      return identifier.symbol();
    }
    if (expression instanceof MemberSelectExpressionTree select) {
      return select.identifier().symbol();
    }
    return null;
  }

  /**
   * The hexadecimal encoding of any byte array only contains digits and letters from a to f, so it cannot carry SQL syntax.
   * Only the default HexFormat (optionally upper case) is accepted, as delimiters, prefixes and suffixes can add arbitrary text.
   */
  private static boolean isHexEncodedString(ExpressionTree expression) {
    ExpressionTree unwrapped = ExpressionUtils.skipParentheses(expression);
    if (unwrapped instanceof MethodInvocationTree mit) {
      return (HEX_STRING_PRODUCERS.matches(mit) && mit.methodSymbol().isStatic()) || isDefaultHexFormatOutput(mit);
    }
    return unwrapped instanceof NewClassTree creation
      && creation.symbolType().is(JAVA_LANG_STRING)
      && creation.arguments().size() == 1
      && ExpressionUtils.skipParentheses(creation.arguments().get(0)) instanceof MethodInvocationTree encoded
      && HEX_CHARS_PRODUCER.matches(encoded);
  }

  private static boolean isDefaultHexFormatOutput(MethodInvocationTree mit) {
    return mit.symbolType().is(JAVA_LANG_STRING) && isDefaultHexFormatCall(mit);
  }

  private static boolean isDefaultHexFormatCall(MethodInvocationTree mit) {
    return HEX_FORMAT_FORMAT_HEX.matches(mit)
      && mit.methodSelect() instanceof MemberSelectExpressionTree select
      && isDefaultHexFormat(select.expression());
  }

  private static boolean isDefaultHexFormat(ExpressionTree expression) {
    ExpressionTree unwrapped = ExpressionUtils.skipParentheses(expression);
    if (unwrapped instanceof IdentifierTree identifier) {
      Symbol symbol = identifier.symbol();
      ExpressionTree singleWrite = symbol.isLocalVariable() && !symbol.isParameter() ? ExpressionsHelper.getSingleWriteUsage(symbol) : null;
      return singleWrite != null && isDefaultHexFormat(singleWrite);
    }
    if (!(unwrapped instanceof MethodInvocationTree call)) {
      return false;
    }
    if (HEX_FORMAT_OF.matches(call)) {
      return true;
    }
    if (HEX_FORMAT_OF_EMPTY_DELIMITER.matches(call)) {
      return call.arguments().get(0).asConstant(String.class).filter(String::isEmpty).isPresent();
    }
    return HEX_FORMAT_WITH_CASE.matches(call)
      && call.methodSelect() instanceof MemberSelectExpressionTree select
      && isDefaultHexFormat(select.expression());
  }

  private static boolean isHexAppendedToFixedBuilder(MethodInvocationTree mit, Scope scope) {
    if (!isDefaultHexFormatCall(mit) || mit.arguments().isEmpty()) {
      return false;
    }
    ExpressionTree builder = ExpressionUtils.skipParentheses(mit.arguments().get(0));
    return isBuilder(builder.symbolType()) && (isFixedBuilderInitializer(builder, scope) || isFixed(builder, scope));
  }

  private static boolean hasFixedContent(MethodInvocationTree mit, Scope scope) {
    return isJoinOfRepeatedFixedElement(mit, scope)
      || isFixedStringOperation(mit, scope)
      || isJoinOfMappedFixedElement(mit, scope)
      || isFormatOfFixedContent(mit, scope)
      || isHexAppendedToFixedBuilder(mit, scope)
      || (scope.followsBuilders && isFixedContentBuilderToString(mit, scope))
      || (scope.followsHelpers && isFixedContentHelperCall(mit, scope));
  }

  private static boolean isFixed(ExpressionTree expression, Scope scope) {
    return !hasDynamicConcatenationOperand(expression, scope);
  }

  private static boolean isFixedStringOperation(MethodInvocationTree mit, Scope scope) {
    if (!FIXED_STRING_OPERATIONS.matches(mit)) {
      return false;
    }
    Scope receiverScope = STRING_REPLACE.matches(mit) ? scope.withoutQuotedIdentifiers() : scope;
    boolean fixedReceiver = mit.methodSymbol().isStatic()
      || (mit.methodSelect() instanceof MemberSelectExpressionTree select && isFixed(select.expression(), receiverScope));
    return fixedReceiver && mit.arguments().stream().allMatch(argument -> argument.symbolType().is(JAVA_UTIL_LOCALE) || isFixed(argument, scope));
  }

  private static boolean isJoinOfRepeatedFixedElement(MethodInvocationTree mit, Scope scope) {
    if (!STRING_JOIN.matches(mit) || mit.arguments().size() != 2) {
      return false;
    }
    ExpressionTree delimiter = mit.arguments().get(0);
    return ExpressionUtils.skipParentheses(mit.arguments().get(1)) instanceof MethodInvocationTree copies
      && N_COPIES.matches(copies)
      && isFixed(delimiter, scope)
      && isFixed(copies.arguments().get(1), scope);
  }

  private static boolean isJoinOfMappedFixedElement(MethodInvocationTree collect, Scope scope) {
    if (!STREAM_COLLECT.matches(collect)
      || !(ExpressionUtils.skipParentheses(collect.arguments().get(0)) instanceof MethodInvocationTree joining)
      || !COLLECTORS_JOINING.matches(joining)
      || !joining.arguments().stream().allMatch(argument -> isFixed(argument, scope))) {
      return false;
    }
    return collect.methodSelect() instanceof MemberSelectExpressionTree select
      && ExpressionUtils.skipParentheses(select.expression()) instanceof MethodInvocationTree map
      && STREAM_MAP.matches(map)
      && map.arguments().get(0) instanceof LambdaExpressionTree lambda
      && lambda.body() instanceof ExpressionTree body
      && isFixed(body, scope);
  }

  private static boolean isFormatOfFixedContent(MethodInvocationTree mit, Scope scope) {
    if (!FORMAT_METHODS.matches(mit)) {
      return false;
    }
    boolean isStatic = mit.methodSymbol().isStatic();
    boolean fixedReceiver = isStatic || (mit.methodSelect() instanceof MemberSelectExpressionTree select && isFixed(select.expression(), scope));
    List<ExpressionTree> arguments = mit.arguments();
    for (int i = 0; i < arguments.size(); i++) {
      boolean isLeadingLocale = isStatic && i == 0 && arguments.get(i).symbolType().is(JAVA_UTIL_LOCALE);
      if (!isLeadingLocale && (!isFixed(arguments.get(i), scope) || isCodePointFormattedAsCharacter(mit, arguments.get(i)))) {
        return false;
      }
    }
    return fixedReceiver;
  }

  private static boolean isFixedContentBuilderToString(MethodInvocationTree mit, Scope scope) {
    if (!BUILDER_TO_STRING.matches(mit) || !(mit.methodSelect() instanceof MemberSelectExpressionTree select)) {
      return false;
    }
    ExpressionTree receiver = ExpressionUtils.skipParentheses(select.expression());
    ExpressionTree root = receiver;
    while (root instanceof MethodInvocationTree call && call.methodSelect() instanceof MemberSelectExpressionTree callSelect && BUILDER_APPEND.matches(call)) {
      if (!call.arguments().stream().allMatch(argument -> isFixed(argument, scope.inBuilder()))) {
        return false;
      }
      root = ExpressionUtils.skipParentheses(callSelect.expression());
    }
    if (root instanceof IdentifierTree identifier) {
      return isFixedContentBuilder(identifier.symbol(), scope);
    }
    return (root instanceof MethodInvocationTree hexWrite && isHexAppendedToFixedBuilder(hexWrite, scope))
      || (root != receiver && isFixedBuilderInitializer(root, scope));
  }

  private static boolean isBuilder(Type type) {
    return type.is(STRING_BUILDER) || type.is(STRING_BUFFER);
  }

  /**
   * A local StringBuilder/StringBuffer is fixed-content when it is created with fixed arguments (or returned by a fixed
   * helper) and every usage is either an append of fixed content (possibly chained), a toString call, or a read-only
   * use (return, expression statement, operand of a concatenation, argument of format).
   * <p>
   * Once hexadecimal digits have been written to the builder with HexFormat.formatHex, the content stays fixed when the
   * builder is also aliased to a local builder whose usages are all fixed, or passed to a method declared in the same file that
   * cannot be overridden and only reads it. Any other usage (passed as argument, aliased, reassigned) makes its content unknown.
   */
  private static boolean isFixedContentBuilder(Symbol symbol, Scope scope) {
    return symbol.isLocalVariable() && !symbol.isParameter()
      && symbol.declaration() instanceof VariableTree variable
      && isFixedBuilderInitializer(variable.initializer(), scope)
      && symbol.usages().stream().allMatch(usage -> isFixedContentBuilderUsage(usage, variable, scope, false));
  }

  private static boolean isFixedBuilderInitializer(@Nullable ExpressionTree initializer, Scope scope) {
    if (initializer instanceof NewClassTree creation) {
      return creation.arguments().stream().allMatch(argument -> isFixed(argument, scope.inBuilder()));
    }
    return scope.followsHelpers && initializer instanceof MethodInvocationTree call && isFixedContentHelperCall(call, scope);
  }

  /**
   * Once hexadecimal digits have been written to the builder, the value returned by the write is the builder itself, and
   * reading it (length, passing it to a method that only reads it) does not change its content.
   */
  private static boolean isFixedContentBuilderUsage(IdentifierTree usage, VariableTree declaration, Scope scope, boolean afterHexWrite) {
    Tree current = usage;
    boolean hexWritten = afterHexWrite;
    while (true) {
      Tree parent = current.parent();
      MethodInvocationTree hexWrite = hexWriteOn(current);
      if (parent instanceof MemberSelectExpressionTree select && select.parent() instanceof MethodInvocationTree call) {
        if (isBuilderRead(call, hexWritten)) {
          return true;
        }
        if (!BUILDER_APPEND.matches(call) || !call.arguments().stream().allMatch(argument -> isFixed(argument, scope.inBuilder()))) {
          return false;
        }
        current = call;
      } else if (hexWrite != null) {
        current = hexWrite;
        hexWritten = true;
      } else if (isYieldedBy(parent, Tree.Kind.SWITCH_EXPRESSION)) {
        current = parent.parent().parent();
      } else {
        return isFixedBuilderConsumer(current, declaration, scope, hexWritten);
      }
    }
  }

  private static boolean isBuilderRead(MethodInvocationTree call, boolean hexWritten) {
    return BUILDER_TO_STRING.matches(call) || (hexWritten && call.symbolType().isPrimitive());
  }

  /**
   * The HexFormat.formatHex(builder, bytes) call that appends hexadecimal digits to the given builder and returns that same builder.
   */
  @Nullable
  private static MethodInvocationTree hexWriteOn(Tree builderValue) {
    return builderValue.parent() instanceof Arguments arguments
      && arguments.parent() instanceof MethodInvocationTree call
      && isDefaultHexFormatCall(call)
      && call.arguments().get(0) == builderValue ? call : null;
  }

  private static boolean isFixedBuilderConsumer(Tree builderValue, VariableTree declaration, Scope scope, boolean hexWritten) {
    Tree parent = builderValue.parent();
    return (parent instanceof ReturnStatementTree && enclosingScope(parent) == enclosingScope(declaration))
      || parent instanceof ExpressionStatementTree
      || isYieldedBy(parent, Tree.Kind.SWITCH_STATEMENT)
      || parent.is(Tree.Kind.PLUS)
      || (parent instanceof Arguments arguments && arguments.parent() instanceof MethodInvocationTree call
        && (FORMAT_METHODS.matches(call) || (hexWritten && isReadOnlyParameter(call, arguments.indexOf(builderValue)))))
      || (parent instanceof LambdaExpressionTree lambda && lambda.body() == builderValue && returnsVoid(lambda.symbolType()))
      || (hexWritten && isFixedBuilderAlias(builderValue, scope));
  }

  private static boolean isYieldedBy(Tree statement, Tree.Kind switchKind) {
    return statement instanceof YieldStatementTree && statement.parent().parent().is(switchKind);
  }

  private static boolean returnsVoid(Type functionalInterface) {
    return functionalInterface.symbol().memberSymbols().stream()
      .filter(Symbol::isMethodSymbol)
      .map(Symbol.MethodSymbol.class::cast)
      .anyMatch(method -> method.isAbstract() && method.returnType().type().isVoid());
  }

  /**
   * A parameter of a method declared in the file that cannot be overridden is read-only when it is only used to call methods
   * returning a primitive or a String.
   */
  private static boolean isReadOnlyParameter(MethodInvocationTree call, int index) {
    MethodTree declaration = nonOverridableDeclaration(call.methodSymbol());
    if (declaration == null || declaration.parameters().size() != call.arguments().size()) {
      return false;
    }
    return declaration.parameters().get(index).symbol().usages().stream().allMatch(usage ->
      usage.parent() instanceof MemberSelectExpressionTree select
        && select.parent() instanceof MethodInvocationTree read
        && (read.symbolType().isPrimitive() || read.symbolType().is(JAVA_LANG_STRING)));
  }

  /**
   * A local builder initialized with the builder is fixed-content when all its usages are. Usages after a reassignment to a
   * new builder, in the same block as the declaration, are not usages of the original builder.
   */
  private static boolean isFixedBuilderAlias(Tree builderValue, Scope scope) {
    if (!(builderValue.parent() instanceof VariableTree alias) || alias.initializer() != builderValue
      || !alias.symbol().isLocalVariable() || !isBuilder(alias.symbol().type()) || !(alias.parent() instanceof BlockTree block)) {
      return false;
    }
    List<StatementTree> statements = block.body();
    int replacedAt = statements.indexOf(alias) + 1;
    while (replacedAt < statements.size() && !isReplacementWithNewBuilder(statements.get(replacedAt), alias.symbol())) {
      replacedAt++;
    }
    int replacement = replacedAt;
    return alias.symbol().usages().stream().allMatch(usage -> {
      int position = statements.indexOf(statementInBlock(usage, block));
      return position > replacement
        || (position == replacement && usage.parent() instanceof AssignmentExpressionTree)
        || isFixedContentBuilderUsage(usage, alias, scope, true);
    });
  }

  private static boolean isReplacementWithNewBuilder(StatementTree statement, Symbol builder) {
    return statement instanceof ExpressionStatementTree expressionStatement
      && expressionStatement.expression() instanceof AssignmentExpressionTree assignment
      && assignment.is(Tree.Kind.ASSIGNMENT)
      && assignment.variable() instanceof IdentifierTree variable && variable.symbol() == builder
      && assignment.expression() instanceof NewClassTree;
  }

  @Nullable
  private static Tree statementInBlock(Tree tree, BlockTree block) {
    Tree current = tree;
    while (current != null && current.parent() != block) {
      current = current.parent();
    }
    return current;
  }

  @Nullable
  private static Tree enclosingScope(Tree tree) {
    return ExpressionUtils.getParentOfType(tree, Tree.Kind.METHOD, Tree.Kind.CONSTRUCTOR, Tree.Kind.LAMBDA_EXPRESSION, Tree.Kind.CLASS,
      Tree.Kind.ENUM, Tree.Kind.INTERFACE, Tree.Kind.RECORD, Tree.Kind.INITIALIZER, Tree.Kind.STATIC_INITIALIZER);
  }

  /**
   * A call to a non-overridable method declared in the same file is fixed-content when it has at least one return
   * statement and all of them return fixed content. Other helpers called from inside the helper are not followed.
   */
  private static boolean isFixedContentHelperCall(MethodInvocationTree mit, Scope scope) {
    MethodTree declaration = nonOverridableDeclaration(mit.methodSymbol());
    if (declaration == null || declaration.block() == null) {
      return false;
    }
    ReturnCollector collector = new ReturnCollector(declaration);
    declaration.block().accept(collector);
    return !collector.returns.isEmpty()
      && collector.returns.stream().allMatch(returnTree -> isFixed(returnTree.expression(), scope.inHelper()));
  }

  @Nullable
  private static MethodTree nonOverridableDeclaration(Symbol.MethodSymbol method) {
    return method.isPrivate() || method.isStatic() || method.isFinal() ? method.declaration() : null;
  }

  private static class ReturnCollector extends BaseTreeVisitor {
    private final MethodTree method;
    private final List<ReturnStatementTree> returns = new ArrayList<>();

    ReturnCollector(MethodTree method) {
      this.method = method;
    }

    @Override
    public void visitReturnStatement(ReturnStatementTree tree) {
      if (enclosingScope(tree) == method) {
        returns.add(tree);
      }
    }
  }

  private static boolean isDynamicFormat(Tree tree) {
    return tree instanceof MethodInvocationTree mit
      && FORMAT_METHODS.matches(mit)
      && (hasDynamicReceiver(mit) || hasDynamicStringParameters(mit));
  }

  private static boolean hasDynamicReceiver(MethodInvocationTree mit) {
    return !mit.methodSymbol().isStatic()
      && mit.methodSelect() instanceof MemberSelectExpressionTree select
      && isDynamicFormatOperand(select.expression());
  }

  /**
   * Checks if parameters to format/formatted are dynamic variables susceptible to SQL injection.
   */
  private static boolean hasDynamicStringParameters(MethodInvocationTree mit) {
    boolean firstArg = true;
    for (ExpressionTree arg: mit.arguments()) {
      boolean isFirstLocaleArgument = firstArg && arg.symbolType().is(JAVA_UTIL_LOCALE);
      if (!isFirstLocaleArgument && (isDynamicFormatOperand(arg) || isCodePointFormattedAsCharacter(mit, arg))) {
        return true;
      }
      firstArg = false;
    }
    return false;
  }

  /**
   * An integral argument is formatted as a character by the %c conversion, so it is not a harmless number.
   * Format strings that cannot be resolved to a constant are not inspected.
   */
  private static boolean isCodePointFormattedAsCharacter(MethodInvocationTree format, ExpressionTree argument) {
    if (!isIntegral(argument.symbolType()) || argument.asConstant().isPresent()) {
      return false;
    }
    Stream<ExpressionTree> receiver = format.methodSelect() instanceof MemberSelectExpressionTree select ? Stream.of(select.expression()) : Stream.empty();
    return Stream.concat(receiver, format.arguments().stream())
      .map(operand -> ExpressionsHelper.getConstantValueAsString(operand).value())
      .anyMatch(pattern -> pattern != null && CHARACTER_CONVERSION.matcher(pattern).find());
  }

  private static boolean isDynamicFormatOperand(ExpressionTree operand) {
    Type type = operand.symbolType();
    return !type.isUnknown() && hasDynamicConcatenationOperand(operand, Scope.FULL.withoutQuotedIdentifiers());
  }
}
