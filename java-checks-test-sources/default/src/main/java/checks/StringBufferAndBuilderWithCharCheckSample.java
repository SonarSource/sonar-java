package checks;

class StringBufferAndBuilderWithCharCheckSample {

  public void f() {
    StringBuffer foo = new java.lang.StringBuffer('x');

    StringBuilder foo2 = new StringBuilder('x');

    StringBuffer foo3 = new StringBuffer("x");            // OK
    StringBuilder foo4 = new StringBuilder("x");          // OK
  }
}
