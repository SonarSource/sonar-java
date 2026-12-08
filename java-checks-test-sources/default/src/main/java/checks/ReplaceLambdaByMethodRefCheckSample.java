package checks;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

class LambdaA {
  void fun() {
    String strings = "test";
    Runnable run = () -> System.out.println(strings);
    run.run();
    IntStream.range(1, 5)
        .map((x) -> x * x)
        .map(x -> square(x))

        .map(x -> {
          return square(x);
        })
        .map(this::square)
        .forEach(System.out::println);
    IntStream.range(1, 5).forEach(x -> System.out.println(x));
    IntStream.range(1, 5).forEach(x -> {
          System.out.println(x);
        });
    IntStream.range(1, 5).forEach(x -> {return;});

    Arrays.asList("bar").stream().filter(string -> string.startsWith("b"));
    Arrays.asList(new LambdaA()).stream().filter(a -> a.coolerThan(0, a));

    biConsumer((x, y) -> { ; });
    biConsumer((x, y) -> { ;; });
  }

  void generics() {
    Stream.of(Integer.valueOf(42)).forEach(x -> new java.util.ArrayList<String>(x)); // false-negative, generics are not supported
    Stream.of(Integer.valueOf(42)).forEach(x -> new java.util.ArrayList<>(x)); // false-negative, generics are not supported
    Stream.of(Integer.valueOf(42)).forEach(java.util.ArrayList<String>::new);
    Stream.of(Integer.valueOf(42)).forEach(java.util.ArrayList::new);
  }

  void biConsumer(BiConsumer consumer) {
  }

  void runnable(Runnable runnable) {
  }

  void foo(List<String> list, String a) {
    list.stream().map(String::toLowerCase).close();

    list.stream().map(s -> s.toLowerCase()).close();
    list.stream().map(s -> { return s.toLowerCase(); }).close();

    list.stream().map(s -> new String()).close();
    list.stream().map(s -> a.toLowerCase()).close();
    list.stream().map(s -> s.toLowerCase().toUpperCase()).close();
    list.stream().forEach(s -> fun());
    list.stream().reduce((x, y) -> x.toLowerCase());
  }

  int square(int x) {
    return x * x;
  }

  boolean coolerThan(int i, LambdaA a) {
    return true;
  }

  Collection<Number> values = transform(
    input -> getValueProvider().apply(input).getValue() //cannot be replaced by  a method reference.
  );

  Collection<Number> values2 = transform2((input, input2) -> getValueProvider().apply(input)); //cannot be replaced by  a method reference.

  LambdaA getValueProvider() {
    return null;
  }
  LambdaA getValue() {
    return null;
  }
  LambdaA apply(LambdaA a) {
    return a;
  }

  Collection transform(F f) {return null;}
  Collection transform2(F2 f) {return null;}
  interface F2 {
    LambdaA apply(LambdaA a1, LambdaA a2);
  }
  interface F {
    LambdaA apply(LambdaA a1);
  }

  static class Nested {
    void doSomething() {}

    int method() {
      return 1;
    }

    void multiline() {
      Optional.empty().map(x -> {
        doSomething();
        return method();
      });
    }
  }

  void nullChecks(List<String> strings, String s2) {
    strings.stream().filter(s1 -> s1 != null);
    strings.stream().filter(string -> string != null);
    strings.stream().filter(s -> { return s != null; });
    strings.stream().filter(string -> (string) == null);
    strings.stream().filter(string -> null == string);
    strings.stream().filter(s -> (((s == null))));

    strings.stream().filter(Objects::nonNull);
    strings.stream().filter(Objects::isNull);

    strings.stream().filter(s -> s != null);
    strings.stream().filter(s -> s == null);

    strings.stream().filter(s -> (((s == s2))));
    strings.stream().filter(s -> (((s2 == s))));
    strings.stream().filter(s -> (((s2 == null))));
    strings.stream().filter(s -> (((null == null))));
  }

  void append(StringBuilder sb, List<Object> list) {
    list.forEach(item -> sb.append("\n").append(item));
  }
}

class LambdaD {

