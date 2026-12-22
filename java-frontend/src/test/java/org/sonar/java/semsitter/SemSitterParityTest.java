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
package org.sonar.java.semsitter;

import com.sonarsource.scanner.engine.sensor.test.fixtures.TestInputFileBuilder;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.java.AnalysisProgress;
import org.sonar.java.jdt.JDTParser;
import org.sonar.java.model.JParseResult;
import org.sonar.java.model.JParser;
import org.sonar.java.model.JavaTree;
import org.sonar.java.model.JavaVersionImpl;
import org.sonar.java.semsitter.converter.SemSitterAstConverter;
import org.sonar.plugins.java.api.semantic.Symbol;
import org.sonar.plugins.java.api.semantic.Type;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.MethodInvocationTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;
import org.sonar.plugins.java.api.tree.SyntaxTrivia;
import org.sonar.plugins.java.api.tree.ThrowStatementTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.VariableTree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Parses the same sources with the default frontend and with a real SemSitter server, and expects the same trees and
 * the same semantic information.
 */
class SemSitterParityTest {

  private static Path executable;

  @TempDir
  Path project;

  @BeforeAll
  static void locateServer() throws IOException {
    executable = SemSitterTestServer.executableOrSkip();
  }

  @Test
  void class_with_fields_and_methods() throws Exception {
    assertSameTree("""
      package p;

      import java.util.List;

      public class A {
        private final int count = 3;
        private List<String> names;

        public int twice(int value) {
          return value * 2 + count;
        }

        String first() {
          return names.get(0);
        }
      }
      """);
  }

  @Test
  void generics_lambdas_and_streams() throws Exception {
    assertSameTree("""
      import java.util.List;
      import java.util.stream.Collectors;

      class A {
        List<Integer> lengths(List<String> words) {
          return words.stream().map(w -> w.length()).filter(n -> n > 2).collect(Collectors.toList());
        }
      }
      """);
  }

  @Test
  void lambda_result_types_the_generic_call() throws Exception {
    assertSameTree("""
      import java.util.List;
      import java.util.stream.Collectors;

      class A {
        List<Integer> lengths(List<String> words) {
          return words.stream().map(w -> w.length()).collect(Collectors.toList());
        }
      }
      """);
  }

  @Test
  void array_length_has_an_unknown_owner() throws Exception {
    assertSameTree("""
      class A {
        int size(int[] values) {
          return values.length;
        }
      }
      """);
  }

  @Test
  void enums_records_and_interfaces() throws Exception {
    assertSameTree("""
      interface Shape { double area(); }

      record Circle(double radius) implements Shape {
        public double area() { return Math.PI * radius * radius; }
      }

      enum Color { RED, GREEN; Color next() { return values()[(ordinal() + 1) % values().length]; } }
      """);
  }

  @Test
  void control_flow_and_exceptions() throws Exception {
    assertSameTree("""
      class A {
        int run(String s) {
          try {
            for (int i = 0; i < s.length(); i++) {
              if (s.charAt(i) == 'x') {
                return i;
              }
            }
            switch (s) {
              case "a": return 1;
              default: break;
            }
          } catch (IllegalStateException | IllegalArgumentException e) {
            throw new RuntimeException(e);
          } finally {
            System.out.println("done");
          }
          return -1;
        }
      }
      """);
  }

  @Test
  void syntax_error_is_reported_as_a_parse_failure() throws IOException {
    InputFile broken = file("Broken.java", "class Broken { int x = ; }");

    JParseResult result = parseAll(semSitter(), broken).get(0);

    assertThatThrownBy(result::get).isInstanceOf(com.sonar.sslr.api.RecognitionException.class);
  }

  @Test
  void imports_static_and_wildcard() throws Exception {
    assertSameTree("""
      package p;

      import java.util.*;
      import static java.lang.Math.max;
      import static java.lang.Math.*;

      class A {
        double compute(List<Integer> values) {
          int m = max(values.size(), 1);
          return abs(-m) + PI;
        }
      }
      """);
  }

  @Test
  void annotations_declaration_and_usage() throws Exception {
    assertSameTree("""
      import java.lang.annotation.ElementType;
      import java.lang.annotation.Target;
      import java.util.List;

      @interface Meta {
        String value();
        int[] nums() default {1, 2};
      }

      @Target(ElementType.TYPE_USE)
      @interface TypeTag {}

      @Meta(value = "a", nums = {3, 4})
      class A {
        @Deprecated
        List<@TypeTag String> items;

        @SuppressWarnings("unchecked")
        void mark() {}
      }
      """);
  }

  @Test
  void generics_wildcards_bounds_and_diamond() throws Exception {
    assertSameTree("""
      import java.util.ArrayList;
      import java.util.List;

      class Box<T extends Number & Comparable<T>> {
        private final T value;

        Box(T value) {
          this.value = value;
        }

        T get() {
          return value;
        }

        <U> U identity(U input) {
          return input;
        }

        void use(List<?> any, List<? extends Number> nums, List<? super Integer> sink) {
          List<String> list = new ArrayList<>();
          String s = this.<String>identity("ok");
          list.add(s);
          sink.add(1);
          int n = any.size() + nums.size();
        }
      }
      """);
  }

  @Test
  @Disabled("JAVA-7548: Inner class method returning outer type parameter resolves to T instead of java.lang.String")
  void inner_class_returning_outer_type_parameter() throws Exception {
    assertSameTree("""
      class Outer<T> {
        private final T value;

        Outer(T value) {
          this.value = value;
        }

        class Inner {
          T get() {
            return value;
          }
        }

        static String demo(Outer<String> outer) {
          Outer<String>.Inner inner = outer.new Inner();
          return inner.get();
        }
      }
      """);
  }

  @Test
  void inheritance_constructors_and_initializers() throws Exception {
    assertSameTree("""
      abstract class Base {
        protected final int id;

        static {
          int x = 1;
        }

        {
          int y = 2;
        }

        Base(int id) {
          this.id = id;
        }

        abstract int score();

        int tag() {
          return id;
        }
      }

      class Sub extends Base implements Runnable {
        Sub() {
          this(0);
        }

        Sub(int id) {
          super(id);
        }

        @Override
        int score() {
          return super.tag() + 1;
        }

        @Override
        public void run() {
          class Local {
            int value() {
              return Sub.this.score();
            }
          }
          Runnable r = new Runnable() {
            @Override
            public void run() {
              new Local().value();
            }
          };
          r.run();
        }

        static class Nested {
          int k() {
            return 42;
          }
        }
      }
      """);
  }

  @Test
  void interfaces_default_static_and_private_methods() throws Exception {
    assertSameTree("""
      interface Named {
        String DEFAULT_NAME = "anon";

        String name();

        default String greeting() {
          return format(name());
        }

        static String fallback() {
          return DEFAULT_NAME;
        }

        private String format(String s) {
          return "hi " + s;
        }
      }
      """);
  }

  @Test
  void enum_with_constructor_and_constant_bodies() throws Exception {
    assertSameTree("""
      enum Op {
        PLUS("+") {
          @Override
          int apply(int a, int b) {
            return a + b;
          }
        },
        MINUS("-") {
          @Override
          int apply(int a, int b) {
            return a - b;
          }
        };

        private final String symbol;

        Op(String symbol) {
          this.symbol = symbol;
        }

        String symbol() {
          return symbol;
        }

        abstract int apply(int a, int b);
      }
      """);
  }

