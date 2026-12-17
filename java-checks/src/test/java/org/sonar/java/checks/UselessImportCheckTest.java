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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.java.checks.verifier.CheckVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.checks.verifier.TestUtils.mainCodeSourcesPath;
import static org.sonar.java.checks.verifier.TestUtils.nonCompilingTestSourcesPath;

class UselessImportCheckTest {

  @Test
  void detected_with_package() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/WithinPackage.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void quickFixes() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/WithQuickFixes.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();

    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/WithQuickFixesSingleImport.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void records() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/records.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void detected_within_package_info() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/package-info.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void no_semantic() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/UselessImportCheck/NoSemanticWithPackage.java"))
      .withCheck(new UselessImportCheck())
      .withoutSemantic()
      .verifyNoIssues();
  }

  @Test
  void detected_without_package() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("WithoutPackage.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void with_module() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("module/module-info.java"))
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void with_compiling_module() {
    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("module-info.java"))
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void types_hidden_by_non_public_member_types_in_the_release_api() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/HiddenMemberTypes.java"))
      .withCheck(new UselessImportCheck())
      .withJavaVersion(17)
      .verifyIssues();

    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/HiddenMemberTypes.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void intersection_type() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/IntersectionCase.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void imports_redundant_because_of_inherited_member_types() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/RedundantViaMemberScope.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void edge_cases() {
    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/EdgeCases.java"))
      .withCheck(new UselessImportCheck())
      .verifyIssues();

    CheckVerifier.newVerifier()
      .onFile(mainCodeSourcesPath("checks/UselessImportCheck/EdgeCases.java"))
      .withCheck(new UselessImportCheck())
      .withoutSemantic()
      .verifyNoIssues();

    CheckVerifier.newVerifier()
      .onFile(nonCompilingTestSourcesPath("checks/UnreachableCatchCheck.java"))
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void unnamed_variable_does_not_suppress_unused_wildcard_import(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("UnnamedVar.java");
    Files.writeString(file, """
      package p;
      import java.util.*; // Noncompliant
      class UnnamedVar {
        void f() {
          try {
          } catch (Exception _) {
          }
        }
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .withJavaVersion(22)
      .verifyIssues();
  }

  @Test
  void diamond_constructor_factory_symbol_is_recognized_as_used(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("DiamondFactory.java");
    Files.writeString(file, """
      package p;
      import java.util.ArrayList;
      import java.util.HashMap;
      class DiamondFactory {
        void f() {
          UnknownHelper.add("a", new ArrayList<>());
          UnknownHelper.add("b", new HashMap<>());
        }
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void suppress_warnings_unused_on_top_level_type_suppresses_unused_imports(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("SuppressedUnused.java");
    Files.writeString(file, """
      package p;
      import java.util.HashSet;
      @SuppressWarnings({"unchecked", "unused"})
      class SuppressedUnused {
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();

    Path fileAll = tempDir.resolve("SuppressedAll.java");
    Files.writeString(fileAll, """
      package p;
      import java.util.HashSet;
      @SuppressWarnings("all")
      class SuppressedAll {
      };
      """);
    CheckVerifier.newVerifier()
      .onFile(fileAll.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void own_member_type_in_class_header_needs_import(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("HeaderInner.java");
    Files.writeString(file, """
      package p;
      import p.HeaderInner.Inner;
      class HeaderInner implements Comparable<Inner> {
        static class Inner {}
        @Override
        public int compareTo(Inner o) {
          return 0;
        }
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void suppress_warnings_without_unused_does_not_suppress(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("OtherSuppression.java");
    Files.writeString(file, """
      package p;
      import java.util.HashSet; // Noncompliant
      @SuppressWarnings({"unchecked", "deprecation"})
      class OtherSuppression {
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void anonymous_class_and_static_type_imports(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("AnonAndStaticType.java");
    Files.writeString(file, """
      package p;
      import java.util.ArrayList;
      import java.util.HashMap; // Noncompliant
      import static java.util.Map.Entry;
      class AnonAndStaticType {
        Object a = new ArrayList<String>() {};
        Entry<String, String> entry;
        int HashMap = 1;
        int b = HashMap;
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void static_on_demand_import_used_for_nested_class_constructor(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("StaticOnDemandNestedCtor.java");
    Files.writeString(file, """
      package p;
      import static java.util.AbstractMap.*;
      class Example {
        Object entry = new SimpleEntry<>("a", "b");
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void single_static_import_used_for_nested_class_constructor(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("SingleStaticNestedCtor.java");
    Files.writeString(file, """
      package p;
      import static java.util.AbstractMap.SimpleEntry;
      class Example {
        Object entry = new SimpleEntry<>("a", "b");
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void own_member_type_in_sealed_permits_clause_needs_import(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("Parent.java");
    Files.writeString(file, """
      package p;
      import p.Parent.Child;
      sealed class Parent permits Child {
        static final class Child extends Parent {}
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void inherited_nested_type_imports_are_recognized_as_used(@TempDir Path tempDir) throws Exception {
    Path srcDir = tempDir.resolve("src/p");
    Path classesDir = tempDir.resolve("classes");
    Files.createDirectories(srcDir);
    Files.createDirectories(classesDir);
    Path baseFile = srcDir.resolve("Base.java");
    Path subFile = srcDir.resolve("Sub.java");
    Files.writeString(baseFile, """
      package p;
      public class Base {
        public static class Nested {}
      }
      """);
    Files.writeString(subFile, """
      package p;
      public class Sub extends Base {}
      """);
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    int exitCode = compiler.run(null, null, null, "-d", classesDir.toString(), baseFile.toString(), subFile.toString());
    assertThat(exitCode).isZero();

    Path staticOnDemand = tempDir.resolve("UseStaticOnDemand.java");
    Files.writeString(staticOnDemand, """
      package q;
      import static p.Sub.*;
      class UseStaticOnDemand {
        Nested value;
        Object created = new Nested();
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(staticOnDemand.toString())
      .withClassPath(List.of(classesDir.toFile()))
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();

    Path nonStaticOnDemand = tempDir.resolve("UseNonStaticOnDemand.java");
    Files.writeString(nonStaticOnDemand, """
      package q;
      import p.Sub.*;
      class UseNonStaticOnDemand {
        Nested value;
        Object created = new Nested();
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(nonStaticOnDemand.toString())
      .withClassPath(List.of(classesDir.toFile()))
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();

    Path singleImport = tempDir.resolve("UseSingle.java");
    Files.writeString(singleImport, """
      package q;
      import p.Sub.Nested;
      class UseSingle {
        Object created = new Nested();
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(singleImport.toString())
      .withClassPath(List.of(classesDir.toFile()))
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();

    Path singleStaticImport = tempDir.resolve("UseSingleStatic.java");
    Files.writeString(singleStaticImport, """
      package q;
      import static p.Sub.Nested;
      class UseSingleStatic {
        Object created = new Nested();
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(singleStaticImport.toString())
      .withClassPath(List.of(classesDir.toFile()))
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

  @Test
  void wildcard_import_referenced_in_javadoc_is_recognized_as_used(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("WildcardJavadoc.java");
    Files.writeString(file, """
      package p;
      import java.util.*;
      import java.io.*; // Noncompliant
      import static java.lang.Math.*;
      import java.util.Map.*;
      /**
       * {@link List}
       * {@link Entry}
       * {@link #max(int, int)}
       */
      class WildcardJavadoc {
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyIssues();
  }

  @Test
  void redundant_wildcard_import_when_covered_by_single_import(@TempDir Path tempDir) throws Exception {
    Path file = tempDir.resolve("RedundantWildcard.java");
    Files.writeString(file, """
      package p;
      import java.util.*; // Noncompliant
      import java.util.List;
      class RedundantWildcard {
        List<String> values;
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(file.toString())
      .withCheck(new UselessImportCheck())
      .verifyIssues();

    Path staticFile = tempDir.resolve("RedundantStaticWildcard.java");
    Files.writeString(staticFile, """
      package p;
      import static java.lang.Math.*; // Noncompliant
      import static java.lang.Math.max;
      class RedundantStaticWildcard {
        int v = max(1, 2);
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(staticFile.toString())
      .withCheck(new UselessImportCheck())
      .verifyIssues();

    Path javadocFile = tempDir.resolve("RedundantJavadocWildcard.java");
    Files.writeString(javadocFile, """
      package p;
      import java.util.*; // Noncompliant
      import java.util.List;
      /** {@link List} */
      class RedundantJavadocWildcard {
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(javadocFile.toString())
      .withCheck(new UselessImportCheck())
      .verifyIssues();

    Path stillNeeded = tempDir.resolve("WildcardStillNeeded.java");
    Files.writeString(stillNeeded, """
      package p;
      import java.util.*;
      import java.util.List;
      class WildcardStillNeeded {
        List<String> values;
        Map<String, String> map;
      }
      """);
    CheckVerifier.newVerifier()
      .onFile(stillNeeded.toString())
      .withCheck(new UselessImportCheck())
      .verifyNoIssues();
  }

}
