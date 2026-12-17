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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.sonar.check.Rule;
import org.sonar.java.checks.helpers.ExpressionsHelper;
import org.sonar.java.checks.helpers.QuickFixHelper;
import org.sonar.java.model.JavaTree;
import org.sonar.java.reporting.AnalyzerMessage;
import org.sonar.java.reporting.JavaQuickFix;
import org.sonar.java.reporting.JavaTextEdit;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.semantic.Sema;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.SymbolMetadata;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.ArrayTypeTree;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.CaseLabelTree;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.ExpressionTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.ImportTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodReferenceTree;
import org.sonar.plugins.java.api.tree.PackageDeclarationTree;
import org.sonar.plugins.java.api.tree.SwitchTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;
import org.sonar.plugins.java.api.tree.SyntaxTrivia;
import org.sonar.plugins.java.api.tree.SyntaxTrivia.CommentKind;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.TypeCastTree;
import org.sonarsource.analyzer.commons.annotations.DeprecatedRuleKey;

@DeprecatedRuleKey(ruleKey = "UselessImportCheck", repositoryKey = "squid")
@Rule(key = "S1128")
public class UselessImportCheck extends IssuableSubscriptionVisitor {

  private static final Pattern NON_WORDS_CHARACTERS = Pattern.compile("\\W+");
  private static final Pattern JAVADOC_REFERENCE = Pattern.compile("\\{@link[^\\{\\}]++\\}|(@see|@throws)[^\r\n]++[\r\n]");
  private static final Pattern MARKDOWN_REFERENCE = Pattern.compile("\\[[^\\[\\]\\r\\n]++\\]");

  @Override
  public List<Tree.Kind> nodesToVisit() {
    return List.of(Tree.Kind.COMPILATION_UNIT);
  }

  @Override
  public void visitNode(Tree tree) {
    if (context.getSemanticModel() == null) {
      return;
    }
    CompilationUnitTree compilationUnit = (CompilationUnitTree) tree;
    if (compilationUnit.moduleDeclaration() != null) {
      return;
    }

    List<ImportTree> imports = compilationUnit.imports().stream()
      .filter(importTree -> importTree.is(Tree.Kind.IMPORT))
      .map(ImportTree.class::cast)
      .toList();
    if (imports.isEmpty() || isSuppressedByTopLevelTypes(compilationUnit)) {
      return;
    }

    PackageDeclarationTree packageDeclaration = compilationUnit.packageDeclaration();
    String currentPackage = packageDeclaration == null ? "" : ExpressionsHelper.concatenate(packageDeclaration.packageName());

    UsageCollector collector = new UsageCollector();
    collector.collect(compilationUnit);

    List<IdentifierTree> outOfScope = collector.identifiers.stream()
      .filter(identifier -> !isInFileScope(identifier))
      .toList();
    List<SingleImport> singleImports = imports.stream()
      .filter(importTree -> !isModuleImport(importTree))
      .map(UselessImportCheck::toSingleImport)
      .filter(Objects::nonNull)
      .toList();
    List<IdentifierTree> onDemandIdentifiers = outOfScope.stream()
      .filter(id -> singleImports.stream().noneMatch(single -> usesSingle(single, id)))
      .toList();
    boolean hasModuleImport = imports.stream().anyMatch(UselessImportCheck::isModuleImport);
    boolean hasUnknownIdentifier = !hasModuleImport && onDemandIdentifiers.stream().anyMatch(id -> id.symbol().isUnknown());

    ImportContext importContext = new ImportContext(
      imports,
      singleImports,
      currentPackage,
      outOfScope,
      onDemandIdentifiers,
      collector.commentWords,
      hasUnknownIdentifier
    );
    Set<String> seen = new HashSet<>();
    for (ImportTree importTree : imports) {
      checkImport(importTree, seen, importContext);
    }
  }

