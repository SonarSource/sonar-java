package checks;

class ThreadOverridesRunCheckSample {

class A extends Thread{

  int run;
  void run(Object stuff) {
    // not the run() method
  }
}

class B extends A {
}

class C extends Thread {
  public void run() { }
}
class D {
  void foo(Runnable r){
    Thread t1 = new Thread() { };

    Thread t2 = new Thread() {
      @Override
      public void run() {
        super.run();
      }
    };
    Thread t3 = new Thread(r) {
      void doSomething() { /* do nothing */ }
    };
  }
}
class E {

}

class F extends Thread {
  F(Runnable r) {
    super(r);
  }
}

class G extends Thread {
  G(Runnable r) {
    super("hello world");
    foo();
  }

  void foo() {}
}

class H extends Thread {
  H(Runnable r) {
    class I extends Thread { // inner class calling super - Compliant
      I(Runnable r) {
        super(r);
      }
    }
  }
}

enum MyEnum {
  FOO {
    void fun(){}
  }, BAR;
  void fun() {}
}

}
