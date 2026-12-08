package checks;

import java.io.IOException;
import java.text.ParseException;

public class RedundantThrowsDeclarationCheckSample {

  public void foo1() {
  }

  public void foo2() throws Throwable {
  }

  public void foo3() throws Error {
  }

  public void foo4() throws MyException {
  }

  public void foo5() throws RuntimeException {
  }

  public void foo6() throws IllegalArgumentException {
  }

  public void foo7() throws MyRuntimeException {
  }

  public void foo8() throws MyException, Exception {

    // fix@qf_first {{Remove "MyException"}}

  }

  public void foo9() throws Error, Throwable {
  }

  public void foo11() throws MyException, MyException {
  }

  public void foo12() throws MyException, MyException, Throwable {
  }

  public void foo13() throws MyRuntimeException, MyRuntimeException {
  }

  public void foo14() throws MyRuntimeException, Throwable {
  }

  public void foo15() throws Exception, Error {
  }

  public class MyException extends Exception {
  }

  public class MyRuntimeException extends RuntimeException {
  }

  interface MyInterface<T> {
    T plop() throws IllegalStateException;
  }

  static class MyClass implements MyInterface<String> {
    @Override
    public String plop() {
      return "";
    }
  }
}

abstract class MySuperClass {
  abstract void foo() throws MyException;
}

abstract class ThrownCheckedExceptions extends MySuperClass {
  public ThrownCheckedExceptions(String s) throws MyException {

    // fix@qf_all_throws {{Remove "MyException"}}

    bar();
  }

  @Override
  void foo() throws MyException {
    bar();
  }

  void foo0() throws MyException {
    bar();
  }

  void foo3() throws MyException {
    new MyClass() {
      void foo() throws MyException {
        throw new MyException();
      }
    };
  }

  void foo4() throws MyException {
    gul(o -> { throw new RuntimeException(); });
  }

  void foo5() throws MyException {
    bar();
    mok();
  }

  void foo6() {
    puf();
    kal();
  }

  void foo7() throws MyException {
    try {
      mok();
    } catch(MyException e) {
      // do nothing
    }
  }

  void foo8(Throwable t) throws java.io.IOException {
    throwIfException(t, java.io.IOException.class);
  }

  <X> void foo9(int i) throws MyException {
    new MyOtherClass<X>(i);
  }

  protected Object readResolve() throws java.io.ObjectStreamException {
    return null;
  }

  int foo9() throws MyException {
    return 0;
  }

  public int foo10() throws MyException {
    throw new UnsupportedOperationException();
  }

  private int foo11() throws MyException {
    return 0;
  }

  Object foo12() throws MyException {
    return new Object();
  }

  void foo13() throws MyException {
    return;
  }

  void foo14(java.io.File file) throws java.io.IOException {
    try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
      // do something
    }
  }

  void foo15(java.io.File file) throws Exception {
    try (AutoCloseable ac = getAutoCloseableWithoutExceptionPlease(file)) {
      // do something
    }
  }

  void foo16(java.io.File file) throws MyException {
    try (MyAutoCloseable mac = getAutoCloseableWithoutExceptionPlease(file)) {
      // do something
    }
  }

  void foo17(java.io.File file) throws java.io.IOException {
    try (MyCloseable mac = getMyCloseable(file)) {
      // do something
    }
  }

  void foo18(java.io.File file) throws IOException, ParseException {

    // fix@qf_last {{Remove "ParseException"}}

    try (MyCloseable mac = getMyCloseable(file)) {
      // do something
    }
  }

  void foo20(java.io.File file) throws ParseException {
    try (AutoCloseableParserInterface mac = getAutoCloseableInterfaceWithParseException(file)) {
      // do something
    }
  }

  void foo21(java.io.File file) throws ParseException {
    try (AutoCloseableParserClass mac = getAutoCloseableClassWithParseException(file)) {
      // do something
    }
  }

  abstract void bar();
  abstract void gul(java.util.function.Function<Object, String> s);
  abstract void mok() throws MyException;
  abstract void puf() throws MyError;
  abstract void kal() throws MyRuntimeException;
  abstract <X extends Exception> void throwIfException(Throwable t, Class<X> declaredType) throws X;
  static class MyClass { }
  static class MyOtherClass<X> {
    public MyOtherClass(int i) throws MyException { }
  }

  abstract MyAutoCloseable getAutoCloseableWithoutExceptionPlease(java.io.File file);
  abstract MyCloseable getMyCloseable(java.io.File file);
  abstract AutoCloseableParserInterface getAutoCloseableInterfaceWithParseException(java.io.File file);
  abstract AutoCloseableParserClass getAutoCloseableClassWithParseException(java.io.File file);
  interface MyAutoCloseable extends AutoCloseable {
    @Override
    void close(); // override which does not throw 'java.lang.Exception'
  }
  interface MyCloseable extends java.io.Closeable {
  }
  interface AutoCloseableParserInterface extends AutoCloseable {
    @Override
    void close() throws ParseException;
  }
  static class AutoCloseableParserClass implements AutoCloseable {
    int close = 2;
    public void close(int i) {
    }
    @Override
    public void close() throws ParseException {
      throw new ParseException("", 0);
    }
  }

  interface MyOtherInterface {
    Object foo(Object o) throws MyException;

    default Object bar(Object o) throws MyException {
      return o;
    }

    default Object qix(Object o) throws MyException, MyException {
      return o;
    }
  }
}