  private static boolean isSuppressedByTopLevelTypes(CompilationUnitTree compilationUnit) {
    List<Tree> types = compilationUnit.types().stream()
      .filter(t -> !t.is(Tree.Kind.EMPTY_STATEMENT))
      .toList();
    return !types.isEmpty() && types.stream().allMatch(UselessImportCheck::suppressesUnused);
  }

  private static boolean suppressesUnused(Tree typeTree) {
    if (!(typeTree instanceof ClassTree classTree)) {
      return false;
    }
    List<SymbolMetadata.AnnotationValue> values = classTree.symbol().metadata().valuesForAnnotation("java.lang.SuppressWarnings");
    if (values == null) {
      return false;
    }
    return values.stream().anyMatch(v -> hasUnusedSuppression(v.value()));
  }

  private static boolean hasUnusedSuppression(Object value) {
    if (value instanceof String s) {
      return "unused".equals(s) || "all".equals(s);
    }
    if (value instanceof Object[] arr) {
      for (Object item : arr) {
        if (hasUnusedSuppression(item)) {
          return true;
        }
      }
    }
    return false;
  }

  private static boolean isModuleImport(ImportTree importTree) {
    return importTree instanceof JavaTree.ImportTreeImpl impl && impl.isModule();
  }

  @Nullable
  private static SingleImport toSingleImport(ImportTree importTree) {
    String importName = ExpressionsHelper.concatenate((ExpressionTree) importTree.qualifiedIdentifier());
    if (importName.endsWith(".*")) {
      return null;
    }
    String simpleName = extractLastName(importName);
    String qualifier = importName.substring(0, Math.max(0, importName.lastIndexOf('.'))).replace('$', '.');
    String dotted = importName.replace('$', '.');
    return new SingleImport(importTree, simpleName, qualifier, dotted);
  }

  private void checkImport(ImportTree importTree, Set<String> seen, ImportContext importContext) {
    String importName = ExpressionsHelper.concatenate((ExpressionTree) importTree.qualifiedIdentifier());
    boolean isModule = isModuleImport(importTree);
    String key = (isModule ? "module " : "") + importKey(importTree, importName);
    if (!seen.add(key)) {
      report(importTree, importContext.imports(), "Remove this duplicated import.");
      return;
    }
    if (isModule) {
      return;
    }
    if (isJavaLangImport(importName)) {
      report(importTree, importContext.imports(), "Remove this unnecessary import: java.lang classes are always implicitly imported.");
      return;
    }
    boolean onDemand = importName.endsWith(".*");
    String baseName = onDemand ? importName.substring(0, importName.length() - 2) : importName;
    if (!importTree.isStatic() && isImportFromSamePackage(baseName, onDemand, importContext.currentPackage())) {
      report(importTree, importContext.imports(), "Remove this unnecessary import: same package classes are always implicitly imported.");
      return;
    }
    if (!isUsed(importTree, importName, baseName, onDemand, importContext)) {
      report(importTree, importContext.imports(), "Remove this unused import '" + baseName + "'.");
    }
  }

  private void report(ImportTree importTree, List<ImportTree> imports, String message) {
    QuickFixHelper.newIssue(context)
      .forRule(this)
      .onTree(importTree.qualifiedIdentifier())
      .withMessage(message)
      .withQuickFix(() -> quickFix(importTree, imports))
      .report();
  }

  private static String importKey(ImportTree importTree, String importName) {
    return (importTree.isStatic() ? "static " : "") + importName;
  }

  private static boolean isImportFromSamePackage(String baseName, boolean onDemand, String currentPackage) {
    if (currentPackage.isEmpty()) {
      return false;
    }
    if (onDemand) {
      return baseName.equals(currentPackage);
    }
    int lastDot = baseName.lastIndexOf('.');
    return lastDot >= 0 && baseName.substring(0, lastDot).equals(currentPackage);
  }

  private static boolean isJavaLangImport(String reference) {
    return reference.startsWith("java.lang.") && reference.indexOf('.', "java.lang.".length()) == -1;
  }

