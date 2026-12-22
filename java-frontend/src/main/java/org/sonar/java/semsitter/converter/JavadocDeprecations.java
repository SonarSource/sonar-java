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
package org.sonar.java.semsitter.converter;

import java.util.regex.Pattern;
import org.sonar.java.semsitter.JSymbol;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;
import org.sonar.plugins.java.api.tree.SyntaxTrivia;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.VariableTree;

/** A declaration whose Javadoc carries the {@code @deprecated} tag is deprecated, annotation or not. */
final class JavadocDeprecations extends BaseTreeVisitor {

  private static final Pattern TAG = Pattern.compile("(?m)^[\\s*/]*@deprecated\\b");

  private JavadocDeprecations() {
  }

  static void mark(CompilationUnitTree unit) {
    new JavadocDeprecations().visitCompilationUnit(unit);
  }

  @Override
  public void visitClass(ClassTree tree) {
    mark(tree, tree.symbol());
    super.visitClass(tree);
  }

  @Override
  public void visitMethod(MethodTree tree) {
    mark(tree, tree.symbol());
    super.visitMethod(tree);
  }

  @Override
  public void visitVariable(VariableTree tree) {
    mark(tree, tree.symbol());
    super.visitVariable(tree);
  }

  private static void mark(Tree tree, Symbol symbol) {
    if (!(symbol instanceof JSymbol jSymbol) || jSymbol.isDeprecated()) {
      return;
    }
    SyntaxToken first = tree.firstToken();
    if (first == null) {
      return;
    }
    for (SyntaxTrivia trivia : first.trivias()) {
      if (trivia.comment().startsWith("/**") && TAG.matcher(trivia.comment()).find()) {
        jSymbol.deprecated(true);
        return;
      }
    }
  }
}
