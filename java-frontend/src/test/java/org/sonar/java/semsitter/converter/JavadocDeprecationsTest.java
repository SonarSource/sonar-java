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

import java.util.List;
import org.junit.jupiter.api.Test;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.VariableTree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.all;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.convert;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.parse;

class JavadocDeprecationsTest {

  @Test
  void the_deprecated_tag_of_a_javadoc_deprecates_the_declaration() {
    JTypeFixtures.ServerDocument parsed = parse("Documented.java", """
      /** @deprecated gone */
      class Documented {
        /**
         * Text.
         * @deprecated
         */
        int field;

        /** Mentions the word deprecated in prose only. */
        void prose() {}

        /* @deprecated in a plain comment */
        void plain() {}

        void bare() {}

        /** @deprecated */
        void method() {}
      }
      """, 21);
    CompilationUnitTree unit = convert(parsed, node -> node, 21);

    assertThat(all(unit, ClassTree.class).get(0).symbol().isDeprecated()).isTrue();
    assertThat(all(unit, VariableTree.class).get(0).symbol().isDeprecated()).isTrue();
    List<MethodTree> methods = all(unit, MethodTree.class);
    assertThat(methods).extracting(method -> method.simpleName().name() + " " + method.symbol().isDeprecated())
      .contains("prose false", "plain false", "bare false", "method true");
  }
}
