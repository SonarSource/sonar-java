package checks;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

class TryWithResourcesCheckSample {
  String readerFactoryNonCompliant(String sequence) throws IOException {
    char[] buf = new char[1024];
    Reader reader = null;
    try {

      reader = Reader.of(sequence);

      reader.read(buf, 0, buf.length);
    } catch (IOException e) {
      throw new RuntimeException(e);
    } finally {
      if (reader != null) {
        reader.close();
      }
    }
    return String.valueOf(buf);
  }

  String readerFactoryCompliant(String sequence) {
    char[] buf = new char[1024];
    try (Reader reader = Reader.of(sequence)) {
      reader.read(buf, 0, buf.length);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
    return String.valueOf(buf);
  }

  String foo(String fileName) {
    FileReader fr = null;
    BufferedReader br = null;
    try {

      fr = new FileReader(fileName);

      br = new BufferedReader(fr);

      return br.readLine();
    } catch (Exception e) {
    } finally {
      if (br != null) {
        try {
          br.close();
        } catch (IOException e) {
        }
      }
      if (fr != null) {
        try {
          br.close();
        } catch (IOException e) {
        }
      }
    }
    try {
      fr = new FileReader(fileName);
    } catch (Exception e) {

    }
    try (
      FileReader fr2 = new FileReader(fileName);
      BufferedReader br2 = new BufferedReader(fr)) {
      return br.readLine();
    } catch (Exception e) {
    }
    return null;
  }

  void newJustBeforeTryStatement() {
    Auto a1 = new Auto();

    Auto a2 = new Auto();

    try {

      a1.doSomething();
    } finally {
      a1.close();
      a2.close();
    }
  }

  void newJustBeforeAndAfterTryStatement() {
    Auto a1 = null;
    Auto a2 = new Auto();

    try {

      a1 = new Auto();

      a1.doSomething();
    } finally {
      a1.close();
      a2.close();
    }
  }

  void methodBetweenNewAndTry() {
    Auto a = new Auto();
    a.doSomething();
    try {
      a.doSomething();
    } finally {
      a.close();
    }
  }

  class B {
  }

  void unknownNewBetweenNewAndTry() {
    Auto a = new Auto();
    B b = new B();
    try {
      a.doSomething();
    } finally {
      a.close();
    }
  }

  Auto passThrough(Auto a) {
    return a;
  }

  void newInsideMethodInvocation() {
    Auto a = passThrough(new Auto());
    try {
      a.doSomething();
    } finally {
      a.close();
    }
  }

  void newJustBeforeTryWithResource() {
    Auto a1 = new Auto();
    try (Auto a2 = new Auto()) {
      a1.doSomething();
    } finally {
      a1.close();
    }
  }

  void enclosedTryWithFinallyStatements() {
    Auto a1 = new Auto();

    try {

      a1.doSomething();
      Auto a2 = new Auto();

      try {
        a2.doSomething();
      } finally {
        a2.close();
      }
    } finally {
      a1.close();
    }
  }

  void enclosedTryStatements() {
    Auto a1 = new Auto();

    try {

      a1.doSomething();
      Auto a2 = new Auto();

      try {
        a2.doSomething();
        a2.close();
      } catch (Exception e) {
      }
    } finally {
      a1.close();
    }
  }

  void method_with_while_continue(boolean a) {
    while (a) {
      new java.io.BufferedInputStream(null, 4096);
      try {
      } finally {
        continue;
      }
    }
  }

  static class Auto implements AutoCloseable {
    public void doSomething() {
    }

    @Override
    public void close() {
    }
  }

}
