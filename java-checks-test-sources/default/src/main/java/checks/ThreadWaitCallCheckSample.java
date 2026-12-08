package checks;

import java.lang.Override;
import java.lang.Thread;

class ThreadWaitCallCheckSample {

  void foo() throws InterruptedException {
    new A().wait();
    new A().wait(1l);
    new A().wait(1,1);
    new A().notify();
    new A().notifyAll();

    new B().wait();
    new B().wait(1000);

    new B().wait(12,12);
    new B().notify();
    new B().notifyAll();
  }

  class A {

  }

  class B extends Thread {
    @Override
    public void run() {

    }
  }


}
