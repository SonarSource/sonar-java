package checks;

import java.util.Objects;

class ObjectsEqualsCheckNoSemanticSample {
  Object a;
  Object b;
  Object c;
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
  }

  void testWrongFalseBranch() {
    if (a != null ? a.equals(b) : b != null) {
      //
    }
    if (a != null ? a.equals(b) : true) {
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
  }

  void testParenthesizedExpressions() {
    if ((a != null) ? a.equals(b) : b == null) {

      //
    }
    if (a != null ? (a.equals(b)) : (b == null)) {

      //
    }
  }

  void testQualifiedIdentifiers() {
    if (this.a != null ? this.a.equals(b) : b == null) {

      //
    }
  }

  void testFieldAccess() {
    MyClass obj = new MyClass();
    if (obj.field != null ? obj.field.equals(other) : other == null) {

      //
    }
  }

  void testStaticFieldAccess() {
    if (MyClass.staticField != null ? MyClass.staticField.equals(other) : other == null) {

      //
    }
  }

  void testNestedTernary() {
    if (a != null ? (b != null ? b.equals(c) : c == null) : c == null) {

      //
    }
  }

  void testNullOnLeftSide() {
    if (null != a ? a.equals(b) : b == null) {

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

  void testImplicitThisEquals() {
    if (this != null ? equals(b) : b == null) {
      //
    }
  }

  Object getA() { return a; }

  static class MyClass {
    Object field;
    static Object staticField;
  }
}
