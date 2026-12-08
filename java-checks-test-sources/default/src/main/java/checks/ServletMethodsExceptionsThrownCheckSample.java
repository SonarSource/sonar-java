package checks;

import io.vavr.control.Try;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.net.InetAddress;
import java.util.function.Consumer;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import play.Logger;

// @formatter:off


class SONARJAVA4603 extends HttpServlet {
  public void doGetSafely(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    handleGetRequest(req, resp);
  }

  protected void handleGetRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
  }
}

// http://localhost:9090/securityapp/s1989/noncompliantvavr
@WebServlet(urlPatterns = "/s1989/noncompliantvavr")
class S1989noncompliantvavr extends HttpServlet {

  @Override
  protected final void doGet(HttpServletRequest request, HttpServletResponse response) {

    Try.run(() -> {
      // let's try to raise an exception
    });

    Try.run(() -> {
      // let's try to raise an exception
    }).isEmpty();

    Try.runRunnable(() -> {
      // let's try to raise an exception
    });

    Try.runRunnable(() -> {
      // let's try to raise an exception
    }).isEmpty();
  }
}

// http://localhost:9090/securityapp/s1989/compliantvavr
@WebServlet(urlPatterns = "/s1989/compliantvavr")
class S1989compliantvavr extends HttpServlet {

  @Override
  protected final void doGet(HttpServletRequest request, HttpServletResponse response) {
    final Consumer<Throwable> logError = x -> Logger.error("hey"+x.getMessage(), x);
    Try.run(() -> {
      // let's try to raise an exception
    }).onFailure(logError);

    Try.runRunnable(() -> {
      // let's try to raise an exception
    }).onFailure(logError);

    Try.of(() -> {
      // let's try to raise an exception
      return null;
    });
  }
}

class ServletMethodsExceptionsThrownCheckSample extends HttpServlet {

  private static boolean var = staticMethod();

  private static boolean staticMethod() { return true; }

  public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
    String ip = request.getRemoteAddr();
    InetAddress addr = InetAddress.getByName(ip);

    try {
      addr = InetAddress.getByName(ip);
    } catch (IllegalArgumentException e) {
      throw e;

    } catch (Exception e) {
      throw e;
    }
    staticMethod();
  }

  public void foo(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException, NamingException {
    String ip = request.getRemoteAddr();
    InetAddress addr = InetAddress.getByName(ip);
  }

  public void doPost(HttpServletRequest request, HttpServletResponse response) {
    throw new IllegalStateException("bla");
  }
  public void bar(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
    throw new IllegalStateException("bla");
  }

  protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    try {
      foo(request, response);

    } catch (NamingException ne) {
      throw new ServletException(ne);
    }
  }
}


class JakartaServletMethodsExceptionsThrownCheckSample extends jakarta.servlet.http.HttpServlet {

  private static boolean var = staticMethod();

  private static boolean staticMethod() { return true; }

  public void doGet(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws IOException {
    String ip = request.getRemoteAddr();
    InetAddress addr = InetAddress.getByName(ip);

    try {
      addr = InetAddress.getByName(ip);
    } catch (IllegalArgumentException e) {
      throw e;

    } catch (Exception e) {
      throw e;
    }
    staticMethod();
  }

  public void foo(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws IOException, jakarta.servlet.ServletException, NamingException {
    String ip = request.getRemoteAddr();
    InetAddress addr = InetAddress.getByName(ip);
  }

  public void doPost(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {
    throw new IllegalStateException("bla");
  }
  public void bar(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws IOException, jakarta.servlet.ServletException {
    throw new IllegalStateException("bla");
  }

  protected void doPut(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws jakarta.servlet.ServletException, IOException {
    try {
      foo(request, response);

    } catch (NamingException ne) {
      throw new jakarta.servlet.ServletException(ne);
    }
  }
}

// @formatter:on

class ShouldNotRaiseIfOuterTryCatchesException extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) {
    try (Writer writer = response.getWriter()) {
      try {
      } catch (ArrayIndexOutOfBoundsException e) {
      }

      // This is a regression test:
      // There used to be an FP here because the handling of the inner catch erased the information about the outer one.
      // There is no issue here, because the IOException thrown by the method below is caught by the outer try-catch
      writer.write("Just writing stuff.");
    } catch (IOException e) {
    }
  }
}

class ShouldHandleNestedTryCatchConstructs {
  static class ShouldDetectUncaughtExceptionInDoublyNestedTryCatch extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
      try {
        try {
          throwIOException();
        } catch (ArrayIndexOutOfBoundsException e) {
        }
      } catch (IllegalArgumentException e) {
      }
    }
  }

  static class ShouldNotRaiseForCaughtExceptionInDoublyNestedTryCatch extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) {
      try {
        try {
          throwIOException();
        } catch (ArrayIndexOutOfBoundsException e) {
        }
      } catch (IOException e) {
      }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) {
      try {
        try {
          throwIOException();
        } catch (IOException e) {
        }
      } catch (ArrayIndexOutOfBoundsException e) {
      }
    }
  }

  static class ShouldDetectUncaughtExceptionIfTryCatchIsOnLowerLevel extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
      try {
        throwIOException();
      } catch (IOException e) {
      }

      throwIOException();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
      throwIOException();

      try {
        throwIOException();
      } catch (IOException e) {
      }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
      try {
        throwIOException();

        try {
          throwIOException();
        } catch (IOException e) {
        }
      } catch (ArrayIndexOutOfBoundsException e) {

      }
    }
  }

  static class ShouldDetectForMixedExceptions extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
      try {
        try {
          throwIOException();
          throwServletException();
        } catch (IOException e) {

        }

        throwIOException();
      } catch (ServletException e) {

      }
    }
  }

  static class ShouldDetectAcrossTryWithResources extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
      try {
        throwServletException();
        try (OutputStream stream = new ByteArrayOutputStream()) {
          stream.write(42);
        }
      } catch (ServletException e) {

      }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
      try {
        try (OutputStream stream = new ByteArrayOutputStream()) {
          stream.write(42);
        }
      } catch (IOException e) {

      }
    }

    @Override
    protected void doHead(HttpServletRequest req, HttpServletResponse resp) throws IOException {
      try (OutputStream stream = new ByteArrayOutputStream()) {
        try {
          stream.write(42);
        } catch (IOException e) {

        }
      }
    }
  }

  private static void throwIOException() throws IOException {
    throw new IOException();
  }

  private static void throwServletException() throws ServletException {
    throw new ServletException();
  }
}

class ShouldHandleMultipleCatchBlocksInSeries extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    try {
      throwIOException();
    } catch (IllegalArgumentException e) {

    } catch (IOException e) {

    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    try {
      throwIOException();
    } catch (IllegalArgumentException e) {

    } catch (IllegalStateException e) {

    }
  }

  private static void throwIOException() throws IOException {
    throw new IOException();
  }
}