  private boolean isUsed(
    ImportTree importTree,
    String importName,
    String baseName,
    boolean onDemand,
    ImportContext importContext
  ) {
    if (onDemand) {
      String owner = baseName.replace('$', '.');
      Set<String> uncoveredCommentWords = uncoveredCommentWords(importTree, owner, importContext);
      return importContext.hasUnknownIdentifier()
        || isReferencedInComments(importTree, owner, uncoveredCommentWords)
        || importContext.onDemandIdentifiers().stream().anyMatch(identifier -> usesOnDemand(importTree, owner, identifier));
    }
    String simpleName = extractLastName(importName);
    if (importContext.commentWords().contains(simpleName)) {
      return true;
    }
    String qualifier = baseName.substring(0, Math.max(0, baseName.lastIndexOf('.'))).replace('$', '.');
    String dotted = baseName.replace('$', '.');
    SingleImport single = new SingleImport(importTree, simpleName, qualifier, dotted);
    return importContext.outOfScope().stream().anyMatch(identifier -> usesSingle(single, identifier));
  }

  private static Set<String> uncoveredCommentWords(ImportTree importTree, String owner, ImportContext importContext) {
    if (importContext.commentWords().isEmpty() || importContext.singleImports().isEmpty()) {
      return importContext.commentWords();
    }
    return importContext.commentWords().stream()
      .filter(word -> importContext.singleImports().stream().noneMatch(single -> coversCommentWord(single, importTree, owner, word)))
      .collect(Collectors.toSet());
  }

  private static boolean coversCommentWord(SingleImport single, ImportTree onDemandImport, String owner, String word) {
    return single.simpleName().equals(word)
      && (single.tree().isStatic() == onDemandImport.isStatic() || single.qualifier().equals(owner));
  }

  private boolean usesOnDemand(ImportTree importTree, String owner, IdentifierTree identifier) {
    Symbol symbol = identifier.symbol();
    if (symbol.isUnknown()) {
      return false;
    }
    if (isConstructorSymbol(symbol)) {
      return (symbol.owner() instanceof Symbol.TypeSymbol ownerType
        && matchesOnDemandType(ownerType, owner, importTree.isStatic()))
        || writtenTypeMatches(identifier, type -> matchesOnDemandType(type.symbol(), owner, importTree.isStatic()));
    }
    if (importTree.isStatic()) {
      return symbol.isTypeSymbol()
        ? matchesOnDemandType((Symbol.TypeSymbol) symbol, owner, true)
        : isMemberOf(symbol, owner);
    }
    return symbol.isTypeSymbol() && matchesOnDemandType((Symbol.TypeSymbol) symbol, owner, false);
  }

  private boolean matchesOnDemandType(Symbol.TypeSymbol typeSymbol, String owner, boolean staticImport) {
    if (staticImport && !isStaticTypeMember(typeSymbol)) {
      return false;
    }
    if (directlyIn(dottedType(typeSymbol), owner)) {
      return true;
    }
    return typeSymbol.owner() instanceof Symbol.TypeSymbol declaringType && isSubtypeOfOwner(owner, declaringType);
  }

  private static boolean isStaticTypeMember(Symbol.TypeSymbol typeSymbol) {
    return typeSymbol.isStatic() || typeSymbol.isInterface() || typeSymbol.isEnum();
  }

  private static boolean isConstructorSymbol(Symbol symbol) {
    return symbol.isMethodSymbol() && ("<init>".equals(symbol.name()) || "<factory>".equals(symbol.name()));
  }

  private static boolean writtenTypeMatches(IdentifierTree identifier, Predicate<Type> predicate) {
    Type written = identifier.symbolType();
    return written != null && !written.isUnknown() && predicate.test(written.erasure());
  }

  private boolean usesSingle(SingleImport single, IdentifierTree identifier) {
    if (!identifier.name().equals(single.simpleName())) {
      return false;
    }
    Symbol symbol = identifier.symbol();
    if (symbol.isUnknown()) {
      return true;
    }
    if (!single.tree().isStatic()) {
      return denotesType(symbol, single.simpleName(), single.qualifier(), single.dotted(), identifier, false);
    }
    return isMemberOf(symbol, single.qualifier())
      || denotesType(symbol, single.simpleName(), single.qualifier(), single.dotted(), identifier, true);
  }

