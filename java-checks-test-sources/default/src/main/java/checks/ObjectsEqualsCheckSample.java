package checks;

import java.util.Objects;

class ObjectsEqualsCheckSample {
  Object a;
  Object b;
  Object c;
  Object d;
  Object other;

  void testBasicPatterns() {
    if (a != null ? a.equals(b) : b == null) {
      //
    }
    if (a != null ? a.equals(b) : null == b) {
      //
    }
    Object result = a != null ? a.equals(b) : b == null;
    boolean flag = a != null ? a.equals(b) : b == null;

    if (Objects.equals(a, b)) {
      //
    }
    if (a.equals(b)) {
      //
    }
    if (a == b) {
      //
    }
  }

  void testReversedConditions() {
    if (null == a ? b == null : a.equals(b)) {
      //
    }
    if (b == null ? a == null : b.equals(a)) {
      //
    }
  }

  void testWrongFalseBranch() {
    if (a != null ? a.equals(b) : b != null) {
      //
    }
    if (a != null ? a.equals(b) : true) {
      //
    }
    if (a != null ? a.equals(b) : false) {
      //
    }
  }

  void testDifferentVariables() {
    if (a != null ? a.equals(b) : c == null) {
      //
    }
    if (a != null ? a.equals(b) : a == null) {
      //
    }
  }

  void testWrongReceiver() {
    if (a != null ? b.equals(a) : a == null) {
      //
    }
    if (b != null ? a.equals(b) : b == null) {
      //
    }
  }

  void testParenthesizedExpressions() {
    if ((a != null) ? a.equals(b) : b == null) {
      //
    }
    if (a != null ? (a.equals(b)) : (b == null)) {
      //
    }
    if ((a != null) ? (a.equals(b)) : (b == null)) {
      //
    }
  }

  void testQualifiedIdentifiers() {
    if (this.a != null ? this.a.equals(b) : b == null) {
      //
    }
    if (this.a != null ? this.a.equals(this.b) : this.b == null) {
      //
    }
  }

  void testFieldAccess() {
    MyClass obj = new MyClass();
    if (obj.field != null ? obj.field.equals(other) : other == null) {
      //
    }
    if (obj.field != null ? obj.field.equals(obj.other) : obj.other == null) {
      //
    }
  }

  void testStaticFieldAccess() {
    if (MyClass.staticField != null ? MyClass.staticField.equals(other) : other == null) {
      //
    }
    if (MyClass.staticField != null ? MyClass.staticField.equals(MyClass.staticOther) : MyClass.staticOther == null) {
      //
    }
  }

  void testNestedTernary() {
    if (a != null ? (b != null ? b.equals(c) : c == null) : c == null) {
      //
    }
    if (a != null ? a.equals(b) : (c != null ? c.equals(d) : d == null)) {
      //
    }
  }

  void testMultipleEqualsCalls() {
    // Method calls are not matched (accepted false negative)
    if (getA() != null ? getA().equals(getB()) : getB() == null) {
      //
    }
  }

  void testEqualsWithDifferentArgs() {
    if (a != null ? a.equals(b) : b == null) {
      //
    }
    // Accepted false negative: complex expression with && changes AST structure
    if (a != null ? a.equals(b) : b == null && c != null ? c.equals(d) : d == null) {
      //
    }
  }

  void testNullOnLeftSide() {
    if (null != a ? a.equals(b) : b == null) {
      //
    }
  }

  void testWithMethodChaining() {
    if (a != null ? a.toString().equals(b.toString()) : b == null) {
      //
    }
  }

  void testOverloadedEquals() {
    TypedClass ta = new TypedClass();
    TypedClass tb = new TypedClass();
    if (ta != null ? ta.equals(tb) : tb == null) {
      //
    }
  }

  void testNonEqualsMethod() {
    String s = "hello";
    if (s != null ? s.contains("x") : b == null) {
      //
    }
  }

  void testReceiverIsMethodInvocation() {
    if (a != null ? getA().equals(b) : b == null) {
      //
    }
  }

  void testFalseBranchEqualToNonNull() {
    if (a != null ? a.equals(b) : b == c) {
      //
    }
  }

  void testEqualsWithMultipleArgs() {
    MultiArgEquals ma = new MultiArgEquals();
    if (ma != null ? ma.equals(a, b) : b == null) {
      //
    }
  }

  void testImplicitThisEquals() {
    if (this != null ? equals(b) : b == null) {
      //
    }
  }

  void testCompliantVariations() {
    if (a != null && a.equals(b)) {
      //
    }
    if (a == null || !a.equals(b)) {
      //
    }
    if (a != null ? b.equals(a) : a == null) {
      //
    }
  }

  static class MyClass {
    Object field;
    Object other;
    static Object staticField;
    static Object staticOther;
  }

  static class TypedClass {
    boolean equals(TypedClass other) {
      return true;
    }
  }

  static class MultiArgEquals {
    boolean equals(Object a, Object b) {
      return true;
    }
  }

  Object getA() { return a; }
  Object getB() { return b; }
}
