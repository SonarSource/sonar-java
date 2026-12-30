package checks;

class SelfAssignmentCheckSample {
  static int staticField = 0;
  
  static {
    staticField = staticField; // Noncompliant
  }
  
  int a, c = 0;
  volatile int volatileField = 0;
  int[] b = {0};

  int m = a = a; // Noncompliant [[quickfixes=!]]
//          ^

  int x = a = a = a; // Noncompliant [[quickfixes=!]]
//              ^

  int s = getS(); // Compliant

  int getS() {
    return 0;
  }

  void method() {
    a = a; // Noncompliant {{Remove or correct this useless self-assignment.}}
//    ^
    this.a = this.a; // Noncompliant
    this.a = a; // Noncompliant {{Remove or correct this useless self-assignment.}}
//         ^
    this.volatileField = volatileField; // Compliant
    b[0] = b[0]; // Noncompliant
    a = c = c; // Noncompliant
    b[fun()] = b[fun()]; // Noncompliant
  }

  void method2(SelfAssignmentCheckSample c, int a) {
    this.a = c.a;
    this.a = a;
  }

  int fun() {
    return 0;
  }
}

class SelfAssignmentCheckSampleB {
  static int b;
  int foo;

  class SelfAssignmentCheckSampleC {
    void fun() {
      SelfAssignmentCheckSampleB.b = b; // Noncompliant
    }
  }

  void setFoo(int foo) {
    this.foo = foo;
  }

  SelfAssignmentCheckSampleB(SelfAssignmentCheckSampleB bInstance) {
    foo = bInstance.foo;
  }
}

class SelfAssignmentCheckC {

  String a;

  public SelfAssignmentCheckC(String a) {
    a = a; // Noncompliant {{Remove or correct this useless self-assignment.}} [[quickfixes=qf1]]
//    ^
    // fix@qf1 {{Disambiguate this self-assignment}}
    // edit@qf1 [[sc=5;ec=5]] {{this.}}
  }
}

class SelfAssignmentCheckD {

  String a;
  String b;
  String c;

  public SelfAssignmentCheckD(String a, String b, String d) {
    a = a; // Noncompliant {{Remove or correct this useless self-assignment.}} [[quickfixes=qf2]]
//    ^
    // fix@qf2 {{Disambiguate this self-assignment}}
    // edit@qf2 [[sc=5;ec=5]] {{this.}}

    c = c; // Noncompliant {{Remove or correct this useless self-assignment.}} [[quickfixes=qf3]]
//    ^
    // fix@qf3 {{Remove this useless self-assignment}}
    // edit@qf3 [[sc=5;ec=11]] {{}}

    this.c = c; // Noncompliant {{Remove or correct this useless self-assignment.}} [[quickfixes=qf4]]
//         ^
    // fix@qf4 {{Remove this useless self-assignment}}
    // edit@qf4 [[sc=5;ec=16]] {{}}

    d = d; // Noncompliant {{Remove or correct this useless self-assignment.}} [[quickfixes=qf5]]
//    ^
    // fix@qf5 {{Remove this useless self-assignment}}
    // edit@qf5 [[sc=5;ec=11]] {{}}

    this.a = getA(); // Compliant

    this.b = b; // Compliant
    this.c = b; // Compliant
  }

  String getA() {
    return "";
  }
}

interface SelfAssignmentCheckE {

  int c = 3;
  int a = c; // Compliant
  default void method() {
    int b = 3;
    int m = b; // Compliant
    b = b; // Noncompliant
  }

  default void method1(int b) {
    int a;
    b = b; // Noncompliant
    a = b; // Compliant
  }
}

record SelfAssignmentCheckSampleRecord(int x) {
  void method(int a) {
    a = a; // Noncompliant
  }
}


enum SelfAssignmentCheckSampleEnum {
  A, B;
  void method(int a) {
    a = a; // Noncompliant
  }
}

class SelfAssignmentSemanticCases {
  static int staticField;
  volatile int volatileField;
  int field;

  class SubInner extends SelfAssignmentSemanticCases {
    void copyToOuter() {
      SelfAssignmentSemanticCases.this.field = field; // Compliant
    }
  }

  void cases(SelfAssignmentSemanticCases other, int[] arr) {
    SelfAssignmentSemanticCases.staticField = staticField; // Noncompliant
    checks.SelfAssignmentSemanticCases.staticField = staticField; // Noncompliant
    this.volatileField = volatileField; // Compliant
    other.field = field; // Compliant
    other().field = field; // Compliant
    arr[0] = field; // Compliant
    int chained = this.field = field; // Compliant
    this.field = other.field; // Compliant
  }

  int returnParenthesized() {
    return (this.field = field); // Noncompliant [[quickfixes=!]]
//                     ^
  }

  SelfAssignmentSemanticCases other() {
    return this;
  }
}