  private boolean denotesType(
    Symbol symbol,
    String simpleName,
    String qualifier,
    String dottedName,
    IdentifierTree identifier,
    boolean staticImport
  ) {
    if (symbol.isTypeSymbol()) {
      return matchesSingleType((Symbol.TypeSymbol) symbol, simpleName, qualifier, dottedName, staticImport);
    }
    if (!isConstructorSymbol(symbol)) {
      return false;
    }
    if (symbol.owner() instanceof Symbol.TypeSymbol owner
      && matchesSingleType(owner, simpleName, qualifier, dottedName, staticImport)) {
      return true;
    }
    return writtenTypeMatches(identifier, type -> matchesSingleType(type.symbol(), simpleName, qualifier, dottedName, staticImport));
  }

  private boolean matchesSingleType(
    Symbol.TypeSymbol typeSymbol,
    String simpleName,
    String qualifier,
    String dottedName,
    boolean staticImport
  ) {
    if (staticImport && !isStaticTypeMember(typeSymbol)) {
      return false;
    }
    if (dottedType(typeSymbol).equals(dottedName)) {
      return true;
    }
    return simpleName.equals(typeSymbol.name())
      && typeSymbol.owner() instanceof Symbol.TypeSymbol declaringType
      && isSubtypeOfOwner(qualifier, declaringType);
  }

  private boolean isMemberOf(Symbol symbol, String qualifier) {
    if (!symbol.isStatic() || !(symbol.owner() instanceof Symbol.TypeSymbol owner)) {
      return false;
    }
    return dottedType(owner).equals(qualifier) || isSubtypeOfOwner(qualifier, owner);
  }

  private boolean isSubtypeOfOwner(String qualifier, Symbol.TypeSymbol owner) {
    if (context.getSemanticModel() instanceof Sema sema) {
      Type imported = resolveClassType(sema, qualifier);
      return !imported.isUnknown() && imported.isSubtypeOf(owner.type().erasure());
    }
    return false;
  }

  private static Type resolveClassType(Sema sema, String dottedName) {
    Type type = sema.getClassType(dottedName);
    if (type != null && !type.isUnknown()) {
      return type;
    }
    String candidate = dottedName;
    int lastDot = candidate.lastIndexOf('.');
    while (lastDot > 0) {
      candidate = candidate.substring(0, lastDot) + '$' + candidate.substring(lastDot + 1);
      type = sema.getClassType(candidate);
      if (type != null && !type.isUnknown()) {
        return type;
      }
      lastDot = candidate.lastIndexOf('.');
    }
    return Type.UNKNOWN;
  }

  private boolean isReferencedInComments(ImportTree importTree, String owner, Set<String> commentWords) {
    if (commentWords.isEmpty() || !(context.getSemanticModel() instanceof Sema sema)) {
      return false;
    }
    Type ownerType = resolveClassType(sema, owner);
    if (!ownerType.isUnknown()) {
      return hasMemberMentionedInComments(ownerType.symbol(), importTree.isStatic(), commentWords, new HashSet<>());
    }
    if (importTree.isStatic()) {
      return false;
    }
    return commentWords.stream().anyMatch(word -> !sema.getClassType(owner + "." + word).isUnknown());
  }

  private static boolean hasMemberMentionedInComments(
    Symbol.TypeSymbol typeSymbol,
    boolean staticImport,
    Set<String> commentWords,
    Set<Symbol> visited
  ) {
    if (typeSymbol.isUnknown() || !visited.add(typeSymbol)) {
      return false;
    }
    for (String word : commentWords) {
      if (hasMatchingMember(typeSymbol, word, staticImport)) {
        return true;
      }
    }
    return Stream.concat(Stream.ofNullable(typeSymbol.superClass()), typeSymbol.interfaces().stream())
      .anyMatch(superType -> hasMemberMentionedInComments(superType.symbol(), staticImport, commentWords, visited));
  }

