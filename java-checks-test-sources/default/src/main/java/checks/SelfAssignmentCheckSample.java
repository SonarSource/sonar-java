package checks;

class SelfAssignmentCheckSample {
  static int staticField = 0;
  
  static {
    staticField = staticField;
  }
  
  int a, c = 0;
  int[] b = {0};

  int m = a = a;


  int x = a = a = a;


  int s = getS();

  int getS() {
    return 0;
  }

  void method() {
    a = a;

    this.a = this.a;
    this.a = a;

    b[0] = b[0];
    a = c = c;
    b[fun()] = b[fun()];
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
      SelfAssignmentCheckSampleB.b = b;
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
    a = a;

    // fix@qf1 {{Disambiguate this self-assignment}}

  }
}

class SelfAssignmentCheckD {

  String a;
  String b;
  String c;

  public SelfAssignmentCheckD(String a, String b, String d) {
    a = a;

    // fix@qf2 {{Disambiguate this self-assignment}}


    c = c;

    // fix@qf3 {{Remove this useless self-assignment}}


    this.c = c;

    // fix@qf4 {{Remove this useless self-assignment}}


    d = d;

    // fix@qf5 {{Remove this useless self-assignment}}


    this.a = getA();

    this.b = b;
    this.c = b;
  }

  String getA() {
    return "";
  }
}

interface SelfAssignmentCheckE {

  int c = 3;
  int a = c;
  default void method() {
    int b = 3;
    int m = b;
    b = b;
  }

  default void method1(int b) {
    int a;
    b = b;
    a = b;
  }
}

record SelfAssignmentCheckSampleRecord(int x) {
  void method(int a) {
    a = a;
  }
}


enum SelfAssignmentCheckSampleEnum {
  A, B;
  void method(int a) {
    a = a;
  }
}
