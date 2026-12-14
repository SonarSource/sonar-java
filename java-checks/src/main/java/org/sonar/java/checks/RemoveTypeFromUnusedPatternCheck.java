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
import org.sonar.check.Rule;
import org.sonar.java.checks.helpers.QuickFixHelper;
import org.sonar.java.reporting.JavaQuickFix;
import org.sonar.java.reporting.JavaTextEdit;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.JavaVersion;
import org.sonar.plugins.java.api.JavaVersionAwareVisitor;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.PatternTree;
import org.sonar.plugins.java.api.tree.RecordPatternTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypePatternTree;
import org.sonar.plugins.java.api.tree.TypeTree;
import org.sonar.plugins.java.api.tree.VariableTree;

@Rule(key = "S7475")
public class RemoveTypeFromUnusedPatternCheck extends IssuableSubscriptionVisitor implements JavaVersionAwareVisitor {

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.RECORD_PATTERN);
  }

  @Override
  public void visitNode(Tree tree) {
    RecordPatternTree pattern = (RecordPatternTree) tree;
    List<PatternTree> patterns = pattern.patterns();
    List<Type> componentTypes = pattern.componentTypes();
    for (int i = 0; i < componentTypes.size(); i++) {
      if (patterns.get(i) instanceof TypePatternTree typePattern && hasRedundantType(typePattern.patternVariable(), componentTypes.get(i))) {
        VariableTree variable = typePattern.patternVariable();
        QuickFixHelper.newIssue(context)
          .forRule(this)
          .onTree(variable)
          .withMessage("Remove unused type from unnamed pattern")
          .withQuickFix(() -> getQuickFix(variable.type()))
          .report();
      }
    }
  }

  @Override
  public boolean isCompatibleWithJavaVersion(JavaVersion version) {
    return version.isJava22Compatible();
  }

  private static JavaQuickFix getQuickFix(TypeTree tree) {
    return JavaQuickFix.newQuickFix("Remove unused type")
      .addTextEdit(JavaTextEdit.removeTree(tree))
      .build();
  }

  private static boolean hasRedundantType(VariableTree variable, Type componentType) {
    TypeTree type = variable.type();
    if (!variable.simpleName().isUnnamedVariable() || type.is(Tree.Kind.INFERED_TYPE)) {
      return false;
    }
    if (type.is(Tree.Kind.VAR_TYPE)) {
      return true;
    }
    return !componentType.isUnknown() && componentType.isSubtypeOf(type.symbolType());
  }
}
