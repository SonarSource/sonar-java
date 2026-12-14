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

import org.junit.jupiter.api.Test;
import org.sonar.java.semsitter.JTypeFixtures;
import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.Tree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.convert;
import static org.sonar.java.semsitter.converter.ConversionStateFixtures.parse;

class ConverterCoverageTest {

  private static final String ALL_CONSTRUCTS = """
    /* block comment */
    package p.cov;

    import java.io.Closeable;
    import java.util.*;
    import static java.lang.Math.max;
    import static java.util.Collections.*;

    /**
     * Javadoc comment.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public sealed class AllConstructs<T extends Number & Comparable<T>> permits AllConstructs.Sub {
      // line comment
      private static final int CONST = 1 + 2 - 3 * 4 / 2 % 3;
      private int count;
      private final String[] names = new String[] {"a", "b"};
      private final int[][] matrix = new int[2][3];

      static {
        int s = CONST << 1 >> 1 >>> 1;
      }

      {
        count = 0;
      }

      public AllConstructs() {
        this(0);
      }

      public AllConstructs(int initial) {
        super();
        this.count = initial;
      }

      public static final class Sub extends AllConstructs<Integer> {
        public Sub() {
          super(1);
        }
      }

      public interface Api {
        int DEFAULT = 42;
        default int compute(int x) { return helper(x); }
        private int helper(int x) { return x + 1; }
        static Api empty() { return new Api() {}; }
      }

      public enum Kind {
        FIRST(1) {
          @Override
          int weight() { return 10; }
        },
        SECOND(2) {
          @Override
          int weight() { return 20; }
        };
        final int code;
        Kind(int code) { this.code = code; }
        abstract int weight();
      }

      public record Pair<A, B>(A first, B second) {
        public Pair {
          if (first == null) {
            throw new IllegalArgumentException("first");
          }
        }
      }

      public @interface Tag {
        String value() default "x";
        int[] nums() default {1, 2};
      }

      class Inner {
        int readOuter() { return AllConstructs.this.count; }
      }

      @Tag(value = "demo", nums = {3, 4})
      public <U extends CharSequence> int statements(Object input, U... args) throws Exception {
        int a = 1;
        a += 2; a -= 1; a *= 2; a /= 2; a %= 3;
        a &= 7; a |= 1; a ^= 2; a <<= 1; a >>= 1; a >>>= 1;
        a++; ++a; a--; --a;
        int b = ~a + (-a) + (+a);
        boolean flag = !(a == b) && (a != b) || (a < b) || (a <= b) || (a > b) || (a >= b);
        int tern = flag ? a : b;
        var text = \"\"\"
          hello
          world
          \"\"\";
        char ch = 'x';
        long lg = 10L;
        float fl = 1.5f;
        double db = 2.5d;
        Object nil = null;
        Class<?> cls = String.class;
        Inner inner = this.new Inner();

        if (flag) {
          count = tern;
        } else if (a > 0) {
          count = b;
        } else {
          count = 0;
        }

        outer:
        for (int i = 0, j = 1; i < 3; i++, j++) {
          if (i == 1) continue outer;
          if (i == 2) break outer;
        }

        for (U arg : args) {
          if (arg != null) {
            count += arg.length();
          }
        }

        while (a > 0) {
          a--;
        }
        do {
          a++;
        } while (a < 1);

        synchronized (this) {
          assert count >= 0 : "negative";
        }

        try (Closeable c = () -> {}) {
          if (input instanceof String s && !s.isEmpty()) {
            count += s.length();
          } else if (input instanceof Pair(var x, var y)) {
            count += x.hashCode() + y.hashCode();
          }
        } catch (IllegalArgumentException | IllegalStateException e) {
          throw e;
        } catch (Exception e) {
          count = -1;
        } finally {
          count += 0;
        }

        int sw = switch (input) {
          case null -> 0;
          case String s when s.length() > 3 -> s.length();
          case Integer i -> {
            yield i + 1;
          }
          case Pair(var p1, var p2) -> 2;
          default -> 3;
        };

        switch (Kind.FIRST) {
          case FIRST:
            sw += 1;
            break;
          case SECOND:
            sw += 2;
            break;
          default:
            sw += 3;
        }

        List<String> list = new ArrayList<>(emptyList());
        list.addAll(Arrays.asList(names));
        list.forEach(s -> System.out.println(s));
        list.forEach((String s) -> { count += s.length(); });
        java.util.function.Function<String, Integer> fn = String::length;
        java.util.function.Supplier<ArrayList<String>> ctor = ArrayList::new;
        java.util.function.IntFunction<String[]> arrCtor = String[]::new;
        java.util.function.Supplier<Integer> bound = text::length;
        int cast = (int) (double) max(1, 2);
        int elem = matrix[0][0];

        class Local {
          int val() { return sw + cast + elem + inner.readOuter() + fn.apply("a") + ctor.get().size() + arrCtor.apply(1).length + bound.get(); }
        }
        return new Local().val();
      }
    }
    """;

