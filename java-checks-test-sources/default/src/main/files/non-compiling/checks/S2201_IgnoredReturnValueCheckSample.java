package org.foo;

class A {
  void foo() {
    unknownTypeMethod();
    unresolvedMethod();
    fluentMethod("");
    bar();

    Integer.valueOf("1").byteValue();
  }

  UnknownType bar();
}
