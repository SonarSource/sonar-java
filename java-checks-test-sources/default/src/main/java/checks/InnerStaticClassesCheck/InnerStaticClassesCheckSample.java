package checks.InnerStaticClassesCheck;

class Fruit {
  private int value;

  public class Seed {

    int germinationDays = 0;
    public Seed(int germinationDays) {
      this.germinationDays = germinationDays;
    }
    public int getGerminationDays() {
      return germinationDays;
    }
    public class SeedI {
      int germinationDays = 0;
      public SeedI(int germinationDays) {
        this.germinationDays = germinationDays;
      }
      public int getGerminationDays() {
        return germinationDays;
      }
    }
  }

  public static class StaticSeed    {
    int germinationDays = 0;
    public StaticSeed(int germinationDays) {
      this.germinationDays = germinationDays;
    }
    public int getGerminationDays() {
      return germinationDays;
    }
    public static class StaticSeedI {
      int germinationDays = 0;
      public StaticSeedI(int germinationDays) {
        this.germinationDays = germinationDays;
      }
      public int getGerminationDays() {
        return germinationDays;
      }
    }
    public class StaticSeedI2 {

    }
  }

  public class Referencing {
    public Referencing() {
      value = 5;
    }
    public class ReferencingI {
      public ReferencingI() {
        value = 5;
      }
    }
  }

  public class Referencing2 {
    public Referencing2() {
      Fruit.this.value = 6;
    }
    public class Referencing2I {
      public Referencing2I() {
        Fruit.this.value = 6;
      }
    }
  }

  public class Referencing3 {
    public void method() {
      instance.toString(); // coverage
      new Referencing2(); // Referencing2 accesses instance
    }
  }

  private void fun() {
    foo:
    for (int i = 0; i < value; i++) {
      continue foo;
    }
    Fruit fruit = new Fruit() {
    };
  }

  private static final Fruit.StaticSeed instance = new Fruit.StaticSeed(5){
  };

  public interface Interface {
  }

  public void noncompliant() {
    class Seed implements Interface {
      public void foo() {
        return;
      }
    }

    Interface inter = new Interface() {
      public void foo() {
        return;
      }
    };
  }

}
class Bar {
  public int plop() {return 1;}
}

class A {
  private int fielda;

  class B {
    Bar foo() {
      return new Bar() {
        public String toString() { return ""+fielda;}
      };
    }
  }
  class C {
    Object foo() {
      return new Object();
    }
  }
  
  class SubB extends B {
    Bar foo() {
      return new Bar();
    }
  }
  
  class SubSubB extends SubB {
    Bar foo() {
      return new Bar();
    }
  }
  
  class InnerObject extends Object {
    
  }
  
  class InnerArrayList extends java.util.ArrayList<String> {
    
  }

}

class Extendable {
  protected int field;
}

class Foo extends Extendable {

  class Inner {
    void plop(){
      System.out.println(field);
    }
  }
}
class A1 {
  private int field;

  class B {
    int foo;
    class C {
      Bar foo() {
        return new Bar() {
          public String toString() {
            return "" + foo;
          }
        };
      }
    }
  }

  void usedInAnonymousClass() {
    final String myString = "";
    method(new toImplement() {
      public void fun(String s) {
        myString.length();
      }
    });
  }
  interface toImplement {
    void fun(String s);
  }
  void method(Object j) {}

}

class A2 extends A3 {
  A2(Object o){}
}

class A3 {
  class Inner extends A2 {
    public Inner() {
      super(A3.this);
    }
  }
}
class A4 {
  public void m(int a) {
    class B {
      int foo() {
        return a;
      }
    }
  }
}

class Parent {
  static class Generic<T> {
    abstract class A implements java.util.List<T> { }
    abstract class B extends A { }
    class C extends Generic<T> { }
    class C2 extends Other.Generic<T> { }
    abstract class D<T> implements java.util.List<T> { }
  }
}
class Other {
  static class Generic<X> {}
}

class Foo2 {
  private String string;

  public Foo2() {
    class Bar {
    }
  }

  public void method() {
    class Baz {
    }
  }

  record InnerFoo2Record() {
  }

  enum InnerEnum {
    A, B, C;
  }

  @interface InnerAnnotation {
  }
}

record FooRecord() {
  public FooRecord() {
    class InnerBar {
    }
  }

  public void method() {
    class InnerBaz {
    }
  }

  class InnerFoo {
  }

  record InnerFooRecord() {
  }

  enum InnerEnum {
    A, B, C;
  }

  @interface InnerAnnotation {
  }
}

@interface FooAnnotation {
  class InnerFoo {
  }

  record InnerFooRecord() {
  }
}