  private static final String MODULE_INFO = """
    module p.cov {
      requires transitive java.logging;
      exports p.cov to java.base;
      opens p.cov;
      uses java.lang.Runnable;
      provides java.lang.Runnable with p.cov.AllConstructs;
    }
    """;

  private static final String PACKAGE_INFO = """
    @Deprecated
    package p.cov;
    """;

  @Test
  void converts_all_java_constructs_via_live_server() {
    JTypeFixtures.ServerDocument parsed = parse("AllConstructs.java", ALL_CONSTRUCTS, 21);
    CompilationUnitTree unit = convert(parsed.document(), parsed.types(), 21);

    assertThat(unit.packageDeclaration()).isNotNull();
    assertThat(unit.imports()).hasSize(4);
    assertThat(unit.types()).hasSize(1);
    assertThat(countNodes(unit)).isGreaterThan(200);
  }

  private static final String MORE_CONSTRUCTS = """
    package p.cov;

    import java.util.*;
    import java.util.function.*;

    class Base {
      int field = 1;
      String greet(String s) { return s; }
      <X> X id(X x) { return x; }
    }

    public class MoreConstructs extends Base {
      static class StaticNested<E> {
        E item;
        StaticNested(E item) { this.item = item; }
      }

      class MemberInner {
        String fromOuterSuper() { return MoreConstructs.super.greet("hi"); }
        int outerField() { return MoreConstructs.this.field; }
      }

      int[][] nestedArr = {{1, 2}, {3, 4}};
      int hex = 0xFF_00;
      int bin = 0b1010_0101;
      int oct = 077;
      Class<?> primClass = int.class;
      Class<?> voidClass = void.class;
      Class<?> arrClass = String[].class;

      void exercise(List<? extends Number> nums, List<? super Integer> sink, Map<String, List<Integer>> map) {
        String g = super.greet(this.<String>id("world"));
        StaticNested<String> sn = new StaticNested<>("a");
        MemberInner mi = new MemberInner();
        Supplier<String> superRef = super::toString;
        Function<String[], List<String>> genericRef = Arrays::<String>asList;
        BiFunction<Integer, Integer, Integer> varLambda = (var x, var y) -> x + y;
        UnaryOperator<String> singleLambda = s -> s.trim();
        Runnable blockLambda = () -> { int local = 1; local++; };
        List<String> list = new ArrayList<>();
        list.add(g);
        list.add(sn.item);
        list.add(mi.fromOuterSuper());
        list.add(superRef.get());
        list.addAll(genericRef.apply(new String[] {"x"}));
        int v = varLambda.apply(1, 2) + singleLambda.apply(" a ").length() + mi.outerField();
        blockLambda.run();

        int multi = switch (v) {
          case 1, 2, 3 -> 10;
          default -> 20;
        };

        for (;;) {
          if (multi > 0) break;
        }
        int k = 0;
        for (k = 1; k < 2; k++) {
          sink.add(k);
        }
        Number first = nums.isEmpty() ? null : nums.get(0);
        if (first != null && map.containsKey("a")) {
          sink.add(first.intValue());
        }
      }
    }
    """;

  @Test
  void converts_more_expressions_lambdas_and_names() {
    JTypeFixtures.ServerDocument parsed = parse("MoreConstructs.java", MORE_CONSTRUCTS, 21);
    CompilationUnitTree unit = convert(parsed.document(), parsed.types(), 21);
    assertThat(unit.types()).hasSize(2);
    assertThat(countNodes(unit)).isGreaterThan(150);
  }

  private static final String EDGE_CONSTRUCTS = """
    package p.cov;

    import java.lang.annotation.*;
    import java.util.*;
    import java.util.function.*;

    @Target(ElementType.TYPE_USE)
    @interface TU {}

    interface Func {
      int apply(int a, int b);
    }

    public class EdgeConstructs {
      static final int[][] EMPTY_2D = new int[2][];
      String @TU [] annotatedArr;
      List<@TU String> annotatedList;
      int[] simpleInit = {1, 2, 3};

      static int staticMethod(int a, int b) { return a + b; }
      int instanceMethod(int a, int b) { return a - b; }

      EdgeConstructs() {}
      EdgeConstructs(int... vals) {}

      void more(Object o, int[] arr, EdgeConstructs other) {
        Func f1 = EdgeConstructs::staticMethod;
        Func f2 = this::instanceMethod;
        Func f3 = other::instanceMethod;
        Func f4 = (a, b) -> a * b;
        Func f5 = (final int a, final int b) -> { return a / (b == 0 ? 1 : b); };
        Supplier<EdgeConstructs> c1 = EdgeConstructs::new;
        Function<int[], EdgeConstructs> c2 = EdgeConstructs::new;
        BiFunction<EdgeConstructs, Integer, Integer> unbound = (e, x) -> e.instanceMethod(x, 1);

        int sum = f1.apply(1, 2) + f2.apply(3, 1) + f3.apply(4, 2) + f4.apply(2, 3) + f5.apply(6, 2);
        sum += c1.get().hashCode() + c2.apply(arr).hashCode() + unbound.apply(this, 5);

        int sw = switch (o) {
          case String s -> s.length();
          case Integer i when i > 0 -> i;
          case null, default -> 0;
        };
        if (o instanceof String s) {
          sum += s.length();
        }
        String label = switch (sum) {
          case 0 -> "zero";
          case 1, 2 -> "small";
          default -> "other";
        };
        int x = (arr[0] = sw + label.length());
        int y = arr[0] += 1;
        boolean b = (x > 0) ^ (y > 0) & (sum != 0) | false;
        assert b;
        ;
      }
    }
    """;

