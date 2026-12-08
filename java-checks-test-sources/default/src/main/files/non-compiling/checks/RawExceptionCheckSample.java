package checks;

class RawExceptionCheckSample {
  void foo() throws Exception {
    doSomething();
  }

  void bar() throws Exception {
    doSomethingElse();
  }

  void qix() throws Exception {
    unknown();
  }

  void doSomething() { return null; }
  void doSomethingElse() throws Exception { return null; }
}
