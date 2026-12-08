package checks.tests;

class AnonymousClassOnFunctionalInterfaceCheckSample {

  enum Foo {
    FOO {
      @Override
      public String method() {
        return "foo";
      }
    },
    BAR {
      @Override
      public String method() {
        return "bar";
      }
    };

    public String method() {
      return "";
    }
  }

  interface Handler {
    String handle();
  }

  interface MyInterface {
    enum InnerEnum {
      A, B, C;
    }
  }

  void toto() {
    new MyInterface() {};

    new Handler(){
      @Override
      public String handle() {
        return "handled";
      }
    }.handle();

    new Handler(){
      private String myMethod(){
        return "plop";
      }

      @Override
      public String handle() {
        return myMethod();
      }
    }.handle();

    new Handler(){
      @Override
      public String handle() {
        return this.toString();
      }
    }.handle();

    new Handler(){
      @Override
      public String handle() {
        class C{
          String meth(){
            return "";
          }
          String fun(){
            return this.meth();
          }
        }
        return new C().fun();
      }
    };

    new Handler(){
      int myVar;

      @Override
      public String handle() {
        return "";
      }
    };

    new Handler(){
      @Override
      public String handle() {
        return "";
      }; // this empty statement should not be counted!
    };

    new
    Handler
    (){
      @Override
      public String handle() {
        return AnonymousClassOnFunctionalInterfaceCheckSample.this.toString();
      }
    };

    new Handler(){
      @Override
      @SuppressWarnings("something")
      public String handle() {
        return "handled";
      }
    }.handle();

    new Handler(){
      @SuppressWarnings("something")
      @Override
      public String handle() {
        return "handled";
      }
    }.handle();
  }

  String toStr(){
    return "";
  }

  abstract static class AbstractClass {
    public abstract void foo();

    static void bar() {
      AbstractClass ac1 = new AbstractClass() {
        @Override
        public void foo() {
        }
      };
    }
  }

  interface MyHandler extends Handler{}

  public abstract static class Main {

    public abstract void myMethod();

    public static void main(String[] args) {
      Main main = new Main() {
        @Override
        public void myMethod() {
        }
      };
      main.myMethod();
      Object o1 = new Object() {
        @Override
        public String toString(){
          return null;
        }
      };
      Object o12 = new MyHandler() {
        @Override
        public String handle() {
          return null;
        }
      };
    }
  }
}

class SamWithExceptionS9357 {

  class MyCheckedException extends Exception {}
  interface I {
    void apply(String s) throws MyCheckedException;
  }
  void foo(I i) {
    foo(new I() {
      @Override
      public void apply(String s) throws MyCheckedException {
      }
    });
  }
}

abstract class WithinLambdaS9357 {

  @FunctionalInterface
  interface Action<T> {
    T run();
  }

  abstract <T> T doSomething(Action<T> action);

  private void bar(WithinLambdaS9357 a) {
    a.doSomething(
      (Action<Void>) () -> {
        new Thread(
          new Runnable() {
            @Override
            public void run() {
            }
          });
        return null;
      });
  }
}

interface ABS9357 {
  default void foo() {
  }

  default void bar() {
  }

  static void main() {
    ABS9357 a = new ABS9357() {
      @Override
      public void foo() {
      }
    };
  }
}

interface BAS9357 {
  default void foo() {
  }

  void bar();

  static void main() {
    BAS9357 a = new BAS9357() {
      @Override
      public void bar() {
      }
    };
  }
}

class AlphaS9357 {

  interface Lvl1 {
    void foo();
  }

  interface Lvl2 extends Lvl1 {
    @Override
    void foo();
  }

  Lvl2 level = new Lvl2() {
    @Override
    public void foo() {
    }
  };
  Lvl2 level2 = () -> {};
}

class ThisInstanceTestS9357 {

  interface WithDefault {
    default String defaultMethod() { return "defaultMethod"; }
    String funcMethod();
  }
  void testDefault() {
    WithDefault f = new WithDefault() {
      @Override
      public String funcMethod() {
        return defaultMethod();
      }
    };
  }

  interface Math {
    int powerOfTwo(int n);
  }

  void testRecursion() {
    Math f = new Math() {
      @Override
      public int powerOfTwo(int n) {
        return n == 0 ? 1 : 2 * powerOfTwo(n -1);
      }
    };
  }

  int globalPowerOfTwo(int n) {
    return n == 0 ? 1 : 2 * globalPowerOfTwo(n -1);
  }

  void testNotThisInstanceMethod() {
    Math f = new Math() {
      @Override
      public int powerOfTwo(int n) {
        return globalPowerOfTwo(n);
      }
    };
  }
}

abstract class GenericTypeS9357<X> {

  void foo(GenericTypeS9357<String> something) {
    bar(something, new MyComparable() {
      @Override
      public <T extends Comparable<T>> int compare(T obj1, T obj2) {
        return 0;
      }
    });
  }

  abstract <T extends Comparable<T>> void bar(GenericTypeS9357<T> object, MyComparable comp);

  interface MyComparable {
    <T extends Comparable<T>> int compare(T obj1, T obj2);
  }
}
