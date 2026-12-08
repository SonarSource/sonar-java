package checks;

import java.util.Optional;

public class RawTypeCheckSample {

  void foo() {
    GenericClass v;

    v = new GenericClass();

    v = new RawTypeCheckSample.GenericClass();


    v = new GenericClass<>();
    v = new GenericClass<String>();

    RawTypeCheckSample t;

    @SuppressWarnings("rawtypes")
    Optional o2;
    Optional<String> o1 = Optional.empty();
  }

  GenericClass bar() { return null; }

  static class GenericClass<T> { }
  interface GenericInterface<T> { }

  abstract static class InnerClass1 extends GenericClass {

    abstract GenericClass bar();
    abstract void qix(GenericClass gc);
  }

  static class InnerClass2 extends InnerClass1 {
    @Override GenericClass bar() { return null; }
    @Override void qix(GenericClass gc) { }
  }

  static class InnerClass3 implements GenericInterface { }

  static class InnerClass4 implements GenericInterface<GenericClass> {}

  enum InnerEnum implements GenericInterface { }

}
