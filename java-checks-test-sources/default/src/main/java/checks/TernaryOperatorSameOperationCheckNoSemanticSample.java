package checks;

import java.util.function.Function;

class TernaryOperatorSameOperationCheckNoSemanticSample {

  boolean condition;
  boolean other;
  TernaryOperatorSameOperationCheckNoSemanticSample obj;
  TernaryOperatorSameOperationCheckNoSemanticSample obj2;

  void testMethodInvocations() {
    String a = "a";
    String b = "b";
    String x = "x";
    String y = "y";

    // Method invocations - Noncompliant
    String m1 = condition ? foo(a) : foo(b);

    String m2 = condition ? this.foo(a) : this.foo(b);
    String m3 = condition ? obj.foo(a) : obj.foo(b);

    // Method invocations with multiple args where some differ - Noncompliant
    String m5 = condition ? foo(a, x) : foo(b, x);

    // Method invocations with multiple args where all differ - Compliant
    String m6 = condition ? foo(a, x) : foo(b, y);

    // Method invocations - Compliant (different operations or same arguments)
    String c1 = condition ? foo(a) : bar(b);
    String c2 = condition ? foo(a) : foo(a);
    String c3 = condition ? foo(a) : foo(a, b);
  }

  void testNewClass() {
    String a = "a";
    String b = "b";

    // New class - Noncompliant
    Object n1 = condition ? new Foo(a) : new Foo(b);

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

  void testNewClassWithClassBody() {
    String a = "a";
    String b = "b";

    // Anonymous class body - Compliant even without semantics
    Object ac1 = condition ? new Foo(a) { } : new Foo(b) { };
    Object ac2 = condition ? new Foo(a) { } : new Foo(b);
  }

  // Private methods used in ternary
  private String foo(String s) { return s; }
  private String foo(String s, String t) { return s + t; }
  private String bar(String s) { return s; }
  private String noArg() { return ""; }

  private static class Foo {
    Foo(String s) {}
    Foo(String s, String t) {}
  }

  private static class Bar {
    Bar(String s) {}
  }

}
