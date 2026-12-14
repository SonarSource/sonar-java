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
package org.sonar.plugins.java.api.tree;

import java.util.List;
import org.sonar.java.annotations.Beta;
import org.sonar.plugins.java.api.semantic.Type;

/**
 * Record pattern tree.
 * Introduced with Java 19 and JEP-405.
 * Finalized with Java 21 and JEP-440.
 *
 * <pre>
 *   case {@link #type()} ( {@link #patterns()} ) : ...
 *   case {@link #type()} ( {@link #patterns()} ) -> ...
 * </pre>
 *
 * @since Java 19
 */
@Beta
public interface RecordPatternTree extends PatternTree {

  TypeTree type();

  SyntaxToken openParenToken();

  List<PatternTree> patterns();

  /**
   * The record component types after generic type substitution, in the same order as {@link #patterns()}.
   * If the record pattern can be resolved, the returned list has the same size as {@link #patterns()}.
   * Returns an empty list if the record pattern could not be resolved.
   */
  default List<Type> componentTypes() {
    return List.of();
  }

  SyntaxToken closeParenToken();
}
