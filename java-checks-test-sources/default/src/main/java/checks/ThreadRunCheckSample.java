package checks;

import java.io.Serializable;

class ThreadRunCheckSample {

  {
    Thread t = new Thread(new B());
    t.run();
  }

  public static void main(String[] args) {
    Runnable runnable = null;

    Thread myThread = new Thread(runnable);
    myThread.run();


    Thread myThread2 = new Thread(runnable);
    myThread2.start();

    run();
    UselessIncrementCheck a = new UselessIncrementCheck();
    a.run();

    B b = new B();
    b.run();

    C c = new C();
    c.run();

    D d = new D();
    d.run();

    E e = new E();
    e.run();

    F f = new F();
    f.run();

    runnable.run();
  }

  public static void run() {
  }

  static class B extends Thread {
  }

  static class C implements Runnable {

    @Override
    public void run() {
    }

  }

  static class D extends B {
    @Override
    public void run() {
      C c = new C();
      c.run();
      super.run();
    }
  }

  static class E implements Serializable {

    public void run() {
    }

  }

  static class F extends E {
  }

  void quickFix() {
    Runnable runnable = null;
    Thread myThread = new Thread(runnable);
    myThread.run();

    // fix@qf1 {{Replace run() with start()}}

  }
}

