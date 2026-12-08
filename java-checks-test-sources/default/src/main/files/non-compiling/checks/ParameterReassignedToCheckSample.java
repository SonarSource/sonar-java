import java.util.function.Supplier;

class A {

  public String foo(int dt, String myString) {
    dt = 1;
    myString = switch (dt) {
      case 1 -> {
        yield myString + "";
      }
      default -> null;
    };
    return myString;
  }

  public String foo3(int dt, String myString) {
    dt = 1;
    myString = switch (dt) {
      case 1 -> {
        yield "";
      }
      default -> null;
    };
    return myString;
  }

  public String foo2(int dt, String myString2) {
    String str = switch (dt) {
      case 1 -> {
        try {
          yield myString2 + "";
        } catch (Exception e) {
          yield "Exc";
        }
      }
      default -> null;
    };
  }
  public void f() {
  }
  abstract void method();
  public void f(int a) {
    a = 0;

    a += 1;
    int b = a;

    try {
    } catch (Exception e) {
      e = new RuntimeException();

      int b = 0;
      b = 0;
    }

    int e;
    e = 0;
    this.a = 0;
  }

  public void f(int[] a) {
    a[0] = 0;
  }

  public A(int field) {
    field = field;
  }

  public void f(int a) {
    a++;
    ++a;
    a--;
    --a;
    int b = 0;
    b++;
    this.a++;
  }
  @Annotation(param="value") //raise issue because this param is considered as a reassignment of method parameter.
  void foo(String param) {}

  void meth() {
    try {
    } catch (Exception e) {
      e = new RuntimeException();
      throw e;
    }
    while (someBool) {
      try {
      } catch (Exception e) {
        e.printStackTrace();
        e = new RuntimeException();
        break;
      }
    }
  }

  void forLoops(java.util.List<String> list) {
    for (String s : list) {
      s = "";
    }
    for (String s1 : list) {
      System.out.println(s1);
      s1 = "";
    }
    for (String s : list) {
      Supplier o = () -> new Object();
      s = "";
    }
    for (String s3 : list) {
      Supplier o = () -> s3.length();
      s3 = "";
    }
  }

  Object o = () -> {
    try {
      return null;
    } catch (Exception e) {
      e = new Exception(); // false negative, not defined within a method
      throw e;
    }
  };
}
