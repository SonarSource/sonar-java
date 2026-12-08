package checks;

import java.io.IOException;

class InstanceofUsedOnExceptionCheckSample {
  private void withEalseIf() {
    try {
    } catch (Exception e) {
      if (e instanceof IOException) {

      } else if (e instanceof IllegalArgumentException) {

      }
    }

    try {
    } catch (Exception e) {
      if (e instanceof IOException) {

      } else if (e instanceof IllegalArgumentException && anotherCondition()) {

      }
    }
  }

  private void f(MyException foo) {
    try {
    } catch (Exception e) {
      if (e instanceof IOException) {}

    }
    try {
    } catch (Exception e) {
      if (e instanceof MyInterface) {}
    }
    try {
    } catch (Exception e) {
      if (foo instanceof IOException) {}
    }
    try {
    } catch (Exception e) {
      if (foo instanceof e) {}
    }
    try {
    } catch (Exception e) {
      if (foo.foo instanceof IOException) {}
    }
    try {
    } catch (Exception e) {
      if (e
        instanceof IOException) {}
    }
    Object e = 0;
    if (e instanceof Integer) {}
  }

  private void withMoreCode() {
    try {
    } catch (Exception e) {
      if (e instanceof IOException) { }
      doSomething();
    }

    try {
    } catch (Exception e) {
      doSomething();
      if (e instanceof IOException) { }
    }

    try {
    } catch (Exception e) {
      doSomething();
      if (e instanceof IOException) { }
      doSomethingElse();
    }
  }

  private void withoutTrivialInstanceOf() {
    try {
    } catch (Exception e) {
      if (e instanceof IOException) {
        doSomething();
      }
      if (e instanceof IllegalArgumentException && anotherCondition()) {
        doSomethingElse();
      }
    }

    try {
    } catch (Exception e) {
      if (e instanceof IOException) {
        doSomething();
      } else {
        doSomethingElse();
      }
    }

    try {
    } catch (Exception e) {
      if (anotherCondition()) {
        doSomething();
        if (e instanceof IOException) {
          doSomethingElse();
        }
      }
    }

    try {
    } catch (Exception e) {
      if (anotherCondition()) {
        doSomething();
      }
      if (e instanceof IllegalArgumentException) {
        doSomethingElse();
      }
    }
  }

  private void withElseIf() {
    try {
    } catch (Exception e) {
      if (e instanceof IOException) {
        doSomething();
      } else if (e instanceof IllegalArgumentException) {
        doSomethingElse();
      }
    }

    try {
    } catch (Exception e) {
      if (e instanceof IOException) {
        doSomething();
      } else if (e instanceof IllegalArgumentException && anotherCondition()) {
        doSomethingElse();
      } else if (e instanceof MyException) {
        doSomething();
      }
    }
  }

  private void withThrow() throws IllegalAccessException {
    try {
    } catch (Exception e) {
      if (e instanceof IOException) {
        throw new IllegalAccessException("");
      }
      throw e;
    }

    try {
    } catch (Exception e) {
      if (e instanceof IOException) {
        doSomething();
      }
      throw e;
    }

    try {
    } catch (Exception e) {
      if (e instanceof IOException && anotherCondition()) {
        throw new IllegalAccessException("");
      }
      throw e;
    }
  }

  private int withReturn() {
    try {
    } catch (Exception e) {
      if (e instanceof IOException) {
        return 1;
      }
      return 2;
    }

    try {
    } catch (Exception e) {
      if (e instanceof IOException && anotherCondition()) {
        return 1;
      }
      return 2;
    }
    return 0;
  }

  private boolean anotherCondition() {
    return true;
  }

  private void doSomething() {
  }

  private void doSomethingElse() {
  }

  private static class MyException extends IOException implements MyInterface {
    Exception foo;
  }

  interface e {}
  interface MyInterface {}
}