  LambdaD(Object o) { /* ... */ }
  String foo() { return ""; }
  void bar(java.util.function.Supplier<String> supplier) { /* ... */ }

  void test(Object param) {
    bar(() -> new LambdaD(param).foo());
    bar(new LambdaD(param)::foo);
  }
}

class TestA {

}


class CastCheck {

  void bar(java.util.function.Function<Object, String> function) { /* ... */ }
  void bar2(java.util.function.BiFunction<Object, Object, String> function) { /* ... */ }
  void bar3(java.util.function.Function<Object, List<String>> function) { /* ... */ }
  void bar4(java.util.function.Function<Object, TestA> function) { /* ... */ }
  void bar5(java.util.function.Function<Object, TestA[]> function) { /* ... */ }
  void bar6(java.util.function.Function<Object, TestA[][]> function) { /* ... */ }
  void bar7(java.util.function.Function<Object, List<TestA[][]>> function) { /* ... */ }
  void bar8(java.util.function.Function<Object, List<TestA[][]>[]> function) { /* ... */ }
  void bar9(java.util.function.Function<Object, Character> f) { /* ... */ }

  void  barbar(java.util.function.Predicate<Object> function) { /* ... */ }
  void barbar2(java.util.function.BiPredicate<Object, String> function) { /* ... */ }
  void barbar3(java.util.function.Predicate<List<String>> function) { /* ... */ }
  void barbar4(java.util.function.Predicate<Object> function) { /* ... */ }
  void barbar5(java.util.function.Predicate<Object[]> function) { /* ... */ }
  void barbar6(java.util.function.Predicate<Object[][]> function) { /* ... */ }
  void barbar7(java.util.function.Predicate<List<TestA[][]>> function) { /* ... */ }
  void barbar8(java.util.function.Predicate<List<TestA[][]>[]> function) { /* ... */ }
  void barbar9(java.util.function.Predicate<Object> f) { /* ... */ }

  void testInstanceOf(Object param) {
    barbar((o) -> o instanceof String);
    barbar(String.class::isInstance);

    barbar4((o) -> o instanceof TestA);
    barbar4(TestA.class::isInstance);

    barbar3(List.class::isInstance);
    barbar3((o) -> o instanceof List);

    barbar5(TestA[].class::isInstance);
    barbar5((o) -> o instanceof TestA[]);

    barbar6(TestA[][].class::isInstance);
    barbar6((o) -> o instanceof TestA[][]);

    barbar7(List.class::isInstance);
    barbar7((o) -> o instanceof List );

    barbar8(List[].class::isInstance);
    barbar8((o) -> o instanceof List[] );

    barbar9(char.class::isInstance);
    barbar9(Character.class::isInstance);
    barbar9((o) -> o instanceof Character);
  }

  void testInstanceOf2(Object param) {
    barbar((o) -> {
      return o instanceof String;
    });
  }

  void testInstanceOf3(Object param) {
    barbar2((a, b) -> {
      return a instanceof String;
    });
  }

  void testInstanceOf4(Object param) {
    barbar(o -> {
      return o instanceof String && true;
    });
  }

  void testInstanceOf5(Object param) {
    Object o2 =  new Object();
    barbar(o -> {
      return o2 instanceof String;
    });
  }

  void testCasts(Object param) {
    bar((object) -> (String) object);
    bar((o) -> (String) o);
    bar(String.class::cast);

    bar4((object) -> (TestA) object);
    bar4((o) -> (TestA) o);
    bar4(TestA.class::cast);

    bar3(List.class::cast);
    bar3((o) -> (List<String>) o);

    bar5(TestA[].class::cast);
    bar5((o) -> (TestA[]) o);
    bar5((object) -> (TestA[]) object);

    bar6(TestA[][].class::cast);
    bar6((o) -> (TestA[][]) o);
    bar6((object) -> (TestA[][]) object);

    bar7(List.class::cast);
    bar7((o) -> (List<TestA[][]>) o);

    bar8(List[].class::cast);
    bar8((o) -> (List<TestA[][]>[]) o);

    bar9(char.class::cast);
    bar9(Character.class::cast);
    bar9((object) -> (char) object);
    bar9((object) -> (Character) object);

    "abc".chars().mapToObj(i -> (char) i);
    "abc".chars().mapToObj(char.class::cast); // since casting Integer to char is invalid, this change would turn a valid cast into an invalid one
  }

