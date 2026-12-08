package checks;

abstract class RedundantCloseCheckSample {
  final MyCloseable mc3 = new MyCloseable();

  void foo(MyCloseable mc2) throws Exception {
    MyCloseable mc4 = new MyCloseable();

    try(
      // java 7
      MyCloseable mc1 = new MyCloseable();
      // java 9
      mc2; this.mc3) {

      mc1.close();

      mc2.close();
      mc3.close();

      mc4.close();
      getCloseable().close();

      getCloseable();
    }

    try {
      mc4.close();
    } catch (Exception e) {
      // do something
    }
  }

  void foo(java.io.FileOutputStream fos, java.io.File file) {

    try (java.io.PrintWriter writer = new java.io.PrintWriter(fos)) {
      String contents = file.getName();
      writer.write(contents);
      writer.flush();
      writer.close();
    }
  }

  abstract AutoCloseable getCloseable();

  static class MyCloseable implements AutoCloseable {
    @Override
    public void close() throws Exception {
      // do something
    }

    void foo() {
      try(MyCloseable mc = new MyCloseable()) {
        close();
      } catch (Exception e) {
        // do something
      }
    }
  }
}