  @Test
  void records_compact_constructor_and_generics() throws Exception {
    assertSameTree("""
      record Pair<K, V>(K key, V value) {
        Pair {
          if (key == null) {
            throw new IllegalArgumentException();
          }
        }

        static <K, V> Pair<K, V> of(K k, V v) {
          return new Pair<>(k, v);
        }
      }
      """);
  }

  @Test
  void sealed_hierarchy() throws Exception {
    assertSameTree("""
      sealed interface Expr permits Lit, Add {
        int eval();
      }

      final class Lit implements Expr {
        private final int value;

        Lit(int value) {
          this.value = value;
        }

        @Override
        public int eval() {
          return value;
        }
      }

      non-sealed class Add implements Expr {
        private final Expr left;
        private final Expr right;

        Add(Expr left, Expr right) {
          this.left = left;
          this.right = right;
        }

        @Override
        public int eval() {
          return left.eval() + right.eval();
        }
      }
      """);
  }

  @Test
  void arrays_and_varargs() throws Exception {
    assertSameTree("""
      class A {
        int sum(int... xs) {
          int total = 0;
          for (int x : xs) {
            total += x;
          }
          return total;
        }

        int use() {
          int[] a = new int[] {1, 2, 3};
          int[] b = new int[3];
          b[0] = a[1];
          int[][] grid = new int[2][3];
          grid[1][2] = sum(1, 2) + sum() + sum(a);
          return grid[1][2];
        }
      }
      """);
  }

  @Test
  @Disabled("JAVA-7548: Trailing empty array dimension in new int[2][] emits an extra ARRAY_DIMENSION node")
  void array_creation_with_empty_trailing_dimension() throws Exception {
    assertSameTree("""
      class A {
        int[][] make() {
          return new int[2][];
        }
      }
      """);
  }

  @Test
  void loops_try_with_resources_assert_and_synchronized() throws Exception {
    assertSameTree("""
      import java.io.StringReader;
      import java.util.List;

      class A {
        int run(List<String> items, Object lock) throws Exception {
          int count = 0;
          int i = 0;
          while (i < items.size()) {
            i++;
          }
          do {
            count++;
          } while (count < 2);
          outer:
          for (String s : items) {
            if (s.isEmpty()) {
              continue outer;
            }
            if (s.equals("stop")) {
              break outer;
            }
          }
          assert count > 0 : "positive";
          synchronized (lock) {
            count++;
          }
          StringReader existing = new StringReader("a");
          try (StringReader r = new StringReader("b"); existing) {
            return r.read() + existing.read() + count;
          }
        }
      }
      """);
  }

  @Test
  void switch_expression_and_yield() throws Exception {
    assertSameTree("""
      class A {
        int map(int n) {
          return switch (n) {
            case 1, 2 -> 10;
            case 3 -> {
              int v = n * 2;
              yield v + 1;
            }
            default -> 0;
          };
        }
      }
      """);
  }

  @Test
  void pattern_matching_instanceof_and_switch() throws Exception {
    assertSameTree("""
      record Point(int x, int y) {}

      class A {
        int describe(Object o) {
          if (o instanceof String s && !s.isEmpty()) {
            return s.length();
          }
          return switch (o) {
            case null -> 0;
            case Point(int x, int y) when x > 0 -> x + y;
            case Point(int x, int y) -> y;
            case Integer i -> i;
            default -> -1;
          };
        }
      }
      """);
  }

  @Test
  void method_references_and_lambdas() throws Exception {
    assertSameTree("""
      import java.util.function.BiFunction;
      import java.util.function.Function;

      class A {
        void refs(String prefix) {
          Function<String, Integer> parse = Integer::parseInt;
          Function<String, String> bound = prefix::concat;
          Function<String, Integer> unbound = String::length;
          BiFunction<String, Integer, String> typed = (String s, Integer n) -> {
            return s.substring(n);
          };
          BiFunction<String, Integer, String> withVar = (var s, var n) -> s.substring(n);
          parse.apply(bound.apply("1"));
          unbound.apply(typed.apply("ab", 1));
          withVar.apply("cd", 1);
        }
      }
      """);
  }

  @Test
  @Disabled("JAVA-7548: Constructor method reference 'new' identifier resolves to void instead of !Unknown!")
  void constructor_method_references() throws Exception {
    assertSameTree("""
      import java.util.ArrayList;
      import java.util.List;
      import java.util.function.IntFunction;
      import java.util.function.Supplier;

      class A {
        void refs() {
          Supplier<List<String>> ctor = ArrayList::new;
          IntFunction<String[]> arrayCtor = String[]::new;
          ctor.get();
          arrayCtor.apply(2);
        }
      }
      """);
  }

  @Test
  void operators_casts_and_var() throws Exception {
    assertSameTree("""
      class A {
        int calc(int a, int b, Object o) {
          var sum = a + b;
          sum += (~a ^ b) & (a << 1) | (b >>> 1);
          boolean flag = !(a == b) && (a < b || a >= 0);
          int pre = ++sum;
          int post = sum--;
          double d = (double) (flag ? pre : post);
          String s = (String) o;
          return (int) d + s.length();
        }
      }
      """);
  }

  @Test
  @Disabled("JAVA-7548: Intersection type cast drops secondary bounds in SemSitter")
  void intersection_type_cast() throws Exception {
    assertSameTree("""
      import java.io.Serializable;

      class A {
        int compare(Object o) {
          var cmp = (Serializable & Comparable<String>) o;
          return cmp.compareTo("");
        }
      }
      """);
  }

  @Test
  void literals_text_blocks_and_class_literals() throws Exception {
    assertSameTree("""
      class A {
        void literals() {
          int hex = 0x1A_2B;
          int bin = 0b1010_0101;
          int oct = 0755;
          long lng = 1_000_000L;
          float flt = 1.5f;
          double dbl = 2.5e3d;
          char ch = '\\n';
          boolean ok = true;
          Object nil = null;
          String block = \"\"\"
            line1
            line2
            \"\"\";
          Class<?> c1 = String.class;
          Class<?> c2 = int.class;
          Class<?> c3 = int[].class;
        }
      }
      """);
  }

  @Test
  @Disabled("JAVA-7548: Unicode escape identifier fails to parse in SemSitter")
  void unicode_escape_identifier() throws Exception {
    assertSameTree("""
      class A {
        int \\u0078 = 1;

        int get() {
          return x;
        }
      }
      """);
  }

  @Test
  @Disabled("JAVA-7548: Module exports/opens package identifiers resolve to unknown symbol in SemSitter")
  void module_declaration_exports_and_opens() throws Exception {
    InputFile runner = file("demo/api/Runner.java", """
      package demo.api;

      public class Runner implements Runnable {
        @Override
        public void run() {}
      }
      """);
    InputFile internal = file("demo/internal/Helper.java", """
      package demo.internal;

      public class Helper {}
      """);
    InputFile moduleInfo = file("module-info.java", """
      module demo.app {
        requires java.base;
        requires transitive java.logging;
        exports demo.api;
        opens demo.internal;
        uses java.lang.Runnable;
        provides java.lang.Runnable with demo.api.Runner;
      }
      """);

    assertSameTrees(21, List.of(runner, internal, moduleInfo));
  }

