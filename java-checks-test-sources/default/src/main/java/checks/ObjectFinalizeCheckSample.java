package checks;

class ObjectFinalizeCheckSample {

  public static class Foo {
    int[] finalize;

    @Override
    protected void finalize() throws Throwable {
      super.finalize();
    }

    void finalize(int i) {}
  }

  Object x;

  void foo() throws Throwable {
    Foo foo = new Foo();
    foo.finalize();

    x = foo.finalize[0];
    foo.finalize(0);
    foo.toString();
    x = foo.finalize;
    super.finalize();
    this.finalize();
    finalize();
  }

  public int bar() {
    return 0;
  }
}
