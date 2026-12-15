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
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import org.sonar.check.Rule;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.JavaFileScannerContext.Location;
import org.sonar.plugins.java.api.location.Position;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.BlockTree;
import org.sonar.plugins.java.api.tree.CatchTree;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.IfStatementTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.LambdaExpressionTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.MethodReferenceTree;
import org.sonar.plugins.java.api.tree.NewClassTree;
import org.sonar.plugins.java.api.tree.StatementTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;
import org.sonar.plugins.java.api.tree.ThrowStatementTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TryStatementTree;
import org.sonar.plugins.java.api.tree.TypeTree;
import org.sonar.plugins.java.api.tree.UnionTypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;

@Rule(key = "S4970")
public class UnreachableCatchCheck extends IssuableSubscriptionVisitor {

  private static final String JAVA_LANG_THROWABLE = "java.lang.Throwable";
  private static final Comparator<Location> LOCATION_COMPARATOR = Comparator.comparing(loc -> Position.startOf(loc.syntaxNode));

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.TRY_STATEMENT);
  }

  @Override
  public void visitNode(Tree tree) {
    checkTryStatement((TryStatementTree) tree);
  }

  private void checkTryStatement(TryStatementTree tryStatementTree) {
    if (context.getSemanticModel() == null || tryStatementTree.catches().size() < 2) {
      return;
    }
    ThrownTypes body = new ThrownTypes();
    body.scanTry(tryStatementTree.resourceList(), tryStatementTree.block());
    if (body.unknown) {
      return;
    }

    TryCatchState state = new TryCatchState(List.copyOf(body.thrown));
    for (CatchTree catchTree : tryStatementTree.catches()) {
      if (!state.recordCatch(catchTree)) {
        return;
      }
    }

    reportUnreachableCatch(state.unreachableTypes, state.typeByExceptions, state.reportTrees, state.unionTypes);
  }

  private static final class TryCatchState {
    private final List<Type> allThrown;
    private final List<Type> remaining;
    private final List<Type> previousHandled = new ArrayList<>();
    private final List<TypeTree> unreachableTypes = new ArrayList<>();
    private final List<UnionTypeTree> unionTypes = new ArrayList<>();
    private final Map<TypeTree, Type> typeByExceptions = new HashMap<>();
    private final Map<TypeTree, Tree> reportTrees = new HashMap<>();

    private TryCatchState(List<Type> thrown) {
      this.allThrown = thrown;
      this.remaining = new ArrayList<>(thrown);
    }

    private boolean recordCatch(CatchTree catchTree) {
      SyntaxToken catchKeyword = catchTree.catchKeyword();
      TypeTree caughtException = catchTree.parameter().type();
      boolean withinUnionType = caughtException.is(Tree.Kind.UNION_TYPE);
      if (withinUnionType) {
        reportTrees.put(caughtException, catchKeyword);
        unionTypes.add((UnionTypeTree) caughtException);
      }
      List<Type> handledInCatch = new ArrayList<>();
      for (TypeTree typeTree : caughtExceptionTypes(caughtException)) {
        Type type = typeTree.symbolType();
        if (type.isUnknown()) {
          return false;
        }
        typeByExceptions.put(typeTree, type);
        reportTrees.put(typeTree, withinUnionType ? typeTree : catchKeyword);
        handledInCatch.add(type);
        if (isMaskedCatch(type)) {
          unreachableTypes.add(typeTree);
        }
      }
      remaining.removeIf(thrown -> handledInCatch.stream().anyMatch(thrown::isSubtypeOf));
      previousHandled.addAll(handledInCatch);
      return true;
    }

    private boolean isMaskedCatch(Type type) {
      return isCheckedException(type)
        && allThrown.stream().anyMatch(thrown -> thrown.isSubtypeOf(type) || type.isSubtypeOf(thrown))
        && remaining.stream().noneMatch(thrown -> thrown.isSubtypeOf(type) || type.isSubtypeOf(thrown))
        && previousHandled.stream().anyMatch(prev -> prev.isSubtypeOf(type))
        && previousHandled.stream().noneMatch(type::isSubtypeOf);
    }

    private static boolean isCheckedException(Type type) {
      return type.isClass()
        && type.isSubtypeOf(JAVA_LANG_THROWABLE)
        && !type.isSubtypeOf("java.lang.RuntimeException")
        && !type.isSubtypeOf("java.lang.Error")
        && !type.is("java.lang.Exception")
        && !type.is(JAVA_LANG_THROWABLE);
    }
  }

  private static List<TypeTree> caughtExceptionTypes(TypeTree caughtException) {
    if (caughtException.is(Tree.Kind.UNION_TYPE)) {
      return ((UnionTypeTree) caughtException).typeAlternatives();
    }
    return Collections.singletonList(caughtException);
  }

  private void reportUnreachableCatch(List<TypeTree> unreachableTypes, Map<TypeTree, Type> typeByExceptions, Map<TypeTree, Tree> reportTrees, List<UnionTypeTree> unionTypes) {
    for (TypeTree type : typesToReport(unreachableTypes, unionTypes)) {
      reportIssue(reportTrees.get(type), message(reportTrees.get(type)), secondaries(type, typeByExceptions), null);
    }
  }

  private static List<TypeTree> typesToReport(List<TypeTree> unreachableTypes, List<UnionTypeTree> unionTypes) {
    List<TypeTree> typesToReport = new ArrayList<>(unreachableTypes);
    for (UnionTypeTree unionType : unionTypes) {
      List<TypeTree> typeAlternatives = unionType.typeAlternatives();
      if (unreachableTypes.containsAll(typeAlternatives)) {
        typesToReport.add(unionType);
        typesToReport.removeAll(typeAlternatives);
      }
    }
    return typesToReport;
  }

  private static String message(Tree reportTree) {
    if (reportTree.is(Tree.Kind.TOKEN)) {
      return "Remove or refactor this catch clause because it is unreachable, hidden by previous catch block(s).";
    }
    return "Remove this type because it is unreachable, hidden by previous catch block(s).";
  }

  private static List<Location> secondaries(TypeTree type, Map<TypeTree, Type> typeByExceptions) {
    List<Type> targets;
    if (type.is(Tree.Kind.UNION_TYPE)) {
      targets = ((UnionTypeTree) type).typeAlternatives()
        .stream()
        .map(typeByExceptions::get)
        .toList();
    } else {
      targets = Collections.singletonList(typeByExceptions.get(type));
    }
    return childrenExceptionTypes(targets, typeByExceptions);
  }

  private static List<Location> childrenExceptionTypes(List<Type> targets, Map<TypeTree, Type> exceptionTypes) {
    List<Location> secondaries = new ArrayList<>();
    targets.forEach(target -> {
      for (Map.Entry<TypeTree, Type> exceptionType : exceptionTypes.entrySet()) {
        TypeTree tree = exceptionType.getKey();
        Type type = exceptionType.getValue();
        if (!type.equals(target) && type.isSubtypeOf(target)) {
          secondaries.add(new Location("Already catch the exception", tree));
        }
      }
    });
    secondaries.sort(LOCATION_COMPARATOR);
    return secondaries;
  }

  private static final class ThrownTypes extends BaseTreeVisitor {
    private final Set<Type> thrown = new LinkedHashSet<>();
    private final Map<Symbol, List<Type>> preciseRethrowTypes = new HashMap<>();
    private boolean unknown;

    void scanTry(List<Tree> resources, Tree block) {
      for (Tree resource : resources) {
        scan(resource);
        addClose(resource instanceof VariableTree variable ? variable.type().symbolType() : ((ExpressionTree) resource).symbolType());
      }
      scan(block);
    }

    private void addClose(Type type) {
      if (type.isUnknown()) {
        unknown = true;
        return;
      }
      if (addCloseFromSuperClasses(type.symbol()) || addCloseFromInterfaces(type.symbol())) {
        return;
      }
      unknown = true;
    }

    private boolean addCloseFromSuperClasses(Symbol.TypeSymbol start) {
      Symbol.TypeSymbol current = start;
      while (current != null && !current.isUnknown()) {
        if (addDeclaredClose(current)) {
          return true;
        }
        Type superClass = current.superClass();
        current = superClass == null ? null : superClass.symbol();
      }
      return false;
    }

    private boolean addCloseFromInterfaces(Symbol.TypeSymbol start) {
      List<Symbol.TypeSymbol> declaring = new ArrayList<>();
      for (Type supertype : start.superTypes()) {
        Symbol.TypeSymbol symbol = supertype.symbol();
        if (symbol.isInterface() && closeMethod(symbol) != null) {
          declaring.add(symbol);
        }
      }
      List<Symbol.TypeSymbol> mostSpecific = mostSpecific(declaring);
      if (mostSpecific.isEmpty()) {
        return false;
      }
      addCloseIntersection(mostSpecific);
      return true;
    }

    private void addCloseIntersection(List<Symbol.TypeSymbol> mostSpecific) {
      List<Symbol.MethodSymbol> methods = new ArrayList<>();
      for (Symbol.TypeSymbol owner : mostSpecific) {
        Symbol.MethodSymbol method = closeMethod(owner);
        if (method == null || method.isUnknown()) {
          unknown = true;
          return;
        }
        methods.add(method);
      }
      for (Symbol.MethodSymbol method : methods) {
        for (Type thrownType : method.thrownTypes()) {
          if (coveredByAll(thrownType, methods)) {
            add(thrownType);
          }
        }
      }
    }

    private static boolean coveredByAll(Type thrownType, List<Symbol.MethodSymbol> methods) {
      return methods.stream()
        .allMatch(method -> method.thrownTypes().stream().anyMatch(thrownType::isSubtypeOf));
    }

    private static List<Symbol.TypeSymbol> mostSpecific(List<Symbol.TypeSymbol> declaring) {
      List<Symbol.TypeSymbol> result = new ArrayList<>();
      for (Symbol.TypeSymbol candidate : declaring) {
        boolean dominated = declaring.stream()
          .anyMatch(other -> other != candidate && other.type().isSubtypeOf(candidate.type()));
        if (!dominated) {
          result.add(candidate);
        }
      }
      return result;
    }

    private boolean addDeclaredClose(Symbol.TypeSymbol owner) {
      Symbol.MethodSymbol method = closeMethod(owner);
      if (method == null) {
        return false;
      }
      addAll(method);
      return true;
    }

    private static Symbol.MethodSymbol closeMethod(Symbol.TypeSymbol owner) {
      for (Symbol member : owner.memberSymbols()) {
        if (member instanceof Symbol.MethodSymbol method && "close".equals(method.name()) && method.parameterTypes().isEmpty()) {
          return method;
        }
      }
      return null;
    }

    private void addAll(Symbol.MethodSymbol method) {
      if (method.isUnknown()) {
        unknown = true;
        return;
      }
      method.thrownTypes().forEach(this::add);
    }

    private void add(Type type) {
      if (type.isUnknown()) {
        unknown = true;
        return;
      }
      if (type.isTypeVar()) {
        addTypeVariable(type);
        return;
      }
      if (!type.isClass()) {
        unknown = true;
        return;
      }
      thrown.add(type);
    }

    private void addTypeVariable(Type type) {
      List<Type> bounds = type.bounds().stream()
        .filter(bound -> bound.isTypeVar() || bound.isSubtypeOf(JAVA_LANG_THROWABLE))
        .toList();
      if (bounds.isEmpty()) {
        unknown = true;
        return;
      }
      bounds.forEach(this::add);
    }

    @Override
    public void visitMethodInvocation(MethodInvocationTree tree) {
      super.visitMethodInvocation(tree);
      addAll(tree.methodSymbol());
    }

    @Override
    public void visitNewClass(NewClassTree tree) {
      scan(tree.enclosingExpression());
      scan(tree.arguments());
      scanAnonymousInitializers(tree.classBody());
      addAll(tree.methodSymbol());
    }

    private void scanAnonymousInitializers(@Nullable ClassTree body) {
      if (body == null) {
        return;
      }
      for (Tree member : body.members()) {
        if (member.is(Tree.Kind.INITIALIZER) || isInstanceField(member)) {
          scan(member);
        }
      }
    }

    private static boolean isInstanceField(Tree member) {
      return member instanceof VariableTree variable && !variable.symbol().isStatic();
    }

    @Override
    public void visitThrowStatement(ThrowStatementTree tree) {
      super.visitThrowStatement(tree);
      ExpressionTree expr = ExpressionUtils.skipParentheses(tree.expression());
      if (expr instanceof IdentifierTree id && preciseRethrowTypes.containsKey(id.symbol())) {
        preciseRethrowTypes.get(id.symbol()).forEach(this::add);
        return;
      }
      add(tree.expression().symbolType());
    }

    @Override
    public void visitTryStatement(TryStatementTree tree) {
      ThrownTypes inner = new ThrownTypes();
      inner.preciseRethrowTypes.putAll(preciseRethrowTypes);
      inner.scanTry(tree.resourceList(), tree.block());
      List<Type> uncaught = new ArrayList<>(inner.thrown);
      List<Type> fromCatches = new ArrayList<>();
      boolean catchUnknown = false;
      for (CatchTree catchTree : tree.catches()) {
        ThrownTypes catchBody = scanCatch(catchTree, inner, uncaught);
        fromCatches.addAll(catchBody.thrown);
        catchUnknown |= catchBody.unknown;
      }
      if (completesNormally(tree.finallyBlock())) {
        unknown |= inner.unknown || catchUnknown;
        uncaught.forEach(thrown::add);
        thrown.addAll(fromCatches);
      }
      scan(tree.finallyBlock());
    }

    private ThrownTypes scanCatch(CatchTree catchTree, ThrownTypes inner, List<Type> uncaught) {
      List<Type> declared = caughtExceptionTypes(catchTree.parameter().type()).stream()
        .map(TypeTree::symbolType)
        .toList();
      Symbol paramSymbol = catchTree.parameter().symbol();
      ThrownTypes catchBody = new ThrownTypes();
      catchBody.preciseRethrowTypes.putAll(preciseRethrowTypes);
      if (!inner.unknown && !paramSymbol.isUnknown() && isEffectivelyFinal(paramSymbol)) {
        catchBody.preciseRethrowTypes.put(paramSymbol, narrowerMatchingTypes(uncaught, declared));
      }
      catchBody.scan(catchTree.block());
      uncaught.removeIf(thrownType -> declared.stream().anyMatch(thrownType::isSubtypeOf));
      return catchBody;
    }

    private static boolean completesNormally(@Nullable Tree tree) {
      if (tree == null) {
        return true;
      }
      if (tree.is(Tree.Kind.THROW_STATEMENT, Tree.Kind.RETURN_STATEMENT)) {
        return false;
      }
      if (tree.is(Tree.Kind.IF_STATEMENT)) {
        IfStatementTree ifStatement = (IfStatementTree) tree;
        return ifStatement.elseStatement() == null
          || completesNormally(ifStatement.thenStatement())
          || completesNormally(ifStatement.elseStatement());
      }
      if (tree.is(Tree.Kind.TRY_STATEMENT)) {
        BlockTree finallyBlock = ((TryStatementTree) tree).finallyBlock();
        return finallyBlock == null || completesNormally(finallyBlock);
      }
      if (!tree.is(Tree.Kind.BLOCK)) {
        return true;
      }
      for (StatementTree statement : ((BlockTree) tree).body()) {
        if (!completesNormally(statement)) {
          return false;
        }
      }
      return true;
    }

    private static List<Type> narrowerMatchingTypes(List<Type> uncaught, List<Type> declared) {
      List<Type> matching = new ArrayList<>();
      for (Type thrownType : uncaught) {
        for (Type d : declared) {
          if (thrownType.isSubtypeOf(d)) {
            matching.add(thrownType);
          } else if (d.isSubtypeOf(thrownType)) {
            matching.add(d);
          }
        }
      }
      return matching;
    }

    private static boolean isEffectivelyFinal(Symbol param) {
      return param.usages().stream().noneMatch(ThrownTypes::isAssigned);
    }

    private static boolean isAssigned(IdentifierTree usage) {
      Tree parent = ExpressionUtils.skipParenthesesUpwards(usage.parent());
      return parent instanceof AssignmentExpressionTree assignment
        && ExpressionUtils.skipParentheses(assignment.variable()) == usage;
    }

    @Override
    public void visitLambdaExpression(LambdaExpressionTree tree) {
      // Exceptions thrown inside a lambda body do not propagate to the enclosing try statement.
    }

    @Override
    public void visitMethodReference(MethodReferenceTree tree) {
      scan(tree.expression());
    }

    @Override
    public void visitClass(ClassTree tree) {
      // Exceptions thrown inside a nested or anonymous class do not propagate to the enclosing try statement.
    }
  }

}