  @Test
  void unnamed_variables() throws Exception {
    assertSameTree("""
      import java.util.function.BiFunction;

      class A {
        int run() {
          int _ = 1;
          BiFunction<String, Integer, Integer> second = (_, b) -> b;
          try {
            return second.apply("a", 2);
          } catch (RuntimeException _) {
            return -1;
          }
        }
      }
      """, 22);
  }

  @Test
  @Disabled("JAVA-7548: Unnamed record pattern component '_' resolves to !Unknown! instead of the component type")
  void unnamed_record_pattern() throws Exception {
    assertSameTree("""
      record Point(int x, int y) {}

      class A {
        int xOf(Object o) {
          return switch (o) {
            case Point(int x, _) -> x;
            default -> 0;
          };
        }
      }
      """, 22);
  }

  @Test
  void compact_source_file() throws Exception {
    assertSameTree("""
      void main() {
        int x = 1 + 2;
      }
      """, 25);
  }

  @Test
  void package_info_with_annotation() throws Exception {
    assertSameTree("package-info.java", """
      @Deprecated
      package demo.pkg;
      """, 21);
  }

  @Test
  void multi_variable_and_c_style_array_declarators() throws Exception {
    assertSameTree("""
      class A {
        private volatile int x = 1, y = 2;
        private transient int items[] = {1, 2};

        synchronized int total() {
          ;
          int a = x, b = y;
          return a + b + items[0];
        }
      }
      """);
  }

  @Test
  void flexible_constructor_body() throws Exception {
    assertSameTree("""
      class Base {
        final int n;

        Base(int n) {
          this.n = n;
        }
      }

      class Sub extends Base {
        Sub(int raw) {
          int validated = raw > 0 ? raw : 0;
          super(validated);
        }
      }
      """, 25);
  }

  @Test
  void module_import_declaration() throws Exception {
    assertSameTree("""
      import module java.base;

      class A {
        List<String> list() {
          return new ArrayList<>();
        }
      }
      """, 25);
  }

  @Test
  void multiple_source_files_cross_reference() throws Exception {
    InputFile helper = file("p/Helper.java", """
      package p;

      public class Helper {
        public static int twice(int n) {
          return n * 2;
        }
      }
      """);
    InputFile caller = file("q/Caller.java", """
      package q;

      import p.Helper;

      class Caller {
        int run(int x) {
          return Helper.twice(x);
        }
      }
      """);

    assertSameTrees(21, List.of(helper, caller));
  }

  @Test
  void plain_instanceof_and_switch_null_default() throws Exception {
    assertSameTree("""
      class A {
        int classify(Object o) {
          if (o instanceof String) {
            return 1;
          }
          return switch (o) {
            case Integer i -> i;
            case null, default -> 0;
          };
        }
      }
      """);
  }

  @Test
  void remaining_operators_and_compound_assignments() throws Exception {
    assertSameTree("""
      class A {
        int compute(int x, int y) {
          int v = +x - y;
          v = v / 2;
          v = --v >> 1;
          boolean cmp = v <= y && v != 0;
          v -= 1;
          v *= 2;
          v /= 2;
          v %= 3;
          v <<= 1;
          v >>= 1;
          v >>>= 1;
          v &= 7;
          v ^= 3;
          v |= 1;
          return cmp ? v : 0;
        }
      }
      """);
  }

  @Test
  void markdown_doc_comments() throws Exception {
    InputFile input = file("A.java", """
      /// Summary line.
      ///
      /// Details with `code`.
      class A {
        /// Method doc.
        int value() {
          return 1;
        }
      }
      """);
    JavaVersionImpl version = new JavaVersionImpl(23);

    JavaTree.CompilationUnitTreeImpl expected = parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0).get();
    JavaTree.CompilationUnitTreeImpl actual = parseAll(semSitter(version), input).get(0).get();

