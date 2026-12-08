package checks;

class NPEThrowCheckSample {
  void foo() throws NullPointerException {

  }
  void bar() {
    throw new
    NullPointerException
    ();
  }
  void baz() {
    throw new java.lang.NullPointerException();

  }
  void withMessage(Object o) {
    throw new NullPointerException("o must not be null");
  }
  void withComputedMessage(String name) {
    throw new java.lang.NullPointerException(name + " must not be null");
  }
  void qix() throws IllegalArgumentException {
    throw new IllegalArgumentException();
  }
}
