class A {

  Object o;

  private void f() {
    System.gc();

    foo.gc();
    System.exit(0);
    o = System.gc;
    o = System.gc[0];
    Runtime.getRuntime().gc();
    Runtime.getFoo().gc();
    Runtime.getRuntime(foo).gc();
    Foo.getRuntime().gc();
    foo().getRuntime().gc();
    foo().gc();
    (foo()).gc();
  }
}