class MyException extends Exception {}
class MyError extends Error {}
class MyRuntimeException extends RuntimeException {}
class MyException2 extends Exception {}

abstract class NonThrownExceptionClass {
  abstract void bar();

  static void qix() {
  }

  final class FinalClass {

    /**
     * @throws MyException proper javadoc description
     */
    void nonOverrideableMethod() throws MyException {
      bar();
    }
  }

  static class NormalClass {

    void bar() {}

    /**
     * @exception MyException proper javadoc description
     */
    private void nonOverrideableMethod1() throws MyException {
      bar();
    }

    /**
     * @throws MyException proper javadoc description
     */
    static void nonOverrideableMethod2() throws MyException {
      qix();
    }

    /**
     * @throws MyException proper javadoc description
     */
    final void nonOverrideableMethod3() throws MyException {
      bar();
    }

    /**
     * @throws MyException proper javadoc description
     */
    void overrideableMethod1() throws MyException {
      bar();
    }

    /**
     * @throws MyException proper javadoc description
     */
    protected void overrideableMethod2() throws MyException {
      bar();
    }

    /**
     * @exception MyException proper javadoc description
     */
    public void overrideableMethod3() throws MyException {
      bar();
    }

    /**
     * Overridable method but javadoc for exception is missing proper description
     * @exception MyException
     */
    public void overrideableMethod4() throws MyException {
      bar();
    }

    /**
     * @exception MyException proper javadoc description
     * @throws  MyException2 proper javadoc description
     */
    public void missingJavadocForException() throws MyException, java.io.IOException, MyException2 {

      // fix@qf_middle {{Remove "IOException"}}

      bar();
    }
  }
}

class RedundantThrowsDeclarationParent {
  public RedundantThrowsDeclarationParent() throws IllegalAccessException {
    throw new IllegalAccessException();
  }

  public RedundantThrowsDeclarationParent(String a) {
  }

  public RedundantThrowsDeclarationParent(String a, String b) throws IllegalAccessException {
    foo();
  }

  private void foo() throws IllegalAccessException {
    throw new IllegalAccessException();
  }
}

class RedundantThrowsDeclarationChild extends RedundantThrowsDeclarationParent {

  public RedundantThrowsDeclarationChild(Integer a) throws IllegalAccessException {
    // implicit call to parent constructor
    System.out.println("a:" + a);
  }

  public RedundantThrowsDeclarationChild(Long a) throws IllegalAccessException {
    super();
    System.out.println("a:" + a);
  }

  public RedundantThrowsDeclarationChild(Float a) throws IllegalAccessException {
    this(4.2, 4.2);
    System.out.println("a:" + a);
  }

  public RedundantThrowsDeclarationChild(Double a) throws IllegalAccessException {
    super("a:" + a);
    System.out.println("a:" + a);
  }

  public RedundantThrowsDeclarationChild(Integer a, Integer b) throws IllegalAccessException {
    super("a:" + a, " b:" + a);
    System.out.println("a:" + a);
  }

  public RedundantThrowsDeclarationChild(Double d1, Double d2) {
    super("a");
  }
}

class RedundantThrowsDeclarationA {
  class Parent1 {
    public Parent1() throws IllegalAccessException {
      throw new IllegalAccessException();
    }
    public Parent1(String a) {
    }
  }

  class Child1 extends Parent1 {
    public Child1(Long a) throws IllegalAccessException {
      RedundantThrowsDeclarationA.this.super("a:"
        + a);
    }
  }
}

class RedundantThrowsDeclarationB {
  class Parent2{
    public Parent2() throws IllegalAccessException {
      throw new IllegalAccessException();
    }
    public Parent2(String a) {
    }
  }

  class Child2 extends Parent2 {
    public Child2(Long a) throws IllegalAccessException {
      //implicit call to Parent2. Parent2() will have an implicit parameter A
      System.out.println("a:" + a);
    }
  }
}

class StrangeException<T extends Exception> {
  T t;

  private void foo() throws T {
    throw t;
  }

  void bar() throws IOException {
    new StrangeException<IOException>().foo();
  }
}

enum RedundantThrowsDeclarationMyEnum {
  AAA(7), BBB(2);

  RedundantThrowsDeclarationMyEnum(int i) throws RuntimeException {
  }
}