  private static boolean hasMatchingMember(Symbol.TypeSymbol typeSymbol, String word, boolean staticImport) {
    for (Symbol member : typeSymbol.lookupSymbols(word)) {
      if (matchesCommentMember(member, staticImport)) {
        return true;
      }
    }
    return false;
  }

  private static boolean matchesCommentMember(Symbol member, boolean staticImport) {
    if (staticImport) {
      return member.isStatic() || (member.isTypeSymbol() && isStaticTypeMember((Symbol.TypeSymbol) member));
    }
    return member.isTypeSymbol();
  }

  private static boolean directlyIn(String type, String qualifier) {
    return type.startsWith(qualifier + ".") && type.indexOf('.', qualifier.length() + 1) < 0;
  }

  private static String dottedType(Symbol symbol) {
    return symbol.type().fullyQualifiedName().replace('$', '.');
  }

  private static boolean isInFileScope(IdentifierTree identifier) {
    Symbol symbol = identifier.symbol();
    if (symbol.isUnknown()) {
      return false;
    }
    if (symbol.isTypeSymbol() && isInMemberScope(identifier, symbol)) {
      return true;
    }
    return symbol.declaration() != null && isInScope(symbol, identifier);
  }

  private static boolean isInMemberScope(IdentifierTree identifier, Symbol type) {
    Symbol owner = type.owner();
    if (owner == null || !owner.isTypeSymbol()) {
      return false;
    }
    Tree previous = identifier;
    for (Tree current = identifier.parent(); current != null; previous = current, current = current.parent()) {
      if (current instanceof ClassTree classTree
        && !isOutsideBody(classTree, previous)
        && isOwnerReachableFrom(classTree.symbol(), owner, new HashSet<>())) {
        return true;
      }
    }
    return false;
  }

  private static boolean isOwnerReachableFrom(Symbol.TypeSymbol candidate, Symbol owner, Set<Symbol> visited) {
    if (candidate.type().fullyQualifiedName().equals(owner.type().fullyQualifiedName())) {
      return true;
    }
    if (candidate.declaration() == null || !visited.add(candidate)) {
      return false;
    }
    return Stream.concat(Stream.ofNullable(candidate.superClass()), candidate.interfaces().stream())
      .anyMatch(superType -> isOwnerReachableFrom(superType.symbol(), owner, visited));
  }

  private static boolean isInScope(Symbol symbol, IdentifierTree identifier) {
    if (!(symbol.owner() instanceof Symbol.TypeSymbol owner) || owner.isUnknown()) {
      return true;
    }
    boolean incompleteHierarchy = false;
    boolean inScope = false;
    Tree previous = identifier;
    for (Tree tree = identifier.parent(); tree != null; previous = tree, tree = tree.parent()) {
      if (!(tree instanceof ClassTree declared) || isOutsideBody(declared, previous)) {
        continue;
      }
      Symbol.TypeSymbol enclosing = declared.symbol();
      if (enclosing.equals(owner)) {
        return true;
      }
      incompleteHierarchy |= declared.superClass() != null && declared.superClass().symbolType().isUnknown();
      inScope |= enclosing.type().isSubtypeOf(owner.type().erasure());
    }
    return inScope && !(symbol.isMethodSymbol() && incompleteHierarchy);
  }

  private static boolean isOutsideBody(ClassTree declared, Tree child) {
    return child == declared.modifiers()
      || child == declared.typeParameters()
      || child == declared.superClass()
      || child == declared.superInterfaces()
      || child == declared.permittedTypes();
  }

  private static String extractLastName(String reference) {
    int lastIndexOfDot = reference.lastIndexOf('.');
    return lastIndexOfDot == -1 ? reference : reference.substring(lastIndexOfDot + 1);
  }

