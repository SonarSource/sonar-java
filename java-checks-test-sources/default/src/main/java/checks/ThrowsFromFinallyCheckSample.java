package checks;

class ThrowsFromFinallyCheckSample {

  {
    if (foo()) {
      throw new IllegalAccessError();
    }
  }

  public ThrowsFromFinallyCheckSample() {
    throw new IllegalAccessError();
  }

  boolean foo() {
    return true;
  }

  public void f() {
    if (foo()) {
      throw new IllegalAccessError();
    }

    try {
      throw new IllegalAccessError();
    } catch (Exception e) {
      throw new IllegalAccessError();
    } finally {
      throw new IllegalAccessError();

    }
  }

  public void g() {
    try {
      throw new IllegalAccessError();
    } catch (Exception e) {
      throw new IllegalAccessError();
    } finally {
      if (foo()) {
        throw new IllegalAccessError();
      }

      new ThrowsFromFinallyCheckSample() {
        public void f() {
          throw new IllegalAccessError();
        }
      };
      try { } catch (Exception e){ }
      throw new IllegalAccessError();
    }
  }

  public interface B {
    public default void f() {
      throw new IllegalAccessError();
    }
  }
}
