package checks;

import java.io.FileInputStream;
import java.io.InputStream;

class IgnoredStreamReturnValueCheckSample {

  class A {
    public void foo() throws Exception {
      FileInputStream is = new FileInputStream("");
      byte[] buffer = new byte[1000];
      long skipValue = 12L;

      is.read(buffer);

      is.skip(skipValue);
      getInputStream().read(buffer);
      getInputStream().skip(skipValue);

      // return values are used
      int i;
      long l;
      i = is.read(buffer);
      l = is.skip(skipValue);

      // methods not overriding the skip/read from InputStream
      MyInputStream mis = new MyInputStream();
      mis.skip();
      mis.skip(true);
      mis.skip('c');
      mis.skip(0L, 0L);
      mis.read(0L);
      mis.read(buffer, null);
      mis.read(buffer, 0, 0);

      // same signature but no subtype of InputStream
      MyClass mc = new MyClass();
      mc.read(buffer);
      mc.skip(skipValue);
      read(buffer);
      skip(skipValue);
    }

    private InputStream getInputStream() throws Exception {
      return new FileInputStream("");
    }

    private int read(byte[] bytes) {
      return 0;
    }

    private long skip(long value) {
      return 0L;
    }
  }

  class MyClass {
    public int read(byte[] bytes) {
      return 0;
    }

    public long skip(long value) {
      return 0L;
    }
  }

  class MyInputStream extends InputStream {

    @Override
    public int read() {
      return 0;
    }

    public long read(byte[] bytes, Object o) {
      return 0L;
    }

    public int read(long value) {
      return 0;
    }

    public int skip() {
      return 0;
    }

    public boolean skip(boolean value) {
      return value;
    }

    public long skip(char value) {
      return 0L;
    }

    public long skip(long v1, long v2) {
      return 0L;
    }
  }
}
