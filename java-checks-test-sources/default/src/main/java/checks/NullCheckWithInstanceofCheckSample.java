package checks;

import java.util.Map;
import java.util.Map.Entry;

class NullCheckWithInstanceofCheckSample {
  private Integer a = 0;
  Object c = new A();

  private A getObject(A a) {
    return a;
  }

  void foo1(Object x) {
    if (x != null && x instanceof A) {

    }
    if (x instanceof A) {
    }
    if (x == null || !(x instanceof A)) {
    }
    if (x instanceof A || x == null) {
    }
    if (!(x instanceof A) || x == null) {

    }
    if (getObject((A) c) instanceof A) {
    }
    if (getObject((A) c) instanceof A && getObject((A) c) != null) {
    }

    // coverage
    NullCheckWithInstanceofCheckSample alpha = new NullCheckWithInstanceofCheckSample();
    if (alpha.a != null && !(alpha instanceof NullCheckWithInstanceofCheckSample)) {
    }
    if (alpha.a == null && (alpha instanceof NullCheckWithInstanceofCheckSample)) {
    }
    if (alpha.a == 1 && (alpha instanceof NullCheckWithInstanceofCheckSample)) {
    }
  }

  void foo2(NullCheckWithInstanceofCheckSample a) {
    if (a.c == null || a.c instanceof NullCheckWithInstanceofCheckSample) {
    } else if (a.c != null) {
    } else if (a != null && a.c instanceof NullCheckWithInstanceofCheckSample) {
    } else if (null != a && a instanceof NullCheckWithInstanceofCheckSample) {
    } else if (null == a || !(a instanceof NullCheckWithInstanceofCheckSample)) {

    } else if (a.c != null && a.c instanceof NullCheckWithInstanceofCheckSample) {
    }
    while (a != null && a instanceof NullCheckWithInstanceofCheckSample) {
      // ...
    }
  }

  void foo3(NullCheckWithInstanceofCheckSample a) {
    new Thread() {
      @Override
      public void run() {
        if (a != null && a instanceof NullCheckWithInstanceofCheckSample) {
          System.out.println("blah");
        }
      }
    }.start();
  }

  public boolean foo4(Object obj) {
    if (obj instanceof Entry) {
      Entry<?, ?> entry = (Entry<?, ?>) obj;
      return entry.getKey() != null
        && entry.getValue() instanceof Map
        && entry.toString() != null;
    }
    return false;
  }

  private static class A { }
}
