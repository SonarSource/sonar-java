package checks;

import jakarta.ejb.MessageDriven;
import jakarta.ejb.Singleton;
import jakarta.ejb.Stateful;
import jakarta.ejb.Stateless;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import java.io.IOException;

class NonJEEClassJakarta {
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

class JEEServletJakarta extends HttpServlet {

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
class StatelessEJBJakarta {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    synchronized (this) {
    }
  }
}

@Stateful
class StatefulEJBJakarta {
  public void method() {
    Runnable r = new Runnable() {

      public void run() {}
    };
    synchronized (this) {

    }
  }
}

@Singleton
class SingletonEJBJakarta {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    synchronized (this) {
    }
  }

  public synchronized void synchronizedMethod() {

  }
}

@MessageDriven
class MessageDrivenEJBJakarta {
  public void method() {
    Runnable r = new Runnable() {
      public void run() {}
    };
    synchronized (this) {
    }
  }
}
