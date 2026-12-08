class A {
  void foo(){}
}
interface I {
  public void finalize();
  void bar();
}
interface J extends I {
  public void finalize();
  void bar();
}
interface K extends J {
  public boolean equals(Object obj);
}
class B extends A implements I {
  void foo() {}

  void bar() {}

  protected void finalize() {
    super.finalize();
  }
}
class C extends A implements I {
  @java.lang.Override
  void foo() {}
  @Deprecated
  @Override
  void bar() {}
}

abstract class AbstractClass {
  abstract boolean foo();
  boolean bar() { return false; }
}

class ExtendsAbstractClass extends AbstractClass {
  boolean foo() { return false; }
  boolean bar() { return super.bar(); }
}

abstract class ImplementsFromJDK8 implements java.lang.reflect.AnnotatedElement {

  public <A extends java.lang.annotation.Annotation> A[] getAnnotationsByType(Class<A> annotationClass) {

    return null;
  }
}
