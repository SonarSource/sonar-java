package checks;

import java.io.IOException;

class ArrayForVarArgCheckSampleBar {}
class ArrayForVarArgCheckSampleFoo extends ArrayForVarArgCheckSampleBar {}
class ArrayForVarArgCheckSample {
  ArrayForVarArgCheckSampleFoo foo = new ArrayForVarArgCheckSampleFoo();

  ArrayForVarArgCheckSample(String ... params) { }
  <X> ArrayForVarArgCheckSample(int i, X ... xs) { }
  public void callTheThing(String s) throws IOException {
    doTrickyThing(new String[][]{new String[]{"hello", "world"}}); // Noncompliant {{Remove this array creation and simply pass the elements.}}
    doTrickyThing(new String[]{"hello", "world"});  // Compliant

    doTrickyThing(new ArrayForVarArgCheckSampleFoo[][]{new ArrayForVarArgCheckSampleFoo[]{foo, foo}}); // Noncompliant {{Remove this array creation and simply pass the elements.}}
    doTrickyThing(new ArrayForVarArgCheckSampleFoo[]{foo, foo});  // Compliant

    doTheThing(new String[] { "s1", "s2"}); // Noncompliant {{Remove this array creation and simply pass the elements.}}
//             ^^^^^^^^^^^^^^^^^^^^^^^^^^
    doTheThing(new String[12]);
    doTheThing(new String[0]); // Noncompliant {{Remove this array creation.}}
    doTheThing(new String[] {}); // Noncompliant {{Remove this array creation.}}
    doTheThing("s1", "s2");
    doTheThing("s1");
    doTheThing2(new ArrayForVarArgCheckSampleFoo[] {foo, foo}); // Noncompliant {{Remove this array creation and simply pass the elements.}}
    doTheThing2(new ArrayForVarArgCheckSampleFoo[12]);
    doTheThing2(new ArrayForVarArgCheckSampleFoo[0]); // Noncompliant {{Remove this array creation.}}
    doTheThing2(new ArrayForVarArgCheckSampleFoo(), new ArrayForVarArgCheckSampleBar());
    callTheThing("");
    new ArrayForVarArgCheckSample();
    new ArrayForVarArgCheckSample(new String[0]); // Noncompliant {{Remove this array creation.}}
    new ArrayForVarArgCheckSample(new String[1 - 1]);
    new ArrayForVarArgCheckSample(new String[12]);
    new ArrayForVarArgCheckSample(new String[] { "s1", "s2"}); // Noncompliant {{Remove this array creation and simply pass the elements.}}

    java.util.List<String> items = java.util.Arrays.asList(new String[]{"hello", "world"}); // Noncompliant {{Remove this array creation and simply pass the elements.}}
    foo(new String[]{"hello", "world"}); // Noncompliant {{Remove this array creation and simply pass the elements.}}

    new ArrayForVarArgCheckSample(14, new String[]{"hello", "world"}); // Noncompliant {{Remove this array creation and simply pass the elements.}}

    arrayThenVarargs(new int[0]); // Compliant, not the varargs argument
    arrayThenVarargs(new int[]{1,2,3});
    arrayThenVarargs(new int[]{1,2,3}, "s1", "s2");
    arrayThenVarargs(new int[]{1,2,3}, new String[]{"hello", "world"}); // Noncompliant
    arrayThenVarargs(new int[]{1,2,3}, new String[0]); // Noncompliant

    java.nio.file.Files.write(java.nio.file.Paths.get("myPath"), new byte[0]); // Compliant, byte array is not a varargs
    java.nio.file.Files.write(java.nio.file.Paths.get("myPath"), new byte[] {' ', 'A', 'B', 'C'}); // Compliant, byte array is not a varargs


    ambiguous(new String[] {}); // Noncompliant {{Disambiguate this call by either casting as "Object" or "Object[]".}}
    ambiguous(new String[0]); // Noncompliant {{Disambiguate this call by either casting as "Object" or "Object[]".}}
    ambiguous(new String[12]); // Noncompliant {{Disambiguate this call by either casting as "Object" or "Object[]".}}
    ambiguous(new String[] {"A", "B"}); // Noncompliant {{Disambiguate this call by either casting as "Object" or "Object[]".}}
  }

  public void doTrickyThing(String[]... args) {
  }
  public void doTrickyThing(ArrayForVarArgCheckSampleBar[]... args) {
  }
  public void doTheThing (String ... args) {
  }
  public void doTheThing2 (ArrayForVarArgCheckSampleBar... args) {
  }
  public void arrayThenVarargs (int[] array, String... args) {
  }

  public static <T> void foo(T... ts) {
    return;
  }

  public void ambiguous(Object...obj) {
    return;
  }
}

class Overload{
  Overload(int i) {
    this(i, new String[0]);
  }
  Overload(int i, String ... params) {
  }

  void useFun() {
    fun(12, new String[0]); // Noncompliant
  }


  void fun(int i) {
    fun(i, new String[0]);
  }
  void fun(int i, String ... params) {
  }
}

