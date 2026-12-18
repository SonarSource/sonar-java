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
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import org.apache.commons.lang3.Strings;
import org.sonar.check.Rule;
import org.sonar.check.RuleProperty;
import org.sonar.java.model.LineUtils;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.JavaFileScannerContext;
import org.sonar.plugins.java.api.location.Position;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.ModuleDeclarationTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;
import org.sonar.plugins.java.api.tree.SyntaxTrivia;
import org.sonar.plugins.java.api.tree.SyntaxTrivia.CommentKind;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonarsource.analyzer.commons.annotations.DeprecatedRuleKey;

@DeprecatedRuleKey(ruleKey = "TrailingCommentCheck", repositoryKey = "squid")
@Rule(key = "S139")
public class TrailingCommentCheck extends IssuableSubscriptionVisitor {

  private static final String DEFAULT_LEGAL_COMMENT_PATTERN = "^\\s*+[^\\s]++$";
  private static final List<String> EXCLUDED_PATTERNS = Arrays.asList("NOSONAR", "NOPMD", "CHECKSTYLE:", "$NON-NLS");

  @RuleProperty(
    key = "legalTrailingCommentPattern",
    description = "Description Pattern for text of trailing comments that are allowed. By default, comments containing only one word.",
    defaultValue = DEFAULT_LEGAL_COMMENT_PATTERN)
  public String legalCommentPattern = DEFAULT_LEGAL_COMMENT_PATTERN;

  private final NavigableMap<Position, Position> documentedDeclarationRanges = new TreeMap<>();
  private Pattern pattern;
  private boolean ignoreMultipleOccurences;
  private Set<SyntaxToken> visitedTokens;
  private SyntaxToken previousToken;

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.TOKEN,
      Tree.Kind.VARIABLE,
      Tree.Kind.ENUM_CONSTANT,
      Tree.Kind.METHOD,
      Tree.Kind.CONSTRUCTOR,
      Tree.Kind.MODULE,
      Tree.Kind.PACKAGE,
      Tree.Kind.CLASS,
      Tree.Kind.ENUM,
      Tree.Kind.INTERFACE,
      Tree.Kind.ANNOTATION_TYPE,
      Tree.Kind.RECORD,
      Tree.Kind.IMPLICIT_CLASS);
  }

  @Override
  public void setContext(JavaFileScannerContext context) {
    previousToken = null;
    documentedDeclarationRanges.clear();
    if (pattern == null) {
      pattern = Pattern.compile(legalCommentPattern);
    }
    visitedTokens = new HashSet<>();
    super.setContext(context);
  }

  @Override
  public void leaveFile(JavaFileScannerContext context) {
    visitedTokens.clear();
  }

  @Override
  public void visitNode(Tree tree) {
    if (tree.is(Tree.Kind.VARIABLE)) {
      ignoreMultipleOccurences = true;
    }
    SyntaxToken firstToken = tree.firstToken();
    if (firstToken != null && hasAdjacentDocumentation(firstToken)) {
      SyntaxToken endToken = declarationEndToken(tree);
      if (endToken != null) {
        SyntaxToken startToken = tree.is(Tree.Kind.VARIABLE, Tree.Kind.ENUM_CONSTANT) ? endToken : firstToken;
        documentedDeclarationRanges.put(Position.startOf(startToken), Position.endOf(endToken));
      }
    }
  }

  @Override
  public void leaveNode(Tree tree) {
    if (tree.is(Tree.Kind.VARIABLE)) {
      ignoreMultipleOccurences = false;
    }
  }

  @Override
  public void visitToken(SyntaxToken syntaxToken) {
    if (ignoreMultipleOccurences && !visitedTokens.add(syntaxToken)) {
      return;
    }
    if (previousToken != null && !syntaxToken.trivias().isEmpty()) {
      int previousTokenLine = LineUtils.startLine(previousToken);
      if (LineUtils.startLine(syntaxToken) != previousTokenLine && !isInDocumentedDeclaration(previousToken)) {
        syntaxToken.trivias().stream()
          .filter(trivia -> LineUtils.startLine(trivia) == previousTokenLine)
          .map(SyntaxTrivia::commentContent)
          .map(String::trim)
          .filter(comment -> !pattern.matcher(comment).matches() && !containsExcludedPattern(comment))
          .forEach(comment -> addIssue(previousTokenLine, "Move this trailing comment on the previous empty line."));
      }
    }
    previousToken = syntaxToken;
  }

  private static boolean hasAdjacentDocumentation(SyntaxToken firstToken) {
    int declarationLine = LineUtils.startLine(firstToken);
    return firstToken.trivias().stream()
      .anyMatch(trivia -> trivia.isComment(CommentKind.JAVADOC, CommentKind.MARKDOWN) && LineUtils.endLine(trivia) >= declarationLine - 1);
  }

  @Nullable
  private static SyntaxToken declarationEndToken(Tree tree) {
    return switch (tree) {
      case ClassTree declaration -> declaration.openBraceToken();
      case MethodTree declaration -> declaration.block() == null ? declaration.semicolonToken() : declaration.block().openBraceToken();
      case ModuleDeclarationTree declaration -> declaration.openBraceToken();
      default -> tree.lastToken();
    };
  }

  private boolean isInDocumentedDeclaration(SyntaxToken token) {
    var range = documentedDeclarationRanges.floorEntry(Position.startOf(token));
    return range != null && !Position.endOf(token).isAfter(range.getValue());
  }

  private static boolean containsExcludedPattern(String comment) {
    for (String excludePattern : EXCLUDED_PATTERNS) {
      if (Strings.CI.contains(comment, excludePattern)) {
        return true;
      }
    }
    return false;
  }
}
