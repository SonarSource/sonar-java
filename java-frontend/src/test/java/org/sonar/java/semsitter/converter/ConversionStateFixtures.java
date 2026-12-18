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

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import org.sonar.java.model.JParseResult;
import org.sonar.java.model.JavaTree;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonarsource.semsitter.wire.Document;
import org.sonarsource.semsitter.wire.Node;
import org.sonarsource.semsitter.wire.Ref;

/**
 * Queries the pinned SemSitter server for inline Java snippets and optionally mutates the returned CST document to
 * exercise converter edge cases.
 */
final class ConversionStateFixtures {

  private ConversionStateFixtures() {
  }

  static JTypeFixtures.ServerDocument parse(String relativePath, String source, int javaVersion) {
    return JTypeFixtures.parseWithServer(relativePath, source, javaVersion);
  }

  static CompilationUnitTree convert(JTypeFixtures.ServerDocument serverDoc, UnaryOperator<Node> change, int javaVersion) {
    return convert(mutate(serverDoc.document(), change), serverDoc.types(), javaVersion);
  }

  static CompilationUnitTree convert(Document document, Function<Set<String>, JsonObject> types, int javaVersion) {
    JParseResult result = SemSitterAstConverter.convert(document, types, true, javaVersion);
    try {
      return result.get();
    } catch (Exception e) {
      if (e instanceof RuntimeException runtime) {
        throw runtime;
      }
      throw new IllegalStateException(e);
    }
  }

  /** The document with {@code change} applied to every node of its tree, children first. */
  static Document mutate(Document document, UnaryOperator<Node> change) {
    return document.toBuilder().setTree(mutate(document.getTree(), change)).build();
  }

  private static Node mutate(Node node, UnaryOperator<Node> change) {
    Node.Builder builder = node.toBuilder().clearChildren();
    node.getChildrenList().forEach(child -> builder.addChildren(mutate(child, change)));
    return change.apply(builder.build());
  }

  /** Applies {@code change} to the nodes {@code selected} picks, and leaves the other nodes as they are. */
  static UnaryOperator<Node> where(Predicate<Node> selected, UnaryOperator<Node> change) {
    return node -> selected.test(node) ? change.apply(node) : node;
  }

  static Predicate<Node> text(String text) {
    return node -> text.equals(node.getText());
  }

  static Predicate<Node> kind(String kind) {
    return node -> kind.equals(node.getKind());
  }

  /** The node as SemSitter answers a name it could not resolve. */
  static Node unresolved(Node node) {
    return node.toBuilder().clearRefs().addRefs(Ref.newBuilder().setAccess("r").setOutcome("unresolved")).build();
  }

  static Node leaf(String kind, String text, int line, int col) {
    return Node.newBuilder().setKind(kind).setText(text).setStartLine(line).setStartCol(col).setEndLine(line).setEndCol(col + text.length()).build();
  }

  static Node inner(String kind, Node... children) {
    Node.Builder builder = Node.newBuilder().setKind(kind).setNamed(true);
    for (Node child : children) {
      builder.addChildren(child);
    }
    if (children.length > 0) {
      builder.setStartLine(children[0].getStartLine()).setStartCol(children[0].getStartCol());
    }
    return builder.build();
  }

  static <T extends Tree> List<T> all(Tree root, Class<T> type) {
    List<T> found = new ArrayList<>();
    collect(root, type, found);
    return found;
  }

  private static <T extends Tree> void collect(Tree tree, Class<T> type, List<T> found) {
    if (type.isInstance(tree)) {
      found.add(type.cast(tree));
    }
    if (tree instanceof JavaTree javaTree && !javaTree.isLeaf()) {
      for (Tree child : javaTree.getChildren()) {
        if (child != null) {
          collect(child, type, found);
        }
      }
    }
  }
}
