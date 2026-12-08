package checks;

import java.util.Random;
import java.util.function.Consumer;

class ThreadSleepCheckSample {
  class A {
    Object monitor;

    void foo() throws InterruptedException {
      Thread.sleep(12);
      Thread.sleep(12, 13);
      synchronized (monitor) {
        while (notReady()) {
          Thread.sleep(200);

          Thread.sleep(200, 12);
        }
        process();
      }
    }

    private void process() {
    }

    private boolean notReady() {
      return (new Random()).nextBoolean();
    }

    synchronized void foo2() throws InterruptedException {
      Thread.sleep(200);
      Thread.sleep(200, 12);
    }
  }

  public class Testcase {
    private static synchronized Comparable<Object> foo() {
      return new Comparable<Object>() {
        @Override
        public int compareTo(Object o) {
          try {
            Thread.sleep(200);
          } catch (InterruptedException e) {
            e.printStackTrace();
          } finally {
            return 0;
          }
        }
      };
    }

    public synchronized Consumer<Object> get() {
      return s -> {
        try {
          Thread.sleep(200);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }
      };
    }

    public synchronized Consumer<Object> get2() {
      return s -> {
        synchronized (new Object()) {
          try {
            Thread.sleep(200);

          } catch (InterruptedException e) {
            e.printStackTrace();
          }
        }
      };
    }
  }
}
