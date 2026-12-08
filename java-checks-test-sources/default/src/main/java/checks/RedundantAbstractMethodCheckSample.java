package checks;

class RedundantAbstractMethodCheckSample {
  interface I {
    void foo();
  }

  abstract static class A implements I {
    @Override public abstract void foo();
    abstract void bar();
  }

  abstract static class B implements I {
    @Override public void foo() {}
  }

  abstract static class C implements I {
    abstract void bar();
  }

  abstract static class D extends C {
    @Override public abstract void foo();
    @Override abstract void bar();
  }

  static class E implements I {
    @Override public void foo() {}
  }
}


class ParametrizedMethod {
  interface I {
    <T> T convert(A<T> arg);
  }

  static class A<X> {}

  abstract static class B implements I {
    @Override public abstract Object convert(A arg);
  }

  abstract static class C implements I {
    @Override abstract public <T> T convert(A<T> arg);
  }
}

class ReturnTypeChanged {
  interface I<X> {
    I<X> returnValue();
  }

  abstract class A<Y> implements I<Y> {
    @Override
    abstract public A<Y> returnValue();
  }
}

class SpecilizationClass {
  @interface MyAnnotation {}
  static class MyException extends Exception {}

  interface I {
    A foo();
    @MyAnnotation Object bar(A a);
    Object qix(C<A> c);
    C<A> gul();
    int size();
    void bom(A a);
    void dom(@MyAnnotation A a);
    void throwing() throws MyException;
  }

  static class A {}
  static class B extends A {}
  static class C<X> {}

  abstract static class D implements I {
    @Override public abstract B foo();
    @Override public abstract Object qix(C c);
    @Override public abstract C gul();
    @Override public abstract void bom(@MyAnnotation A a);
    @Override @MyAnnotation @Deprecated public abstract int size();
    @Override public abstract void throwing();
  }

  abstract static class E implements I {
    @Override public abstract A foo();
    @Override public abstract Object qix(C<A> c);
    @Override public abstract Object bar(A a);
    @Override public abstract C<A> gul();
    @Override public abstract int size();
    @Override public abstract void dom(@MyAnnotation A a);
    @Override public abstract void throwing() throws MyException;
  }

  abstract static class F implements I {
    @Override @MyAnnotation public abstract Object bar(A a);
  }
}