  void testCasts2(Object param) {
    bar((o) -> {
      return (String)o;
    });
  }

  void testCasts3(Object param) {
    bar2((a, b) -> {
      return (String)a;
    });
  }

  void testCasts4(Object param) {
    bar(o -> {
      return (String)o.getClass().getCanonicalName();
    });
  }

  void testCasts5(Object param) {
    Object o2 =  new Object();
    bar(o -> {
      return (String)o2;
    });
  }

  void quickFixes(List<String> strings) {
    IntStream.range(1, 5).forEach(x -> staticMethod(x));
    IntStream.range(1, 5).forEach(x -> CastCheck.staticMethod(x));

    // fix@qf1 {{Replace with "CastCheck::staticMethod"}}

    IntStream.range(1, 5).forEach(param -> staticMethod(param));

    // fix@qf2 {{Replace with "CastCheck::staticMethod"}}

    IntStream.range(1, 5).forEach(x -> notStatic(x));

    // fix@qf3 {{Replace with "this::notStatic"}}

    Nested n = new Nested(1);
    IntStream.range(1, 5).forEach(x -> n.takeInt(x));

    // fix@qf4 {{Replace with "n::takeInt"}}

    IntStream.range(1, 5).forEach(x -> NestedStatic.takeIntStatic(x)); // FN, do not report an issue because NestedStatic is not final

    IntStream.range(1, 5).forEach(x -> new Nested(x));

    // fix@qf_new_class {{Replace with "Nested::new"}}

    IntStream.range(1, 5).forEach(x -> new CastCheck.Nested(x));

    // fix@qf_new_class2 {{Replace with "CastCheck.Nested::new"}}


    IntStream.range(1, 5).forEach(x -> new NestedStatic.NestedInNested(x));

    // fix@qf_new_class3 {{Replace with "NestedStatic.NestedInNested::new"}}


    strings.stream()
      .map(s -> s.toLowerCase())

      // fix@qf5 {{Replace with "String::toLowerCase"}}

      .map(s -> {

        return s.toLowerCase();
      })
      // fix@qf6 {{Replace with "String::toLowerCase"}}

      .forEach(x -> System.out.println(x));

    // fix@qf7 {{Replace with "System.out::println"}}


    strings.stream().filter(string -> string != null);

    // fix@qf_null1 {{Replace with "Objects::nonNull"}}

    strings.stream().filter(s -> (s) == null);

    // fix@qf_null2 {{Replace with "Objects::isNull"}}

    barbar((o) -> o instanceof String);

    // fix@qf_instance_of {{Replace with "String.class::isInstance"}}

    bar((object) -> (String) object);

    // fix@qf_cast1 {{Replace with "String.class::cast"}}

    bar6((object) -> (TestA[][]) object);

    // fix@qf_cast2 {{Replace with "TestA[][].class::cast"}}


    strings.stream().allMatch(it -> "x1".equals(it));

    // fix@qf_str_lit {{Replace with ""x1"::equals"}}

  }

  int notStatic(int x) {
    return x * x;
  }

  static int staticMethod(int x) {
    return x * x * x;
  }

  class Nested {
    {
      IntStream.range(1, 5).forEach(parameter -> takeInt(parameter));

      // Could be simpler: "this::takeInt", but add the class name since we can not get the enclosing method
      // fix@qf_init {{Replace with "Nested.this::takeInt"}}


      IntStream.range(1, 5).forEach(parameter -> notStatic(parameter));

      // fix@qf_init2 {{Replace with "CastCheck.this::notStatic"}}

    }

    Nested(int x) {

    }

    void quickFixInNestedClass() {
      IntStream.range(1, 5).forEach(parameter -> notStatic(parameter));

      // fix@qf_this {{Replace with "CastCheck.this::notStatic"}}


      IntStream.range(1, 5).forEach(parameter -> staticMethod(parameter));

      // fix@qf_this2 {{Replace with "CastCheck::staticMethod"}}

    }

