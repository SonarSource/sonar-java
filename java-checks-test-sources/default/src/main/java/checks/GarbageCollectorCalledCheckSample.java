package checks;

class GarbageCollectorCalledCheckSample {

  Object o;
  Foo foo;

  class Foo {
    void gc() {}
    void runFinalization() {}

    Runtime getRuntime() {
      return Runtime.getRuntime();
    }
  }

  private Runtime foo() {
    return Runtime.getRuntime();
  }

  private void f() {
    System.gc();

    System.runFinalization();

    foo.gc();
    System.exit(0);
    Runtime.getRuntime().gc();
    Runtime.getRuntime().runFinalization();
    foo.getRuntime().gc();
    foo.getRuntime().runFinalization();
    foo().gc();
    foo().runFinalization();
    (foo()).gc();
    (foo()).runFinalization();
  }
}