    assertSameDescription("A.java", describe(expected), describe(actual));
    assertThat(describeTrivias(actual))
      .isNotEmpty()
      .anyMatch(t -> t.startsWith("MARKDOWN "))
      .containsExactlyElementsOf(describeTrivias(expected));
  }

  @Test
  @Disabled("JAVA-7548: List<? extends Number>.get(0) resolves to java.lang.Number instead of a captured wildcard")
  void wildcard_capture_return_type() throws Exception {
    assertSameTree("""
      import java.util.List;

      class A {
        Number first(List<? extends Number> nums) {
          return nums.get(0);
        }
      }
      """);
  }

  @Test
  void overload_selection_primitive_boxed_and_varargs() throws Exception {
    InputFile input = file("A.java", """
      class A {
        int pick(int x) { return 1; }
        int pick(long x) { return 2; }
        int pick(Integer x) { return 3; }
        int pick(int... xs) { return 4; }
        int pick(String... xs) { return 5; }
        int empty(String... xs) { return 6; }

        int call(int p, long l, Integer b, String s) {
          return pick(p) + pick(l) + pick(b) + pick(p, p) + pick(s, s) + empty();
        }
      }
      """);
    JavaVersionImpl version = new JavaVersionImpl(21);

    JavaTree.CompilationUnitTreeImpl expected = parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0).get();
    JavaTree.CompilationUnitTreeImpl actual = parseAll(semSitter(version), input).get(0).get();

    assertSameDescription("A.java", describe(expected), describe(actual));
    assertThat(describeOverloadSignatures(actual)).containsExactlyElementsOf(describeOverloadSignatures(expected));
  }

  @Test
  @Disabled("JAVA-7548: Varargs overload ranking prefers pick(String, Object...) over pick(String...) for (String, String)")
  void varargs_overload_selection_with_mixed_fixed_arity() throws Exception {
    InputFile input = file("A.java", """
      class A {
        int pick(String... xs) { return 1; }
        int pick(String first, Object... rest) { return 2; }

        int call(String s) {
          return pick(s, s);
        }
      }
      """);
    JavaVersionImpl version = new JavaVersionImpl(21);

    JavaTree.CompilationUnitTreeImpl expected = parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0).get();
    JavaTree.CompilationUnitTreeImpl actual = parseAll(semSitter(version), input).get(0).get();

    assertSameDescription("A.java", describe(expected), describe(actual));
    assertThat(describeOverloadSignatures(actual)).containsExactlyElementsOf(describeOverloadSignatures(expected));
  }

  @Test
  void primitive_pattern_with_java26_preview_enabled() throws Exception {
    assertSameTrees(new JavaVersionImpl(26, true), List.of(), List.of(file("A.java", """
      class A {
        int narrow(int value) {
          if (value instanceof byte b) {
            return b;
          }
          return 0;
        }
      }
      """)));
  }

  @Test
  @Disabled("JAVA-7548: SemSitter reports no semantic problem for Java 26 primitive pattern when preview is disabled")
  void primitive_pattern_with_java26_preview_disabled_reports_error() throws Exception {
    InputFile input = file("A.java", """
      class A {
        int narrow(int value) {
          if (value instanceof byte b) {
            return b;
          }
          return 0;
        }
      }
      """);
    JavaVersionImpl version = new JavaVersionImpl(26, false);

    JavaTree.CompilationUnitTreeImpl expected = parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0).get();
    JavaTree.CompilationUnitTreeImpl actual = parseAll(semSitter(version), input).get(0).get();

    assertThat(expected.semanticProblems()).isNotEmpty();
    assertThat(actual.semanticProblems()).hasSameSizeAs(expected.semanticProblems());
  }

  @Test
  void module_declaration_requires_uses_and_provides() throws Exception {
    InputFile moduleInfo = file("module-info.java", """
      module demo.app {
        requires java.base;
        requires transitive java.logging;
        uses java.lang.CharSequence;
        provides java.lang.CharSequence with java.lang.String;
      }
      """);

    assertSameTrees(21, List.of(moduleInfo));
  }

  @Test
  void cross_file_generic_inheritance() throws Exception {
    InputFile base = file("p/Repo.java", """
      package p;

      public class Repo<T> {
        private final T item;

        public Repo(T item) {
          this.item = item;
        }

        public T find() {
          return item;
        }
      }
      """);
    InputFile sub = file("q/StringRepo.java", """
      package q;

      import p.Repo;

      public class StringRepo extends Repo<String> {
        public StringRepo(String value) {
          super(value);
        }

        public int length() {
          return find().length();
        }
      }
      """);

    assertSameTrees(21, List.of(base, sub));
  }

  @Test
  void resolution_against_compiled_dependency() throws Exception {
    Path depSrc = project.resolve("dep-src/ext/Greeter.java");
    Files.createDirectories(depSrc.getParent());
    Files.writeString(depSrc, """
      package ext;

      public class Greeter<T> {
        private final T target;

        public Greeter(T target) {
          this.target = target;
        }

        public T target() {
          return target;
        }
      }
      """, StandardCharsets.UTF_8);

    Path depOut = compileSources("dep-classes", depSrc);

    InputFile consumer = file("src/Consumer.java", """
      import ext.Greeter;

      class Consumer {
        int size(Greeter<String> greeter) {
          return greeter.target().length();
        }
      }
      """);

    assertSameTrees(new JavaVersionImpl(21), List.of(depOut.toFile()), List.of(consumer));
  }

  @Test
  void recovery_with_missing_dependency() throws Exception {
    InputFile input = file("A.java", """
      import missing.ExternalLib;

      class A {
        int use(ExternalLib lib) {
          String local = "ok";
          return lib.compute(local) + local.length();
        }
      }
      """);
    JavaVersionImpl version = new JavaVersionImpl(21);

    JavaTree.CompilationUnitTreeImpl expected = parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0).get();
    JavaTree.CompilationUnitTreeImpl actual = parseAll(semSitter(version), input).get(0).get();

    assertSameDescription("A.java", describe(expected, true), describe(actual, true));
  }

  @Test
  void recovery_with_malformed_sibling_file() throws Exception {
    InputFile good = file("Good.java", """
      class Good {
        int add(int a, int b) {
          return a + b;
        }
      }
      """);
    InputFile broken = file("Broken.java", "class Broken { int x = ; }");
    JavaVersionImpl version = new JavaVersionImpl(21);

    List<JParseResult> expected = parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), List.of(good, broken));
    List<JParseResult> actual = parseAll(semSitter(version), List.of(good, broken));

    assertThat(actual).hasSameSizeAs(expected);
    assertSameDescription("Good.java", describe(expected.get(0)), describe(actual.get(0)));
    assertThatThrownBy(expected.get(1)::get).isInstanceOf(com.sonar.sslr.api.RecognitionException.class);
    assertThatThrownBy(actual.get(1)::get).isInstanceOf(com.sonar.sslr.api.RecognitionException.class);
  }

  @Test
  void calls_in_a_class_body_keep_the_type_arguments_of_the_supertype_written_in_its_header() throws Exception {
    assertSameCalls("InheritedGenericCalls.java", """
      import java.util.Collections;
      import java.util.List;

      abstract class Codec {
        abstract static class AbstractBuilder<T, B extends AbstractBuilder<T, B>> {
          private int block;

          B setBlockSize(int size) {
            this.block = size;
            return asThis();
          }

          B asThis() {
            return (B) this;
          }
        }
      }

      class Base16 extends Codec {
        static class Builder extends AbstractBuilder<Base16, Builder> {
          Builder() {
            setBlockSize(2);
          }

          Builder lowerCase() {
            return setBlockSize(1);
          }
        }

        List<String> none() {
          return Collections.emptyList();
        }
      }
      """);
  }

  @Test
  void a_type_variable_has_the_class_it_is_bounded_by_as_its_super_class() throws Exception {
    assertSameCalls("TypeVariableBounds.java", """
      import java.util.HashSet;
      import java.util.List;
      import java.util.stream.Stream;

      public class TypeVariableBounds {
        abstract static class Node {
          @Override
          public boolean equals(Object o) {
            return this == o;
          }

          @Override
          public int hashCode() {
            return System.identityHashCode(this);
          }
        }

        static class Element extends Node {}

        static void collect(List<Element> roots, List<Element> elements) {
          HashSet<Element> seen = new HashSet<>();
          for (Element root : roots) {
            Stream.of(root)
              .filter(seen::add)
              .forEach(elements::add);
          }
        }

        static <E extends Element> int indexInList(Element search, List<E> elements) {
          for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i) == search) {
              return i;
            }
          }
          return -1;
        }

        static <T extends Node> Stream<T> stream(Element root, Stream<T> candidates, boolean web) {
          if (web) {
            candidates = candidates.filter(node -> node != root);
          }
          return candidates;
        }
      }
      """);
  }

  @Test
  void a_method_of_the_enclosing_type_shadows_a_static_import_of_the_same_name() throws Exception {
    assertSameCalls("ShadowedStaticImport.java", """
      import static java.util.Objects.requireNonNull;

      class ShadowedStaticImport {
        <T> T requireNonNull(Class<?> type) {
          return null;
        }

        void use(Object value) {
        }

        void m() {
          String direct = requireNonNull(String.class);
          use(requireNonNull(Integer.class));
        }
      }
      """);
  }

  @Test
  void a_case_label_has_the_tree_of_the_ecj_frontend() throws Exception {
    assertSameTree("SwitchOnEnum.java", """
      import java.util.concurrent.TimeUnit;

      class SwitchOnEnum {
        int rank(TimeUnit unit) {
          switch (unit) {
            case SECONDS:
              return 1;
            case MINUTES:
              return 2;
            default:
              return 0;
          }
        }
      }
      """, 21);
  }

  @Test
  void a_bound_method_reference_returning_a_class_type_variable_is_typed_by_its_receiver() throws Exception {
    assertSameCalls("MethodReferenceResults.java", """
      import java.util.Collection;
      import java.util.List;
      import java.util.stream.Collectors;

      class MethodReferenceResults {
        List<String> boundToParameterizedVariable(List<String> names, Collection<Integer> indexes) {
          return indexes.stream().map(names::get).collect(Collectors.toList());
        }

        List<String> boundToClassLiteral(Collection<Object> values) {
          return values.stream().filter(String.class::isInstance).map(String.class::cast).collect(Collectors.toList());
        }

        List<Object> boundToWildcardReceiver(List<?> items, Collection<Integer> indexes) {
          return indexes.stream().map(items::get).collect(Collectors.toList());
        }
      }
      """);
  }

  @Test
  void a_constructor_overrides_the_superclass_constructor_of_the_same_parameters() throws Exception {
    assertSameTree("ConstructorOverrides.java", """
      class ConstructorOverrides {
        static class Failure extends RuntimeException {
          public Failure(String message) {
            super(message);
          }

          protected Failure(String message, Throwable cause) {
            super(message, cause);
          }

          Failure(int code) {
            super("code " + code);
          }
        }

        static class Same extends Failure {
          public Same(String message) {
            super(message);
          }

          public Same(String message, Throwable cause) {
            super(message, cause);
          }

          Same(int code) {
            super(code);
          }
        }

        static class Narrower extends RuntimeException {
          protected Narrower(String message) {
            super(message);
          }

          public Narrower(Throwable cause, String message) {
            super(message, cause);
          }
        }
      }
      """, 21);
  }

  @Test
  void the_parameters_of_a_functional_method_inherited_through_a_parameterized_interface_are_substituted() throws Exception {
    assertSameCalls("InheritedFunctionalMethods.java", """
      public class InheritedFunctionalMethods {
        interface JsonWriter {
          StringBuilder getStringBuilder();
        }

        interface Event {
          String getName();
        }

        @FunctionalInterface
        interface TemplateResolver<V> {
          default boolean isResolvable(V value) {
            return true;
          }

          void resolve(V value, JsonWriter jsonWriter);

          default void resolve(V value, JsonWriter jsonWriter, boolean succeedingEntry) {
            resolve(value, jsonWriter);
          }
        }

        interface EventResolver extends TemplateResolver<Event> { }

        static final EventResolver INHERITED = (event, jsonWriter) -> {
          StringBuilder buffer = jsonWriter.getStringBuilder();
          String name = event.getName();
          buffer.append(name);
        };

        static final TemplateResolver<Event> DIRECT = (event, jsonWriter) -> {
          StringBuilder buffer = jsonWriter.getStringBuilder();
          String name = event.getName();
          buffer.append(name);
        };
      }
      """);
  }

  @Test
  void a_generic_call_without_a_target_type_infers_object_for_its_open_type_variables() throws Exception {
    assertSameCalls("GenericCallWithoutTarget.java", """
      import java.util.Collections;
      import java.util.List;

      class GenericCallWithoutTarget {

        interface Holder<T> {
        }

        static <T> Holder<T> holder(int index) {
          return null;
        }

        static <T> List<T> empty() {
          return null;
        }

        void casts() {
          Object a = (Holder) holder(0);
          Object b = (List) empty();
          Object c = (List) Collections.emptyList();
          Object d = (List) Collections.<String>emptyList();
        }
      }
      """);
  }

  @Test
  void an_enum_constant_keeps_its_annotations() throws Exception {
    assertSameTree("DeprecatedEnumConstants.java", """
      enum DeprecatedEnumConstants {
        @Deprecated
        OLD,
        CURRENT;

        static final DeprecatedEnumConstants DEFAULT = OLD;

        boolean isOld(DeprecatedEnumConstants other) {
          return other == DeprecatedEnumConstants.OLD;
        }
      }
      """, 21);
  }

  @Test
  void raw_receivers_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("RawReceivers.java", """
      import java.util.ArrayList;
      import java.util.Arrays;
      import java.util.List;
      import java.util.Map;
      import java.util.HashMap;

      class RawReceivers {
        @SuppressWarnings({"rawtypes", "unchecked"})
        void raw(List list, Map map, ArrayList<String> typed) {
          Object[] array = list.toArray(new String[0]);
          Object first = list.get(0);
          list.add("a");
          Object entries = map.entrySet();
          map.put("k", "v");
          Object stream = list.stream();
          List<String> copy = Arrays.asList(typed.toArray(new String[0]));
          HashMap raw = new HashMap();
          raw.put(1, 2);
          Object keys = raw.keySet();
        }
      }
      """);
  }

  @Test
  void block_lambdas_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("BlockLambdas.java", """
      import java.util.List;
      import java.util.Optional;
      import java.util.concurrent.Callable;
      import java.util.function.Function;
      import java.util.function.Supplier;
      import java.util.stream.Collectors;

      class BlockLambdas {
        <T> T call(Callable<T> callable) throws Exception {
          return callable.call();
        }

        <T> T supply(Supplier<T> supplier) {
          return supplier.get();
        }

        List<String> lambdas(List<String> names, boolean flag) throws Exception {
          String a = call(() -> {
            return "x";
          });
          Integer c = supply(() -> {
            Supplier<Integer> nested = () -> 1;
            return nested.get();
          });
          Optional<String> d = Optional.of("v").map(v -> {
            return v + "!";
          });
          return names.stream().map(name -> {
            String trimmed = name.trim();
            return trimmed.isEmpty() ? "?" : trimmed;
          }).collect(Collectors.toList());
        }
      }
      """);
  }

  @Test
  void constructor_chains_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("ConstructorChains.java", """
      class ConstructorChains {
        static class Base {
          Base(String message) {}
          protected Base(int code, Throwable cause) {}
        }

        static class Derived extends Base {
          Derived(String message) {
            super(message);
          }

          Derived(int code, Throwable cause) {
            super(code, cause);
          }
        }

        enum Level {
          LOW("l"), HIGH("h", 2);

          Level(String code) {}

          Level(String code, int weight) {}
        }

        static class Outer {
          class Inner extends Base {
            Inner() {
              super("inner");
            }
          }

          Object anonymous() {
            return new Base("anonymous") {
            };
          }
        }
      }
      """);
  }

  @Test
  void inherited_generics_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("InheritedGenerics.java", """
      import java.util.ArrayList;
      import java.util.Collection;
      import java.util.List;
      import java.util.function.BiFunction;
      import java.util.function.Function;

      class InheritedGenerics {
        interface Mapper<A, B> extends Function<A, B> {
        }

        interface Combiner<A> extends BiFunction<A, A, A> {
        }

        interface Source<T> extends Collection<T> {
        }

        static class Names extends ArrayList<String> {
        }

        int use(Source<String> source, Names names, Mapper<String, Integer> mapper, Combiner<Integer> combiner) {
          int total = mapper.apply("abc") + combiner.apply(1, 2);
          String joined = "a" + "b";
          for (String each : source) {
            total += each.length();
          }
          names.add(joined);
          return total + names.get(0).length() + source.size();
        }
      }
      """);
  }

  @Test
  void generic_calls_without_target_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("GenericCallsWithoutTarget.java", """
      import java.util.Collections;
      import java.util.List;
      import java.util.Map;

      class GenericCallsWithoutTarget {
        static <T extends Comparable<T>> List<T> sorted() {
          return null;
        }

        static <K, V> Map<K, V> mapOf() {
          return null;
        }

        static <T> T first(List<? extends T> list) {
          return null;
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        void casts() {
          Object a = (Map) mapOf();
          Object b = (List) sorted();
          Object c = (Map) Collections.emptyMap();
          Object e = (List<String>) Collections.emptyList();
        }
      }
      """);
  }

  @Test
  void enum_annotations_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("EnumAnnotations.java", """
      import java.lang.annotation.Retention;
      import java.lang.annotation.RetentionPolicy;

      class EnumAnnotations {
        @Retention(RetentionPolicy.RUNTIME)
        @interface Uses {
          Mode[] value();
        }

        enum Mode {
          @Deprecated
          OLD,
          CURRENT
        }

        interface Constants {
          int LIMIT = 3;
        }

        @Uses({Mode.OLD, Mode.CURRENT})
        int use() {
          return Constants.LIMIT + Mode.CURRENT.ordinal();
        }
      }
      """);
  }

  @Test
  void bounded_generic_casts_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("BoundedGenericCasts.java", """
      import java.util.Collections;
      import java.util.List;
      import java.util.Map;

      class BoundedGenericCasts {
        static <T extends Number> List<T> numbers() {
          return null;
        }

        static <T> List<List<T>> nested() {
          return null;
        }

        static <T, U extends T> Map<T, U> pairs() {
          return null;
        }

        static <T> Map<String, T> keyed() {
          return null;
        }

        static <T> T identity() {
          return null;
        }

        static <T> List<String> fixed() {
          return null;
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        void casts() {
          Object a = (List) numbers();
          Object b = (List) nested();
          Object c = (Map) pairs();
          Object d = (List) Collections.unmodifiableList(Collections.emptyList());
          Object e = (Comparable) Collections.max(Collections.<String>emptyList());
          Object f = (Iterable) Collections.singletonList("one");
          Object g = (Map) keyed();
          Object h = (Object) identity();
          Object i = (List) fixed();
          Object j = (Object) java.util.Arrays.asList("a");
          Object k = (Object) java.util.Optional.empty();
          Object l = (Object) String.valueOf(1);
        }
      }
      """);
  }

  @Test
  void enum_bodies_have_the_calls_of_the_ecj_frontend() throws Exception {
    assertSameCalls("EnumBodies.java", """
      class EnumBodies {
        enum Operation {
          PLUS {
            @Override
            int apply(int a, int b) {
              return a + b;
            }
          },
          MINUS {
            @Override
            int apply(int a, int b) {
              return a - b;
            }
          };

          abstract int apply(int a, int b);
        }

        int use(Operation operation) {
          return operation.apply(1, 2) + Operation.valueOf("PLUS").apply(3, 4) + Operation.PLUS.compareTo(operation);
        }
      }
      """);
  }

  @Test
  void inherited_member_types_have_the_tree_of_the_ecj_frontend() throws Exception {
    assertSameTree("InheritedMemberTypes.java", """
      class InheritedMemberTypes {
        static class Base {
          static class Nested {
            int value;
          }

          interface Callback {
            void done();
          }
        }

        static class Sub extends Base {
        }

        static class Deeper extends Sub implements Base.Callback {
          public void done() {
          }
        }

        Sub.Nested nested = new Sub.Nested();
        Deeper.Nested deeper = new Deeper.Nested();

        int use(Sub.Nested value, Deeper.Callback callback) {
          callback.done();
          return value.value + nested.value + deeper.value;
        }
      }
      """, 21);
  }

  @Test
  void constants_of_other_files_have_the_tree_of_the_ecj_frontend() throws Exception {
    InputFile declarations = file("p/Declarations.java", """
      package p;

      public class Declarations {
        public enum Color {
          RED, GREEN;

          public static final Color DEFAULT = RED;
        }

        public interface Limits {
          int MAX = 3;
        }

        @Deprecated
        public enum Legacy {
          @Deprecated
          OLD, NEW
        }

        public @interface Marks {
          Color[] value();
        }
      }
      """);
    InputFile uses = file("p/Uses.java", """
      package p;

      import p.Declarations.Color;
      import p.Declarations.Legacy;
      import p.Declarations.Limits;
      import p.Declarations.Marks;

      class Uses {
        @Marks({Color.RED, Color.GREEN})
        int use(Color color, Legacy legacy) {
          switch (color) {
            case RED:
              return Limits.MAX;
            default:
              return legacy == Legacy.OLD ? Color.DEFAULT.ordinal() : 0;
          }
        }
      }
      """);

    assertSameTrees(21, List.of(declarations, uses));
  }

  @Test
  void a_name_imported_statically_from_two_classes_is_bound_to_the_most_specific_method() throws Exception {
    List<String> calls = semSitterCalls("StaticImportOverloads.java", """
      import static java.util.Objects.toString;
      import static java.lang.Integer.toString;

      class StaticImportOverloads {
        String exact(int number) {
          // The later import takes the primitive exactly, the earlier one only by boxing.
          return toString(number);
        }

        String onlyObject(Object value) {
          // Only the earlier import takes an arbitrary object.
          return toString(value);
        }
      }
      """);

    assertThat(calls).hasSize(2);
    assertThat(calls.get(0)).contains("call Integer.toString");
    assertThat(calls.get(1)).contains("call Objects.toString");
  }

  @Test
  void a_var_of_captured_arguments_and_a_constructor_reference_are_typed() throws Exception {
    List<String> calls = semSitterCalls("CapturedGenericCall.java", """
      import java.util.List;
      import java.util.function.Supplier;
      import java.util.stream.Collectors;
      import java.util.stream.Stream;

      class CapturedGenericCall {
        static class Token<T> {
          static Token<?> get(Class<?> type) {
            return new Token<>();
          }
        }

        static class Factory {
          <T> Supplier<T> get(Token<T> token) {
            return () -> null;
          }
        }

        CapturedGenericCall(String value) {}

        void wildcardArgument(Factory factory, Class<?> type) {
          var supplier = factory.get(Token.get(type));
          Runnable run = () -> supplier.get();
        }

        List<CapturedGenericCall> constructorReference() {
          return Stream.of("a", "b").map(CapturedGenericCall::new).collect(Collectors.toList());
        }
      }
      """);

    assertThat(calls).contains(
      "METHOD_INVOCATION @23:26 call Supplier.get truefalsefalse : java.lang.Object",
      "METHOD_INVOCATION @27:12 call Stream.map truefalsefalse : java.util.stream.Stream",
      "METHOD_INVOCATION @27:12 call Stream.collect truefalsefalse : java.util.List");
  }

  @Test
  void this_and_type_variable_bounds_read_like_ecj() throws Exception {
    String source = """
      import java.io.*;
      class A<T> {
        interface CloseFile extends AutoCloseable { void close() throws FileNotFoundException; }
        interface CloseEof extends AutoCloseable { void close() throws EOFException; }
        Object self() {
          return this;
        }
        <E extends FileNotFoundException> void single(E e) throws E {
          throw e;
        }
        <R extends CloseFile & CloseEof> void both(R r) throws Exception {
          try (R first = r) { }
        }
      }
      """;
    InputFile input = file("A.java", source);
    JavaVersionImpl version = new JavaVersionImpl(21);
    List<String> expected = readings(parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0).get());
    List<String> actual = readings(parseAll(semSitter(version), input).get(0).get());
    assertThat(expected).isNotEmpty();
    assertThat(actual).containsExactlyElementsOf(expected);
  }

  private static List<String> readings(Tree root) {
    List<String> lines = new ArrayList<>();
    new BaseTreeVisitor() {
      @Override
      public void visitReturnStatement(ReturnStatementTree tree) {
        Type type = tree.expression().symbolType();
        lines.add("this " + type.fullyQualifiedName() + " raw=" + type.isRawType() + " parameterized=" + type.isParameterized());
      }

      @Override
      public void visitThrowStatement(ThrowStatementTree tree) {
        Type type = tree.expression().symbolType();
        lines.add("throw " + type.isTypeVar() + " " + type.bounds());
      }

      @Override
      public void visitVariable(VariableTree tree) {
        Type type = tree.type().symbolType();
        if (type.isTypeVar()) {
          lines.add("variable " + type.bounds() + " " + type.symbol().interfaces() + " " + type.symbol().superTypes().stream().map(Type::fullyQualifiedName).sorted().toList());
        }
        super.visitVariable(tree);
      }
    }.visitCompilationUnit((CompilationUnitTree) root);
    return lines;
  }

  @Test
  void enum_constants_of_another_file_are_static_like_in_ecj() throws Exception {
    List<InputFile> inputs = List.of(
      file("q/Kw.java", """
        package q;
        public enum Kw implements Tok {
          AS("as"), IF("if");
          private final String v;
          Kw(String v) { this.v = v; }
          public String v() { return v; }
        }
        """),
      file("q/Tok.java", """
        package q;
        public interface Tok {
          String v();
        }
        """),
      file("p/A.java", """
        package p;
        import static q.Kw.AS;
        class A {
          Object f(q.Kw other) {
            return java.util.List.of(AS, other, q.Kw.IF);
          }
        }
        """));
    JavaVersionImpl version = new JavaVersionImpl(21);
    List<String> expected = constantFlags(parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), inputs).get(2).get());
    List<String> actual = constantFlags(parseAll(semSitter(version), inputs).get(2).get());
    assertThat(expected).contains("AS static=true final=true enum=true", "IF static=true final=true enum=true");
    assertThat(actual).containsExactlyElementsOf(expected);
  }

  private static List<String> constantFlags(Tree root) {
    List<String> lines = new ArrayList<>();
    new BaseTreeVisitor() {
      @Override
      public void visitIdentifier(IdentifierTree tree) {
        Symbol symbol = tree.symbol();
        if (!symbol.isUnknown() && symbol.isVariableSymbol() && symbol.isEnum()) {
          lines.add(tree.name() + " static=" + symbol.isStatic() + " final=" + symbol.isFinal() + " enum=" + symbol.isEnum());
        }
      }
    }.visitCompilationUnit((CompilationUnitTree) root);
    return lines;
  }

  @Test
  void type_parameters_carry_their_annotations() throws Exception {
    assertSameTree("""
      import java.lang.annotation.ElementType;
      import java.lang.annotation.Target;

      @Target(ElementType.TYPE_PARAMETER)
      @interface Marked {
      }

      interface Function2<@Marked T1, @Marked R extends Number> {
        R apply(T1 first);
      }
      """);
  }

  @Test
  void library_methods_declare_their_generic_parameters() throws Exception {
    List<InputFile> inputs = List.of(
      file("q/Holder.java", """
        package q;
        import java.util.List;
        public class Holder<R extends Number> {
          public Holder(Holder<?> other) {}
        }
        """),
      file("p/A.java", """
        package p;
        import java.util.Collections;
        import java.util.List;
        import java.util.Objects;
        import q.Holder;
        class A extends Holder<Integer> {
          A(Holder<?> other) {
            super(other);
          }
          Object f(Holder<Integer> holder, List<String> names) {
            Objects.requireNonNull(names);
            return Collections.singletonList(holder);
          }
        }
        """));
    JavaVersionImpl version = new JavaVersionImpl(21);
    List<String> expected = parameterReadings(parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), inputs));
    List<String> actual = parameterReadings(parseAll(semSitter(version), inputs));
    assertThat(expected).contains("requireNonNull [T] [true]", "singletonList [T] [true]");
    assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
  }

  private static List<String> parameterReadings(List<JParseResult> results) throws Exception {
    List<String> lines = new ArrayList<>();
    for (JParseResult result : results) {
      new BaseTreeVisitor() {
        @Override
        public void visitMethodInvocation(MethodInvocationTree tree) {
          Symbol.MethodSymbol called = tree.methodSymbol();
          if (!called.isUnknown()) {
            for (Symbol member : called.owner().type().symbol().lookupSymbols(called.name())) {
              if (member instanceof Symbol.MethodSymbol method && method.parameterTypes().size() == tree.arguments().size()) {
                lines.add(method.name() + " " + method.parameterTypes() + " " + method.parameterTypes().stream().map(Type::isTypeVar).toList());
              }
            }
          }
          super.visitMethodInvocation(tree);
        }
      }.visitCompilationUnit((CompilationUnitTree) result.get());
    }
    return lines;
  }

  @Test
  void the_javadoc_deprecated_tag_deprecates_a_declaration() throws Exception {
    String source = """
      class A {
        /** @deprecated use other */
        void old() {}

        /**
         * Text.
         * @deprecated
         */
        int field;

        /** Mentions deprecated only in prose. */
        void fine() {}
      }
      """;
    InputFile input = file("A.java", source);
    JavaVersionImpl version = new JavaVersionImpl(21);
    List<String> expected = deprecations(parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0).get());
    List<String> actual = deprecations(parseAll(semSitter(version), input).get(0).get());
    assertThat(expected).containsExactly("old true", "field true", "fine false");
    assertThat(actual).containsExactlyElementsOf(expected);
  }

  private static List<String> deprecations(Tree root) {
    List<String> lines = new ArrayList<>();
    ClassTree type = (ClassTree) ((CompilationUnitTree) root).types().get(0);
    for (Tree member : type.members()) {
      if (member instanceof org.sonar.plugins.java.api.tree.MethodTree method) {
        lines.add(method.simpleName().name() + " " + method.symbol().isDeprecated());
      } else if (member instanceof VariableTree variable) {
        lines.add(variable.simpleName().name() + " " + variable.symbol().isDeprecated());
      }
    }
    return lines;
  }

  @Test
  void a_call_applicable_only_through_an_unchecked_conversion_returns_the_erasure() throws Exception {
    assertSameCalls("A.java", """
      import java.util.*;
      interface Field<T> {
        Field<T> eq(Field<T> other);
        List<T> values(List<T> source);
        List<T> loose(List<?> source);
      }
      class A {
        void f(Field<?> field, Field raw, List rawList) {
          field.eq(raw);
          field.values(rawList);
          field.loose(rawList);
        }
      }
      """);
  }

  private List<String> semSitterCalls(String fileName, String source) throws Exception {
    return calls(parseAll(semSitter(new JavaVersionImpl(21)), file(fileName, source)).get(0));
  }

  /** The calls of a file: the method each one binds to and the type it yields, which is what the checks read. */
  private void assertSameCalls(String fileName, String source) throws Exception {
    InputFile input = file(fileName, source);
    JavaVersionImpl version = new JavaVersionImpl(21);
    List<String> expected = calls(parseAll(JDTParser.create(JParser.Mode.BATCH, version, List.of(), false, true), input).get(0));
    List<String> actual = calls(parseAll(semSitter(version), input).get(0));
    assertThat(actual).containsExactlyElementsOf(expected);
  }

  private static List<String> calls(JParseResult result) throws Exception {
    return describe(result).stream().filter(line -> line.startsWith("METHOD_INVOCATION")).toList();
  }

  private void assertSameTree(String source) throws Exception {
    assertSameTree(source, 21);
  }

  private void assertSameTree(String source, int javaVersion) throws Exception {
    assertSameTree("A.java", source, javaVersion);
  }

  private void assertSameTree(String fileName, String source, int javaVersion) throws Exception {
    assertSameTrees(javaVersion, List.of(file(fileName, source)));
  }

  private void assertSameTrees(int javaVersion, List<InputFile> inputs) throws Exception {
    assertSameTrees(new JavaVersionImpl(javaVersion), List.of(), inputs);
  }

  private void assertSameTrees(JavaVersionImpl version, List<File> classpath, List<InputFile> inputs) throws Exception {
    List<JParseResult> expectedResults = parseAll(JDTParser.create(JParser.Mode.BATCH, version, classpath, false, true), inputs);
    List<JParseResult> actualResults = parseAll(semSitter(version, classpath), inputs);

    assertThat(actualResults).hasSameSizeAs(expectedResults);
    for (int i = 0; i < expectedResults.size(); i++) {
      assertSameDescription(inputs.get(i).filename(), describe(expectedResults.get(i)), describe(actualResults.get(i)));
    }
  }

  private static void assertSameDescription(String fileName, List<String> expected, List<String> actual) {
    int common = Math.min(expected.size(), actual.size());
    int mismatch = 0;
    while (mismatch < common && expected.get(mismatch).equals(actual.get(mismatch))) {
      mismatch++;
    }
    assertThat(actual.subList(Math.max(0, mismatch - 2), Math.min(actual.size(), mismatch + 4)))
      .as("file %s: first difference at node %d of %d", fileName, mismatch, expected.size())
      .containsExactlyElementsOf(expected.subList(Math.max(0, mismatch - 2), Math.min(expected.size(), mismatch + 4)));
    assertThat(actual).hasSameSizeAs(expected);
  }

  private JParser semSitter() {
    return semSitter(new JavaVersionImpl(21));
  }

  private JParser semSitter(JavaVersionImpl version) {
    return semSitter(version, List.of());
  }

  private JParser semSitter(JavaVersionImpl version, List<File> classpath) {
    return new SemSitterParser(JParser.Mode.BATCH, version, classpath, root -> SemSitterClient.start(executable, root),
      SemSitterAstConverter::convert);
  }

  private static List<JParseResult> parseAll(JParser parser, InputFile input) {
    return parseAll(parser, List.of(input));
  }

  private static List<JParseResult> parseAll(JParser parser, List<InputFile> inputs) {
    List<JParseResult> results = new ArrayList<>();
    parser.parse(inputs, () -> false, new AnalysisProgress(inputs.size()), (file, result) -> results.add(result));
    return results;
  }

  private Path compileSources(String outputDirName, Path... sources) throws IOException {
    Path out = project.resolve(outputDirName);
    Files.createDirectories(out);
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertThat(compiler).isNotNull();
    List<String> args = new ArrayList<>();
    args.add("-d");
    args.add(out.toString());
    for (Path source : sources) {
      args.add(source.toString());
    }
    int compiled = compiler.run(null, null, null, args.toArray(new String[0]));
    assertThat(compiled).isZero();
    return out;
  }

  private InputFile file(String name, String source) throws IOException {
    Path target = project.resolve(name);
    Files.createDirectories(target.getParent());
    Files.writeString(target, source, StandardCharsets.UTF_8);
    return new TestInputFileBuilder("module", name)
      .setModuleBaseDir(project)
      .setCharset(StandardCharsets.UTF_8)
      .setLanguage("java")
      .setContents(source)
      .build();
  }

  private static List<String> describe(JParseResult result) throws Exception {
    return describe(result.get());
  }

  private static List<String> describe(Tree root) {
    return describe(root, false);
  }

  private static List<String> describe(Tree root, boolean normalizeUnknownTypes) {
    List<String> lines = new ArrayList<>();
    describe(root, lines, normalizeUnknownTypes);
    return lines;
  }

  private static List<String> describeOverloadSignatures(Tree root) {
    List<String> signatures = new ArrayList<>();
    collectOverloadSignatures(root, signatures);
    return signatures;
  }

  private static void collectOverloadSignatures(Tree tree, List<String> signatures) {
    if (tree instanceof MethodInvocationTree invocation) {
      Symbol.MethodSymbol method = invocation.methodSymbol();
      String params = method.parameterTypes().stream()
        .map(Type::fullyQualifiedName)
        .reduce((a, b) -> a + "," + b)
        .orElse("");
      signatures.add(method.name() + "(" + params + ")");
    }
    JavaTree javaTree = (JavaTree) tree;
    if (javaTree.isLeaf()) {
      return;
    }
    for (Tree child : javaTree.getChildren()) {
      if (child != null) {
        collectOverloadSignatures(child, signatures);
      }
    }
  }

  private static List<String> describeTrivias(Tree root) {
    List<String> trivias = new ArrayList<>();
    collectTrivias(root, trivias);
    return trivias;
  }

  private static void collectTrivias(Tree tree, List<String> trivias) {
    if (tree instanceof SyntaxToken token) {
      for (SyntaxTrivia trivia : token.trivias()) {
        SyntaxTrivia.CommentKind kind = triviaKind(trivia);
        trivias.add(kind + " @" + trivia.range().start().line() + ':' + trivia.range().start().column() + " " + trivia.comment());
      }
      return;
    }
    JavaTree javaTree = (JavaTree) tree;
    if (javaTree.isLeaf()) {
      return;
    }
    for (Tree child : javaTree.getChildren()) {
      if (child != null) {
        collectTrivias(child, trivias);
      }
    }
  }

  private static SyntaxTrivia.CommentKind triviaKind(SyntaxTrivia trivia) {
    for (SyntaxTrivia.CommentKind kind : SyntaxTrivia.CommentKind.values()) {
      if (trivia.isComment(kind)) {
        return kind;
      }
    }
    throw new IllegalStateException("Unknown trivia kind: " + trivia.comment());
  }

  private static void describe(Tree tree, List<String> lines, boolean normalizeUnknownTypes) {
    StringBuilder line = new StringBuilder(tree.kind().name());
    SyntaxToken first = tree.firstToken();
    if (first != null) {
      line.append(" @").append(first.range().start().line()).append(':').append(first.range().start().column());
    }
    if (tree instanceof IdentifierTree identifier) {
      String typeName = normalizeUnknownTypes && identifier.symbolType().isUnknown() ? "!Unknown!" : identifier.symbolType().fullyQualifiedName();
      line.append(" id ").append(identifier.name()).append(" : ").append(typeName).append(' ').append(symbol(identifier.symbol()));
    } else if (tree instanceof MethodInvocationTree invocation) {
      String typeName = normalizeUnknownTypes && invocation.symbolType().isUnknown() ? "!Unknown!" : invocation.symbolType().fullyQualifiedName();
      line.append(" call ").append(symbol(invocation.methodSymbol())).append(" : ").append(typeName);
    }
    lines.add(line.toString());
    JavaTree javaTree = (JavaTree) tree;
    if (javaTree.isLeaf()) {
      return;
    }
    for (Tree child : javaTree.getChildren()) {
      if (child != null) {
        describe(child, lines, normalizeUnknownTypes);
      }
    }
  }

  private static String symbol(Symbol symbol) {
    if (symbol.isUnknown()) {
      return "unknown";
    }
    String owner = symbol.owner() == null ? "" : symbol.owner().name() + ".";
    String kinds = String.valueOf(symbol.isMethodSymbol()) + symbol.isVariableSymbol() + symbol.isTypeSymbol();
    return owner + symbol.name() + " " + kinds;
  }
}