  @Test
  void converts_edge_expressions_and_statements() {
    JTypeFixtures.ServerDocument parsed = parse("EdgeConstructs.java", EDGE_CONSTRUCTS, 21);
    CompilationUnitTree unit = convert(parsed.document(), parsed.types(), 21);
    assertThat(unit.types()).hasSize(3);
    assertThat(countNodes(unit)).isGreaterThan(150);
  }

  private static final String INFERENCE_CONSTRUCTS = """
    package p.cov;

    import java.util.*;
    import java.util.function.*;
    import java.util.stream.*;

    public class InferenceConstructs {
      static <T> T pick(T a, T b) { return a; }
      static <T, R> List<R> transform(List<T> items, Function<? super T, ? extends R> fn) {
        return items.stream().map(fn).collect(Collectors.toList());
      }
      static <T> Optional<T> wrap(T value) { return Optional.ofNullable(value); }
      static void overloaded(Consumer<String> c) {}
      static void overloaded(Function<String, Integer> f) {}
      static <T> void consumeBox(List<T> list, Consumer<T> consumer) { list.forEach(consumer); }

      List<String> diamondReturn(boolean flag) {
        if (flag) {
          return new ArrayList<>();
        }
        return flag ? new ArrayList<>() : Collections.emptyList();
      }

      Map<String, Integer> run(List<String> input, boolean cond) {
        List<Integer> lengths = transform(input, s -> s.length());
        List<Integer> lengthsRef = transform(input, String::length);
        Optional<Integer> mapped = wrap("hello").map(String::length).filter(n -> n > 0);
        int orElse = mapped.orElseGet(() -> 0);
        List<String> sorted = input.stream()
          .filter(s -> !s.isEmpty())
          .sorted(Comparator.comparing(String::length))
          .toList();
        overloaded((String s) -> { System.out.println(s); });
        overloaded((String s) -> s.length());
        overloaded(String::length);
        consumeBox(new ArrayList<>(input), s -> System.out.println(s.trim()));
        List<String> anonDiamond = new ArrayList<>() {};
        Map<String, Integer> byLen = input.stream().collect(Collectors.toMap(Function.identity(), String::length));
        Map<Integer, List<String>> grouped = input.stream().collect(Collectors.groupingBy(String::length));
        List<String> ofList = List.of("a", "b");
        String picked = pick("a", cond ? "b" : "c");
        Map<String, Integer> result = new HashMap<>();
        result.put(picked, lengths.size() + lengthsRef.size() + orElse + sorted.size() + anonDiamond.size() + byLen.size() + grouped.size() + ofList.size());
        return result;
      }
    }
    """;

  @Test
  void converts_type_inference_and_poly_expressions() {
    JTypeFixtures.ServerDocument parsed = parse("InferenceConstructs.java", INFERENCE_CONSTRUCTS, 21);
    CompilationUnitTree unit = convert(parsed.document(), parsed.types(), 21);
    assertThat(unit.types()).hasSize(1);
    assertThat(countNodes(unit)).isGreaterThan(150);
  }

  @Test
  void converts_module_info_and_package_info() {
    JTypeFixtures.ServerDocument mod = parse("module-info.java", MODULE_INFO, 21);
    CompilationUnitTree modUnit = convert(mod.document(), mod.types(), 21);
    assertThat(modUnit.moduleDeclaration()).isNotNull();
    assertThat(modUnit.moduleDeclaration().moduleDirectives()).hasSize(5);

    JTypeFixtures.ServerDocument pkg = parse("package-info.java", PACKAGE_INFO, 21);
    CompilationUnitTree pkgUnit = convert(pkg.document(), pkg.types(), 21);
    assertThat(pkgUnit.packageDeclaration()).isNotNull();
    assertThat(pkgUnit.packageDeclaration().annotations()).hasSize(1);
  }

  private static int countNodes(CompilationUnitTree unit) {
    int[] count = {0};
    unit.accept(new BaseTreeVisitor() {
      @Override
      protected void scan(Tree tree) {
        if (tree != null) {
          count[0]++;
        }
        super.scan(tree);
      }
    });
    return count[0];
  }
}
