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
import javax.annotation.CheckForNull;
import org.sonar.check.Rule;
import org.sonar.java.checks.helpers.QuickFixHelper;
import org.sonar.java.model.ExpressionUtils;
import org.sonar.java.model.SyntacticEquivalence;
import org.sonar.java.reporting.JavaQuickFix;
import org.sonar.java.reporting.JavaTextEdit;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.tree.AssignmentExpressionTree;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.VariableTree;

import static org.sonar.java.reporting.AnalyzerMessage.textSpanBetween;

@Rule(key = "S1656")
public class SelfAssignmentCheck extends IssuableSubscriptionVisitor {

  private static final String ISSUE_MESSAGE = "Remove or correct this useless self-assignment.";

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.ASSIGNMENT);
  }

  @Override
  public void visitNode(Tree tree) {
    AssignmentExpressionTree node = (AssignmentExpressionTree) tree;
    boolean syntactic = SyntacticEquivalence.areEquivalent(node.expression(), node.variable());
    if (syntactic || (!node.parent().is(Tree.Kind.VARIABLE) && isSemanticSelfAssignment(node))) {
      var issueBuilder = QuickFixHelper.newIssue(context)
        .forRule(this)
        .onTree(reportTree(node))
        .withMessage(ISSUE_MESSAGE);
      if (!node.parent().is(Tree.Kind.VARIABLE, Tree.Kind.ASSIGNMENT)) {
        issueBuilder.withQuickFix(() -> getQuickFix(node));
      }
      issueBuilder.report();
    }
  }

  private static boolean isSemanticSelfAssignment(AssignmentExpressionTree node) {
    Symbol target = assignedVariable(node.variable());
    return target != null && !target.isVolatile() && target.equals(assignedVariable(node.expression()));
  }

  @CheckForNull
  private static Symbol assignedVariable(ExpressionTree tree) {
    ExpressionTree expression = ExpressionUtils.skipParentheses(tree);
    IdentifierTree name = null;
    if (expression.is(Tree.Kind.IDENTIFIER)) {
      name = (IdentifierTree) expression;
    } else if (expression.is(Tree.Kind.MEMBER_SELECT)) {
      MemberSelectExpressionTree select = (MemberSelectExpressionTree) expression;
      if (isThisOrType(ExpressionUtils.skipParentheses(select.expression()))) {
        name = select.identifier();
      }
    }
    if (name == null || !name.symbol().isVariableSymbol() || name.symbol().isUnknown()) {
      return null;
    }
    return name.symbol();
  }

  private static boolean isThisOrType(ExpressionTree qualifier) {
    if (qualifier.is(Tree.Kind.IDENTIFIER)) {
      IdentifierTree owner = (IdentifierTree) qualifier;
      return "this".equals(owner.name()) || owner.symbol().isTypeSymbol();
    }
    if (qualifier.is(Tree.Kind.MEMBER_SELECT)) {
      IdentifierTree identifier = ((MemberSelectExpressionTree) qualifier).identifier();
      return !"this".equals(identifier.name()) && identifier.symbol().isTypeSymbol();
    }
    return false;
  }

  private static JavaQuickFix getQuickFix(AssignmentExpressionTree tree) {
    ClassTree classParent = (ClassTree) ExpressionUtils.getParentOfType(tree, Tree.Kind.CLASS, Tree.Kind.INTERFACE, Tree.Kind.RECORD, Tree.Kind.ENUM);
    MethodTree methodParent = (MethodTree) ExpressionUtils.getParentOfType(tree, Tree.Kind.METHOD, Tree.Kind.CONSTRUCTOR);
    String name = getName(tree.variable());

    boolean isMethodParameter = classParent != null && methodParent != null && methodParent.parameters().stream()
      .map(p -> p.simpleName().name())
      .anyMatch(p -> p.equals(name));

    if (isMethodParameter) {
      List<String> memberNames = classParent.members().stream()
        .filter(m -> m.is(Tree.Kind.VARIABLE))
        .map(VariableTree.class::cast)
        .map(m -> m.simpleName().name())
        .toList();

      if (memberNames.contains(name)) {
        return JavaQuickFix.newQuickFix("Disambiguate this self-assignment")
          .addTextEdit(JavaTextEdit.insertBeforeTree(tree.variable(), "this."))
          .build();
      }
    }

    return JavaQuickFix.newQuickFix("Remove this useless self-assignment")
      .addTextEdit(JavaTextEdit.removeTextSpan(textSpanBetween(tree, true,
        QuickFixHelper.nextToken(tree), true)))
      .build();
  }

  private static String getName(ExpressionTree variable) {
    if (variable.is(Tree.Kind.IDENTIFIER)) {
      return ((IdentifierTree) variable).name();
    }
    if (variable.is(Tree.Kind.MEMBER_SELECT)) {
      return ((MemberSelectExpressionTree) variable).identifier().name();
    }
    return "";
  }

  private static SyntaxToken reportTree(AssignmentExpressionTree node) {
    return node.operatorToken();
  }

}
