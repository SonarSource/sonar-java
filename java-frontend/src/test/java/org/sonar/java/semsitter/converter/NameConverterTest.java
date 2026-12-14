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
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonarsource.semsitter.wire.Node;
import org.sonarsource.semsitter.wire.Ref;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.all;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.convert;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.parse;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.text;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.unresolved;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.where;

class NameConverterTest {

  private static final Predicate<Node> REFERENCE = node -> node.getRefsCount() > 0;

  @Test
  void a_static_import_of_a_missing_type_brings_in_nothing() {
    JTypeFixtures.ServerDocument parsed = parse("Unresolved.java", """
      import static com.missing.Helper.*;
      class Unresolved {
        void f(int argument) {
          int x = argument;
        }
      }
      """, 21);
    Predicate<Node> argument = REFERENCE.and(text("argument"));
    CompilationUnitTree unit = convert(parsed, where(argument, node -> unresolved(node.toBuilder().setText("help").build())), 21);

    assertThat(describe(unit, "help")).isNotEmpty().containsOnly(".!unknown! !Unknown!");
  }

  @Test
  void a_type_name_denotes_its_single_type_import() {
    JTypeFixtures.ServerDocument parsed = parse("Imports.java", """
      import java.util.List;
      class Imports {
        List<String> xs;
      }
      """, 21);
    Predicate<Node> list = REFERENCE.and(text("List"));
    CompilationUnitTree unit = convert(parsed, where(list, node -> node.toBuilder().clearRefs()
      .addRefs(Ref.newBuilder().setAccess("ref").setOutcome("bound").setTarget("java.util.Collection`1")).build()), 21);

    assertThat(describe(unit, "List")).isNotEmpty().allMatch(description -> description.endsWith(" java.util.List"));
  }

  @Test
  void an_unresolved_name_is_the_field_a_static_import_brings_in() {
    JTypeFixtures.ServerDocument parsed = parse("StaticImports.java", """
      import static java.lang.Math.PI;
      import static java.lang.Math.*;
      import static java.util.concurrent.TimeUnit.SECONDS;
      class StaticImports {
        double area(double radius) {
          Object u = SECONDS;
          return PI * E * radius;
        }
      }
      """, 21);
    Predicate<Node> imported = REFERENCE.and(text("PI").or(text("E")).or(text("SECONDS")).or(text("radius")));
    CompilationUnitTree unit = convert(parsed, where(imported, ConversionStateFixtures::unresolved), 21);

    assertThat(describe(unit, "PI")).isNotEmpty().containsOnly("Math.PI double");
    assertThat(describe(unit, "E")).isNotEmpty().containsOnly("Math.E double");
    assertThat(describe(unit, "SECONDS")).isNotEmpty().containsOnly("TimeUnit.SECONDS java.util.concurrent.TimeUnit");
    assertThat(describe(unit, "radius")).contains(".!unknown! !Unknown!");
  }

  @Test
  void an_unresolved_name_is_the_field_of_its_enclosing_type_first() {
    JTypeFixtures.ServerDocument parsed = parse("EnclosingField.java", """
      class EnclosingField {
        int count;
        int inc() {
          count = count + 1;
          return count;
        }
      }
      """, 21);
    Predicate<Node> count = REFERENCE.and(text("count"));
    CompilationUnitTree unit = convert(parsed, where(count, ConversionStateFixtures::unresolved), 21);

    assertThat(describe(unit, "count")).hasSize(4).containsOnly("EnclosingField.count int");
  }

  private static List<String> describe(CompilationUnitTree unit, String name) {
    return all(unit, IdentifierTree.class).stream()
      .filter(identifier -> name.equals(identifier.name()) && !inImport(identifier))
      .map(identifier -> (identifier.symbol().owner() == null ? "" : identifier.symbol().owner().name()) + "." + identifier.symbol().name() + " " + identifier.symbolType().fullyQualifiedName())
      .toList();
  }

  private static boolean inImport(IdentifierTree identifier) {
    for (var current = identifier.parent(); current != null; current = current.parent()) {
      if (current.is(org.sonar.plugins.java.api.tree.Tree.Kind.IMPORT)) {
        return true;
      }
    }
    return false;
  }
}
