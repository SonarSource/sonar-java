package checks;

public class HiddenFieldCheckSample extends MyBaseClass {

  private int foo;
  public int bar;

  {
    int foo = this.foo;

    int ok = 0;
    System.out.println(foo + ok);
  }

  public HiddenFieldCheckSample(int foo) {
    this.foo = foo;
  }

  public void setFoo(int foo) {
    this.foo = foo;
  }

  public int setNinja(int foo) {
    this.foo = foo;
    return 0;
  }

  public int getFoo() {
    return foo;
  }

  public void method1(int foo) {
    int base1 = 0;
    int base2 = 0;
    int unrelated = 0;
    System.out.println(base1 + base2 + unrelated);
  }

  @Override
  public void method2() {
    MyOtherBaseClass instance = new MyOtherBaseClass() {

      @Override
      public void foo() {
        int bar = 0;
        int otherBase1 = 0;
        System.out.println(bar + otherBase1);
      }

    };

    instance.foo();

  }

  public static class MyInnerClass {

    int bar;
    int myInnerClass1;

    public void foo() {
      int bar = 0;
      System.out.println(bar);
    }

    public class MyInnerInnerClass {

      public void foo() {
        int foo = 0;
        int myInnerClass1 = 0;
        System.out.println(foo + myInnerClass1);
      }

    }

  }

  public @interface AnnotationType {
    String[] value();
  }
}

class MyBaseClass {

  public int base1;
  private int base2;

  public int getBase2() {
    return base2;
  }

  public void method2() {
    int base1 = 0;
    int base2 = 0;
    System.out.println(base1 + base2);
  }

}

abstract class MyOtherBaseClass {

  public int otherBase1;

  public abstract void foo();

}

enum MyEnumHiddenField {
  A, B;

  public void foo() {
    int a = 0;
    System.out.println(a);
  }
}

final class DataUtils {

  public int foo;

  public interface Sortable {

    int size();

    void swap(int foo, int j);

    boolean isLess(int i, int j);

  }

}

class FooHiddenField {

  int i;

  {
    for (i = 0; i < 42; i++) {
    }

  }

  static {
    int i = 0;
  }

  static void foo() {
    int i = 0;
  }
}

class FieldWithLambda {
  Object p;
  java.util.function.Consumer<String> f = p -> { };
}
