package checks;

import java.util.function.Function;

class TernaryOperatorSameOperationCheckSample {

  boolean condition;
  boolean other;
  TernaryOperatorSameOperationCheckSample obj;
  TernaryOperatorSameOperationCheckSample obj2;

  void testMethodInvocations() {
    String a = "a";
    String b = "b";
    String x = "x";
    String y = "y";
    String z = "z";

    // Method invocations - Noncompliant
    String m1 = condition ? foo(a) : foo(b);

    String m2 = condition ? this.foo(a) : this.foo(b);
    String m3 = condition ? obj.foo(a) : obj.foo(b);
    String m4 = condition ? StaticClass.foo(a) : StaticClass.foo(b);

    // Method invocations with multiple args where some differ - Noncompliant
    String m5 = condition ? foo(a, x) : foo(b, x);

    // Method invocations with multiple args where all differ - Compliant
    String m6 = condition ? foo(a, x) : foo(b, y);

    // Method invocations - Compliant (different operations or same arguments)
    String c1 = condition ? foo(a) : bar(b);
    String c2 = condition ? foo(a) : foo(a);
    String c3 = condition ? foo(a) : foo(a, b);
  }

  void testMethodInvocationsEdgeCases() {
    String a = "a";
    String b = "b";

    // No-arg methods - Compliant (no arguments to differ)
    String e1 = condition ? noArg() : noArg();

    // Different receivers - Compliant
    String e2 = condition ? obj.foo(a) : obj2.foo(b);

    // Different kinds in true/false - Compliant
    Object e3 = condition ? foo(a) : new Foo(b);
    Object e4 = condition ? a : b;

    // String literal - Compliant
    String e5 = condition ? "hello" : "world";

    // Numeric literal - Compliant
    int e6 = condition ? 1 : 2;
  }

  void testNewClass() {
    String a = "a";
    String b = "b";

    // New class - Noncompliant
    Object n1 = condition ? new Foo(a) : new Foo(b);

    // New class with multiple args where some differ - Noncompliant
    Object n2 = condition ? new Foo(a, b) : new Foo(b, b);

    // New class with multiple args where all differ - Compliant
    Object n3 = condition ? new Foo(a, a) : new Foo(b, b);

    // New class - Compliant
    Object c4 = condition ? new Foo(a) : new Bar(b);
    Object c5 = condition ? new Foo(a) : new Foo(a);
    Object c6 = condition ? new Foo(a) : new Foo(a, b);
  }

  void testArrayAccess() {
    String[] arr = new String[10];
    String[] otherArr = new String[10];
    int i = 0;
    int j = 1;

    // Array access - Noncompliant
    String a1 = condition ? arr[i] : arr[j];

    // Array access - Compliant
    String c7 = condition ? arr[i] : arr[i];
    String c8 = condition ? arr[i] : otherArr[j];
  }

  void testNestedTernary() {
    String x = "x";
    String y = "y";
    String z = "z";

    // Nested ternary - Noncompliant (outer ternary has same operation after parentheses skip)
    String n3 = condition ? (other ? foo(x) : foo(y)) : foo(z);

    // Nested ternary - Compliant (inner ternary is not same operation)
    String c9 = condition ? (other ? foo(x) : bar(x)) : foo(z);
  }

  void testMemberSelectEdgeCases() {
    String a = "a";
    String b = "b";

    // Same receiver, different method names - Compliant
    String ms1 = condition ? obj.foo(a) : obj.bar(b);

    // Method invocation vs member select method invocation - Compliant
    String ms2 = condition ? foo(a) : obj.foo(b);
  }

  void testOther() {
    String a = "a";
    String b = "b";

    // Method reference - Compliant
    Function<String, String> f1 = condition ? this::foo : this::method;

    // Multiple different operations - Compliant
    String c10 = condition ? foo(a) : bar(b);
    Object c11 = condition ? new Foo(a) : new Bar(b);

    // Array access vs method invocation - Compliant
    String[] arr = {a, b};
    Object o1 = condition ? arr[0] : foo(b);

    // New class vs array access - Compliant
    Object o2 = condition ? new Foo(a) : arr[0];
  }