    class NestedDeeper {
      void quickFixInNestedClass() {
        IntStream.range(1, 5).forEach(parameter -> notStatic(parameter));

        // fix@qf_this3 {{Replace with "CastCheck.this::notStatic"}}

      }
    }

    public int takeInt(int x) {
      return 1 + x;
    }

    public int doSomething() {
      return 1;
    }
  }

  void quickFixInNestedClass() {
    Stream.of(new NestedExtend()).forEach(x -> x.doSomething());

    // fix@qf_method_override {{Replace with "Nested::doSomething"}}


    Stream.of(new NestedExtendOverrideTakeInt()).forEach(x -> x.doSomething());

    // fix@qf_method_override3 {{Replace with "Nested::doSomething"}}

    Stream.of(new NestedExtendOverrideTakeInt()).forEach(parameterWithLongName -> parameterWithLongName.doSomething());

    // fix@qf_method_override2 {{Replace with "Nested::doSomething"}}

  }

  class NestedExtend extends Nested {
    NestedExtend() {
      super(1);
    }
  }

  class NestedExtendOverrideTakeInt extends Nested {
    NestedExtendOverrideTakeInt() {
      super(1);
    }

    public int doSomething() {
      return 1;
    }
  }

  static class NestedStatic {
    public static int takeIntStatic(int x) {
      return 1 + x;
    }

    static class NestedInNested {
      NestedInNested(int x) {

      }
    }
  }
}

class LambdaB {
  void intToString() {
    apply((i, r) -> Integer.toString(i, r));

    // fix@qf_int_to_str2 {{Replace with "Integer::toString"}}

  }

  String apply(BiFunction<Integer, Integer, String> f) {
    return f.apply(10, 16);
  }
}

class MultiArityTest {
  void test() {
    BiFunction<MultiArityTest, Integer, String> test = (mat, i) -> foo(mat, i);
  }
  String foo(int x) { return Integer.toString(x); }
  static String foo(MultiArityTest mat, int x) { return Integer.toString(x); }
}

class TestObject {
  String foo() {
    return null;
  }

  int spam() {
    return 0;
  }

  static int spam(TestObject to) {
    return to.hashCode();
  }

  int eggs() throws Exception {
    throw new UnsupportedOperationException();
  }
}

class TestNumber extends TestObject {
  static String foo(TestNumber tn) {
    return null;
  }
  String foo() {
    return "Number here";
  }

  void test() {
    Optional.of(new TestNumber()).map(testNumber -> testNumber.foo());

    // fix@qf_supertype {{Replace with "TestObject::foo"}}

  }
}
class TestInteger extends TestNumber {
  String foo() {
    return "Integer here";
  }

  int eggs() {
    return 42;
  }

  static int eggs(TestInteger ti) {
    return ti.hashCode();
  }

  String bar(String s) {
    return s;
  }

  static String bar(TestInteger i, String s, String t) {
    return eggs(i) == 0 ? s : t;
  }

  static void consumeBoth(BiConsumer<TestInteger, String> bc) {
    bc.accept(null, null);
  }

  void test() {
    Optional.of(new TestInteger()).map(testInteger -> testInteger.foo());

    // fix@qf_supertype2 {{Replace with "TestObject::foo"}}

    Optional.of(new TestInteger()).map(testInteger -> TestNumber.foo(testInteger));
    Optional.of(new TestInteger()).map(testInteger -> testInteger.spam());
    Optional.of(new TestInteger()).map(testInteger -> (foo().length() % 23 == 0 ? testInteger : (TestObject) null).spam(testInteger));
    Optional.of(new TestInteger()).map(testInteger -> testInteger.eggs());
    consumeBoth((testInteger, s) -> testInteger.bar(s));

    // fix@qf_2args {{Replace with "TestInteger::bar"}}

    consumeBoth((testInteger, s) -> testInteger.bar("test"));
  }
}

class UnambiguousDueToParameterType {
  static int foo(String s) {
    return 1;
  }

  int foo() {
    return 2;
  }

  void test() {
    Optional.of(this).map(x -> x.foo());
  }
}
