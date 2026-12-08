package checks;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BlockingOperationsInVirtualThreadsCheckSample {
  HttpURLConnection con = (java.net.HttpURLConnection) new java.net.URL("http://localhost:64738").openConnection();

  public BlockingOperationsInVirtualThreadsCheckSample() throws IOException {
  }

  void newThread() throws IOException {

    new Thread(() -> {

      try {
        con.getResponseMessage();

        con.getResponseCode();
        con.disconnect();
        con.getInputStream();
        con.getRequestMethod();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });

    Thread.ofPlatform().start(() -> {
      try {
        con.getResponseMessage();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });

    Thread.ofPlatform().unstarted(() -> {
      try {
        con.getResponseMessage();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });

    try {
      con.getResponseMessage();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    new Thread(new Runnable() {
      @Override
      public void run() {
        try {
          con.getResponseMessage();
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      }
    });

    new Thread() {
      @Override
      public void run() {
        try {
          con.getResponseMessage();
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      }
    };
  }

  void executor() {
    ExecutorService executor = Executors.newFixedThreadPool(100);
    executor.execute(() -> {
      try {
        con.getResponseMessage();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });
  }

  private class NoncompliantThread extends Thread {
    @Override
    public void run() {
      try {
        con.getResponseMessage();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }

  private class CompliantRunnable implements Runnable {
    @Override
    public void run() {
      try {
        con.getResponseMessage();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }

  void otherBlockingOperations() {
    new Thread(() -> {
      try {
        Thread.sleep(1000);
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    });
  }

  void compliantVirtualThreads() {

    Thread.ofVirtual().start(() -> {
      try {
        con.getResponseMessage();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });

    Thread.startVirtualThread(() -> {
      try {
        con.getResponseMessage();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });

    try (ExecutorService myExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
      myExecutor.execute(() -> {
        try {
          con.getResponseMessage();
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      });
    }
  }
}