  void testOverloadedMethods() {
    // Overloaded methods with different parameter types - Compliant (different method symbols)
    Object ov1 = condition ? overloaded(1) : overloaded("x");
    Object ov2 = condition ? this.overloaded(1) : this.overloaded("x");

    // Same overload, different arguments - Noncompliant
    Object ov3 = condition ? overloaded(1) : overloaded(2);
    Object ov4 = condition ? overloaded("a") : overloaded("b");
  }

  void testOverloadedConstructors() {
    // Overloaded constructors with different parameter types - Compliant (different constructor symbols)
    Object oc1 = condition ? new OverloadedCtor(1) : new OverloadedCtor("x");
  }

  void testNewClassWithClassBody() {
    String a = "a";
    String b = "b";

    // Anonymous class body - Compliant (class bodies make each instantiation unique)
    Object ac1 = condition ? new Foo(a) { } : new Foo(b) { };
    Object ac2 = condition ? new Foo(a) { } : new Foo(b);
  }

  void testQualifiedInstantiations() {
    String a = "a";
    String b = "b";

    // Qualified instantiation with same enclosing expression - Noncompliant
    Object qi1 = condition ? obj.new Inner(a) : obj.new Inner(b);

    // Qualified instantiation with different enclosing expression - Compliant
    Object qi2 = condition ? obj.new Inner(a) : obj2.new Inner(b);

    // Mixed: unqualified vs qualified - Compliant
    Object qi3 = condition ? new Inner(a) : obj.new Inner(b);
  }

  void testNonIdentifierReceiver() {
    String a = "a";
    String b = "b";

    // Non-identifier receiver (method call as receiver) - Noncompliant
    Object nir1 = condition ? getObj().foo(a) : getObj().foo(b);
  }

  void testComplexArguments(String value, StringBuilder buffer, int index) {
    String c12 = condition ? foo(value.substring(1)) : foo(value);
    String c13 = condition ? foo(value.substring(1)) : foo(value.substring(2));
    Object c14 = condition ? new Thread(() -> {}) : new Thread(this::run);
    Object c15 = condition ? new Foo((String) obj.toString()) : new Foo(value);
    Object c16 = condition ? new Foo(value + "x") : new Foo(value);
    String c17 = condition ? foo(new String("a")) : foo(value);
    String[] arr = {value};
    String c18 = condition ? arr[index + 1] : arr[index];

    String s1 = condition ? foo("abc") : foo("def");
    String s2 = condition ? foo(this.field) : foo(value);
    String s3 = condition ? foo(obj.field) : foo(obj2.field);
    String s4 = condition ? foo((value)) : foo(field);
    Object s5 = condition ? overloaded(-1) : overloaded(index);
    String s6 = condition ? arr[0] : arr[index];
  }

  void testDifferentArgumentTypes(int primitive, Integer boxed, long longValue, Object object, String string) {
    Object t1 = condition ? takesLong(primitive) : takesLong(longValue);
    Object t2 = condition ? takesObject(boxed) : takesObject(primitive);
    Object t3 = condition ? takesObject(string) : takesObject(object);
    Object t4 = condition ? foo(string) : foo(null);
    Object t5 = condition ? takesLong(longValue) : takesLong(1L);
  }

  // Private methods used in ternary
  String field;
  private void run() { }
  private Object takesLong(long l) { return l; }
  private Object takesObject(Object o) { return o; }
  private String foo(String s) { return s; }
  private String foo(String s, String t) { return s + t; }
  private String bar(String s) { return s; }
  private String method(String s) { return s; }
  private String noArg() { return ""; }
  private Object overloaded(int i) { return i; }
  private Object overloaded(String s) { return s; }
  private TernaryOperatorSameOperationCheckSample getObj() { return this; }

  private static class StaticClass {
    static String foo(String s) { return s; }
  }

  private static class Foo {
    Foo(String s) {}
    Foo(String s, String t) {}
  }

  private static class Bar {
    Bar(String s) {}
  }

  private static class OverloadedCtor {
    OverloadedCtor(int i) {}
    OverloadedCtor(String s) {}
  }

  class Inner {
    Inner(String s) {}
  }

}
