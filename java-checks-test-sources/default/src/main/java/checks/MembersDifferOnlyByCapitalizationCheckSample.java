package checks;

class MembersDifferOnlyByCapitalizationCheckSample {

abstract class A implements MyInterface {
  private static final long var1 = -9215047833775013803L;
  public long var2 = 0L;

  public void equAls(Object obj) {}

  protected void finaliZe() {}

  public void myMethod() {}

  public Object stuff;

  public void stuff() {}

  public void stuff(int i) {}

  public void foo(int i) {}
  public void foo(boolean i) {}

  public void myOtherMethoD() {}

  private static void gUl() {}

  public void gul() {}


  private boolean qix;

  public Object myField;
  @Override public void myField() {}

  public A() {}
  class MyInnerClass {}
  ;

  public void SUPER() {}
  public void tHiS() {}

}

interface MyInterface {
  public boolean myOtherMethod();
  public void gul();
  public void myField();
}

abstract class B extends A {
  private static final long var1 = -9215047833775013803L;
  public void var2() {};

  public void vAr2() {};


  public void myMethoD() {}

  public Object qix;

  public void fOo(int i) {}
}

class Visibility {
  public int tmp0;

  private void tmp0() {}
  public void tmp0(int i) {}

  protected void tmp0(long l) {}
  void tmp0(short s) {}

  private int tmp1;
  private void tmp1() {}
  public void tmp1(int i) {}
  protected void tmp1(long l) {}
  void tmp1(short s) {}

  int tmp2;

  private void tmp2() {}
  public void tmp2(int i) {}
  protected void tmp2(long l) {}
  void tmp2(short s) {}


  protected int tmp3;

  private void tmp3() {}
  public void tmp3(int i) {}
  protected void tmp3(long l) {}

  void tmp3(short s) {}
}

public enum MyEnum {
  FOO;

  public void foo() {}
  public static MyEnum valueof(int i) { return FOO; }
}

class ABuilder {
  String name;
  String wrong;

  String value;

  ABuilder name(String name) {
    this.name = name;
    return this;
  }

  ABuilder WRONG(String wrong) {

    this.wrong = value;
    return this;
  }
}


class SameName {
  Object m;
  Object f1, f2, f3;
  Object flambda;
  Object fAnon;

  Object m() {
    return m;
  }

  Object M() {
    return m;
  }

  Object f1() {
    return new Object();
  }

  void f2() {
    return;
  }

  Object flambda() {
    call(f -> {
      return new Object();
    });
    return flambda;
  }

  void call(java.util.function.Function<Object, Object> o) {}

  Object fAnon() {
    Object o = new Object() {
      public String toString() {
        return "";
      }
    };
    return fAnon;
  }

  Object foo;
  void foo() {
    SameName sn = new SameName() {
      Object bar() {
        return foo;
      }
    };
  }

  boolean cond;

  Object f3() {
    if (cond) {
      return new Object();
    }
    return f3;
  }
}

  record MyRecord(int intComponent, boolean bool) {

    public static final boolean BooL = false;

    @Override public boolean bool() {
      return bool;
    }

    public int intCOMPONENT() {
      return intComponent;
    }
  }

  Object subClass;
  class subClass { }

  class NoDuplications {
    void Abcde(){ }

    void aBcde(){ }

    void abCde(){ }
    void abcDe(){ }
    void abcdE(){ }
  }

}