  private static JavaQuickFix quickFix(ImportTree importTree, List<ImportTree> imports) {
    int indexOfImport = imports.indexOf(importTree);
    boolean isLastImport = indexOfImport == imports.size() - 1;
    JavaQuickFix.Builder quickFix = JavaQuickFix.newQuickFix("Remove the %simport", importTree.isStatic() ? "static " : "");
    if (imports.size() == 1) {
      quickFix.addTextEdit(JavaTextEdit.removeTree(importTree));
    } else if (!isLastImport) {
      ImportTree nextImport = imports.get(indexOfImport + 1);
      quickFix.addTextEdit(JavaTextEdit.removeTextSpan(AnalyzerMessage.textSpanBetween(importTree, true, nextImport, false)));
    } else {
      ImportTree previousImport = imports.get(indexOfImport - 1);
      quickFix.addTextEdit(JavaTextEdit.removeTextSpan(AnalyzerMessage.textSpanBetween(previousImport, false, importTree, true)));
    }
    return quickFix.build();
  }

  private record SingleImport(ImportTree tree, String simpleName, String qualifier, String dotted) {
  }

  private record ImportContext(
    List<ImportTree> imports,
    List<SingleImport> singleImports,
    String currentPackage,
    List<IdentifierTree> outOfScope,
    List<IdentifierTree> onDemandIdentifiers,
    Set<String> commentWords,
    boolean hasUnknownIdentifier
  ) {
  }

  private static final class UsageCollector extends BaseTreeVisitor {
    private final List<IdentifierTree> identifiers = new ArrayList<>();
    private final Set<String> commentWords = new HashSet<>();

    void collect(CompilationUnitTree unit) {
      scan(unit.packageDeclaration());
      scan(unit.types());
      collectCommentWords(unit);
    }

    @Override
    public void visitIdentifier(IdentifierTree tree) {
      if (!isEnumSwitchCaseLabel(tree) && !tree.isUnnamedVariable()) {
        identifiers.add(tree);
      }
      super.visitIdentifier(tree);
    }

    private static boolean isEnumSwitchCaseLabel(IdentifierTree tree) {
      Tree parent = tree.parent();
      if (!(parent instanceof CaseLabelTree) || parent.parent() == null) {
        return false;
      }
      Tree switchTree = parent.parent().parent();
      return switchTree instanceof SwitchTree sw && sw.expression().symbolType().symbol().isEnum();
    }

    @Override
    public void visitArrayType(ArrayTypeTree tree) {
      scan(tree.annotations());
      super.visitArrayType(tree);
    }

    @Override
    public void visitMemberSelectExpression(MemberSelectExpressionTree tree) {
      scan(tree.annotations());
      scan(tree.expression());
      scan(tree.identifier().annotations());
    }

    @Override
    public void visitMethodReference(MethodReferenceTree tree) {
      scan(tree.expression());
      scan(tree.typeArguments());
      scan(tree.method().annotations());
    }

    @Override
    public void visitTypeCast(TypeCastTree tree) {
      super.visitTypeCast(tree);
      scan(tree.bounds());
    }

    void collectCommentWords(Tree root) {
      if (root instanceof SyntaxToken token) {
        for (SyntaxTrivia trivia : token.trivias()) {
          extractCommentWords(trivia);
        }
        return;
      }
      if (root instanceof JavaTree javaTree && !javaTree.isLeaf()) {
        for (Tree child : javaTree.getChildren()) {
          collectCommentWords(child);
        }
      }
    }

    private void extractCommentWords(SyntaxTrivia syntaxTrivia) {
      String comment = syntaxTrivia.comment();
      Matcher matcher;
      if (syntaxTrivia.isComment(CommentKind.JAVADOC)) {
        matcher = JAVADOC_REFERENCE.matcher(comment);
      } else if (syntaxTrivia.isComment(CommentKind.MARKDOWN)) {
        matcher = MARKDOWN_REFERENCE.matcher(comment);
      } else {
        return;
      }
      while (matcher.find()) {
        String line = matcher.group(0);
        commentWords.addAll(NON_WORDS_CHARACTERS.splitAsStream(line)
          .filter(w -> !w.isEmpty())
          .collect(Collectors.toSet()));
      }
    }
  }

}
