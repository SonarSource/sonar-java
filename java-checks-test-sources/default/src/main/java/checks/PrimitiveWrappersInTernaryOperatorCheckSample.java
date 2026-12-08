package checks;

class PrimitiveWrappersInTernaryOperatorCheckSample {
  void foo() {
    long l = 123456789123456789L;
    Integer i1 = 123456789;
    int i2 = 123456789;
    Float f1 = 1.0f;
    Object o1 = new Object();
    A a2 = new A();
    Number n = true ? i1 : f1;

    o1 = true ? o1 : a2;
    o1 = true ? f1 : a2;
    n = true ? (Number) i1 : f1;
    l = true ? i2 : l;
    float f2 = 0.2f;
    l = (long) (true ? i2 : f2);
    n = true ? Long.valueOf(i1) : (Long) l;
  }

  private static class A { }
}
