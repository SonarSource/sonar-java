package checks;

class TwoLocksWaitCheckSample {
  Object mon1;
  Object mon2;

  public TwoLocksWaitCheckSample() throws Exception {
    synchronized (this.mon1) {

      System.out.println("Hello");
      synchronized (this.mon2) {

        this.mon2.wait();

      }
    }
  }

  public synchronized void method() throws Exception {

    synchronized (this.mon2) {

      this.mon2.wait();

    }
  }

  public synchronized void waitsWithTimeoutAreOK() throws Exception {
    synchronized (this) {
      wait(10);
      wait(10, 1000);
    }
  }

  void lambdas() {
    synchronized (mon1) {
      synchronized (mon2) {
        new MyThread(() -> wait()).run();
      }
    }
  }

  static class MyThread {
    MyThread(MyRunnable r) {}
    void run() {}

    void foo() {
      MyThread m = new MyThread(null) {
        @Override
        void run() {
          super.run();
        }
      };
    }
  }

  interface MyRunnable {
    void run() throws Exception;
  }
}
