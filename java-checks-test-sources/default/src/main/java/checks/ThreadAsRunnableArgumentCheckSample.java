package checks;

import java.util.function.Supplier;

class ThreadAsRunnableArgumentCheckSample {

  ThreadAsRunnableArgumentCheckSample (int i) {
  }

  public void foo() {
    Thread t = new Thread() {
    };
    new Thread(t).start();


    new Thread(bar()).start();


    MyThread myThread = new MyThread();
    new Thread(myThread).start();

    Runnable r = new Runnable() {
      @Override
      public void run() {
      }
    };
    new Thread(r).start();

    new ThreadAsRunnableArgumentCheckSample (0);

    MyClass m = new MyClass(myThread);
    m.foo(myThread);
    m = new MyClass(0, new MyThread());

    m = new MyClass(0, myThread, r, new MyThread());
    m = new MyClass(0, new Thread[] {myThread, new MyThread()});

    m = new MyClass(0);
    m = new MyClass(0, new Runnable[] {});
    m = new MyClass(0, null, r, null);
    m.bar(myThread);
    m.qix();
  }

  public Thread bar() {
    return new Thread() {
    };
  }
  class MyThread extends Thread {
  }

  class MyClass {
    MyClass(Runnable r) {
    }

    MyClass(int i, String s) {
    }

    MyClass(int i, Runnable... runners) {
    }

    void bar(Thread thread) {

    }

    void foo(Runnable r) {
    }

    void qix(Runnable... runners) {
    }
  }

  private void testCases() {
    var l1 = new Thread(() -> {});
    Runnable l2 = new Thread(() -> {});
    Thread l3 = new Thread(() -> {});
    Runnable l4;

    l1 = new Thread(() -> {});
    l2 = new Thread(() -> {});
    fieldRunnable = new Thread(() -> {});
    fieldThread = new Thread(() -> {});

    foo1();
    foo2(new Thread(() -> {}));
    foo3(new Thread(() -> {}));
    foo4(1,2, new String[0]);
    foo5(1,2, new Thread(() -> {}), new String[0]);
    foo6(1,2, new Thread(() -> {}), new String[0]);

    var foo = new Foo(1,2, new Thread(() -> {}), new String[0]);

    Thread[] threads1 = new Thread[]{};
    Thread[] threads2 = new Thread[]{l1};
    Thread[] threads3 = new Thread[]{l1, fieldThread};

    Runnable[] runnables1 = new Thread[]{};
    Runnable[] runnables2 = new Thread[]{l1};
    Runnable[] runnables3 = new Thread[]{l1, fieldThread};

    Runnable[] runnables4 = new Runnable[]{};
    Runnable[] runnables5 = new Runnable[]{l1};
    Runnable[] runnables6 = new Runnable[]{l1, fieldRunnable};

    Runnable[] runnables7 = new Runnable[]{l2};
    Runnable[] runnables8 = new Runnable[]{l2, fieldRunnable};
    Runnable[] runnables9 = new Runnable[]{l2, fieldThread};

    threads2[0] = l1;
    runnables7[0] = l1;
    runnables7[0] = l2;

    foo7(threads1);
    foo8(threads1);
    foo8(runnables1);
    foo2(threads1[0]);
  }

  private Runnable fieldRunnable = new Thread(() -> {});

  private Thread fieldThread = new Thread(() -> {});

  private Runnable fieldRunnableUninitialized;

  private void foo1() {
  }

  private void foo2(Runnable r) {
  }

  private void foo3(Thread t) {
  }

  private void foo4(int a, int b, String[] c) {
  }

  private void foo5(int a, int b, Thread t, String[] c) {
  }

  private void foo6(int a, int b, Runnable r, String[] c) {
  }

  private void foo7(Thread[] threads) {
  }

  private void foo8(Runnable[] runnables) {
  }

  private static class Foo {
    public Foo(int a, int b, Runnable r, String[] c) {
    }
  }
  private int return1() {
    return 42;
  }

  private Thread return2() {
    return new Thread(() -> {});
  }

  private Runnable return3() {
    var a = new Thread(() -> {});
    return a;
  }

  private Runnable return4() {
    Runnable a = new Thread(() -> {});
    return a;
  }

  private void return5() {
    return;
  }

  private void lambda1(Runnable r) {

    Supplier<Thread> s1 = () -> {
      return new Thread(() -> {});
    };

    Supplier<Runnable> s2 = () -> {
      return new Thread(() -> {});
    };

    Supplier<Runnable> s3 = () -> {
      return r;
    };
  }

  private void yield1(int code, Thread t, Runnable r) {
    Runnable result1 = switch (code) {
      case 0 -> t;
      case 1 -> t;
      default -> null;
    };

    Runnable result2 = switch (code) {
      case 0 -> r;
      case 1 -> r;
      default -> null;
    };

    var result3 = switch (code) {
      case 0 -> 42;
      case 1 -> 23;
      default -> 5;
    };

    Runnable result4 = switch (code) {
      case 0 -> r;
      case 1 -> t;
      default -> null;
    };

    Runnable result5 = switch (code) {
      case 0 -> r;
      case 1 -> {
        System.out.println();
        yield t;
      }
      default -> null;
    };

    Runnable result6 = switch (code) {
      case 0 -> r;
      case 1 -> {
        System.out.println();
        yield r;
      }
      default -> null;
    };
  }

  private void arraySubtypeAssign(MyThread[] mts) {
    Runnable[] rs = mts;
  }

  private void arrayInstantiationWithNulltype() {
    String[] words = { "abc" };
  }

  private void switchWithYieldNulltype(int code) {
    switch(code) {
      default -> voidFun();
    };
  }

  private void voidFun() {}
}
