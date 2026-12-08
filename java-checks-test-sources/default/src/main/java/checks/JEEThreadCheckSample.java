package checks;

import javax.ejb.MessageDriven;
import javax.ejb.Singleton;
import javax.ejb.Stateful;
import javax.ejb.Stateless;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.ServletException;
import java.io.IOException;

class NonJEEClass {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    Runnable lambda = () -> {};
    synchronized (this) {
    }
  }

  public synchronized void syncMethod() {
  }
}

class JEEServlet extends HttpServlet {

  @Override
  public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    Runnable r = new Runnable() {

      public void run() {}
    };
    new Thread(r).start();

    Runnable lambda = () -> {};

    synchronized (this) {

    }
  }

  public synchronized void syncMethod() {
  }
}

@Stateless
class StatelessEJB {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    synchronized (this) {
    }
  }
}

@Stateful
class StatefulEJB {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    synchronized (this) {
    }
  }
}

@Singleton
class SingletonEJB {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    synchronized (this) {
    }
  }
}

@MessageDriven
class MessageDrivenEJB {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    synchronized (this) {
    }
  }
}

@Stateless
class StatelessRunnable implements Runnable {
  public void run() {}
}

@Stateless
class StatelessWithInner {
  class InnerHelper {
    void method() {
      Runnable r = new Runnable() {
        public void run() {}
      };
      synchronized (this) {
      }
    }
  }
}