class ParametrizedType<U> {
  public <T> ParametrizedType(U u, T ... t) { }

  static void foo(Object o) {
    new ParametrizedType<>(o, new String[] {"hello", "world"}); // Noncompliant {{Remove this array creation and simply pass the elements.}}
  }
}

class AmbiguousVarargsOverloads {
  AmbiguousVarargsOverloads(String... values) {}
  AmbiguousVarargsOverloads(String first, String... rest) {}

  static void m(String... values) {}
  static void m(String first, String... rest) {}

  static void n(String... values) {}
  static void n(int first, String... rest) {}

  void test() {
    new AmbiguousVarargsOverloads(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
    m(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
    n(new String[] {"a", "b"}); // Noncompliant {{Remove this array creation and simply pass the elements.}}
  }
}

class AmbiguousInheritedVarargs {
  static class Parent {
    static void m(String first, String... rest) {}
    static void p(long first, long... rest) {}
    static void q(Integer first, Integer... rest) {}
  }

  static class Child extends Parent {
    static void m(String... values) {}
    static void p(int... values) {}
    static void q(int... values) {}

    void test() {
      m(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous with the inherited overload
      p(new int[] {1, 2}); // Noncompliant
      q(new int[] {1, 2}); // Compliant, int boxes to Integer
    }
  }

  static class Unrelated {
    static void r(String first, String... rest) {}
    static void s(int... values) {}
    static void s(String first, String... rest) {}
  }

  static void r(String... values) {}

  void test() {
    r(new String[] {"a", "b"}); // Noncompliant
    Unrelated.s(new int[] {1, 2}); // Noncompliant
  }
}

class MostSpecificVarargs {
  static class Parent {
    void o(String... values) {}
  }

  static class Child extends Parent {
    @Override
    void o(String... values) {}
  }

  static void a(String... values) {}
  static void a(Object... values) {}

  void test() {
    a(new String[] {"a", "b"}); // Noncompliant
    new Child().o(new String[] {"a", "b"}); // Noncompliant
  }
}

class SpreadArgumentsConversions {
  static void m(String... values) {}
  static void m(String first, String... rest) {}

  static void u(int... values) {}
  static void u(Integer first, Integer... rest) {}

  static void w(Integer... values) {}
  static void w(int first, int... rest) {}

  static void x(Integer... values) {}
  static void x(long first, long... rest) {}

  static void y(String... values) {}
  static void y(Integer first, String... rest) {}

  void test() {
    m(new String[] {"a"}); // Compliant, unpacking would be ambiguous
    m(new String[] {}); // Noncompliant
    m(new String[0]); // Noncompliant
    u(new int[] {1, 2}); // Compliant, int boxes to Integer
    w(new Integer[] {1, 2}); // Compliant, Integer unboxes to int
    x(new Integer[] {1, 2}); // Compliant, Integer unboxes then widens to long
    y(new String[] {null, "b"}); // Compliant, null matches Integer
    y(new String[] {"a", null}); // Noncompliant
  }
}

class SpreadAmbiguityInHierarchy {
  static class Parent {
    void m(String... values) {}
    void o(String... values) {}
  }

  static class Child extends Parent {
    void m(String first, String... rest) {}

    @Override
    void o(String... values) {}

    void test() {
      m(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
      this.m(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
      super.m(new String[] {"a", "b"}); // Noncompliant
      o(new String[] {"a", "b"}); // Noncompliant
    }
  }

  interface WithDefault {
    default void n(String first, String... rest) {}
  }

  static abstract class Implementation implements WithDefault {
    void n(String... values) {}
  }

  static abstract class SubImplementation extends Implementation {
    void p(String... values) {}
    void p(String first, String... rest) {}
  }

  static class Overriding extends SubImplementation {
    @Override
    void p(String first, String... rest) {}
  }

  void test(Child child, Parent parent, Implementation implementation, Overriding overriding) {
    child.m(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
    parent.m(new String[] {"a", "b"}); // Noncompliant
    ((Parent) child).m(new String[] {"a", "b"}); // Noncompliant
    implementation.n(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
    overriding.p(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
  }
}

class SpreadSelectsAnotherOverload {
  static void b(CharSequence... values) {}
  static void b(String... values) {}

  void test() {
    b(new CharSequence[] {"a", "b"}); // Compliant, unpacking would call the String overload
    b(new String[] {"a", "b"}); // Noncompliant
  }
}

class SpreadWithPrivateOverloads {
  static class Parent {
    private static void p(String first, String... rest) {}
    static void p(String... values) {}
  }

  static class Child extends Parent {
    void test() {
      p(new String[] {"a", "b"}); // Noncompliant
    }
  }

  void test() {
    Parent.p(new String[] {"a", "b"}); // Compliant, the private overload is accessible and unpacking would be ambiguous
  }
}

class SpreadFromNestedClass {
  static void o(String... values) {}
  static void o(String first, String... rest) {}

  static class Nested {
    void test() {
      o(new String[] {"a", "b"}); // Compliant, unpacking would be ambiguous
    }
  }
}
