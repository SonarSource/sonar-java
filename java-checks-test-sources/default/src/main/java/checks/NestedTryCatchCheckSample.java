package checks;

import java.io.Closeable;
import java.io.IOException;

class NestedTryCatchCheckSample {
  public void f() throws Exception {
    try {
    } finally {
    }

    try {
      try {
      } finally {
      }
    } catch (Exception e) {
    }

    try {
    } catch (Exception e) {
      try {
      } catch (Exception e1) {
      }
    }

    try {
    } catch (Exception e) {
      try {
      } finally {
      }
    }

    try {
    } catch (Exception e) {
      try {
      } catch (Exception e1) {
      }
    } finally {
      try {
      } catch (Exception e) {
      }
    }

    try {

      try {
      } catch (Exception e) {
      }

      try {
      } catch (Exception e) {
        try {


        } catch (Exception e1) {
        }
      }
    } catch (Exception e) {
    }

    try (Resource r = new Resource()) {
      try (Resource r2 = new Resource()) {
        try {
        } finally {
        }
      }
    }

    try {
      try {
      } catch (Exception e) {
      }
    } finally {
    }

    try {
      try{
        try (Resource r = new Resource()){
        }
      }catch (Exception e){}
    } catch (Exception e) {}
  }

  private static class Resource implements Closeable {
    @Override public void close() throws IOException { }
  }
}

class AnonymousClass {

  static {
    try {
      try {
      } catch (Exception e) {
      }
    } catch (Exception e) {
    }
  }

  void foo() {
    try {
      new AnonymousClass() {

        {
          try {
            try {
            } catch (Exception e) {
            }
          } catch (Exception e) {
          }
        }

        {
          try {
          } catch (Exception e) {
          }
        }

        @Override
        void foo() {
          try {
          } catch (Exception e) {
          }
        }

        @Override
        void bar() {
          try {
            try {
            } catch (Exception e) {
            }
          } catch (Exception e) {
          }
        }
      };
    } catch (Exception e) {
    }
  }

  void bar() { }
}

abstract class Lambda {

  String foo(java.util.Map<String, String> myMap, String key) throws MyException {
    try {
      return myMap.computeIfAbsent(key, k -> {
        try {
          return getValue(key);
        } catch (Exception e) {
          throw new MyRuntimeException();
        }
      });
    } catch (MyRuntimeException e) {
      throw new MyException();
    }
  }

  String bar(java.util.Map<String, String> myMap, String key) {
    return myMap.computeIfAbsent(key, k -> {
      try {
        try {
        } catch (Exception e) {
        }
      } catch (Exception e) {
      }
      return k;
    });
  }

  abstract String getValue(String s) throws Exception;
  private static class MyRuntimeException extends RuntimeException { }
  private static class MyException extends Exception { }
}
