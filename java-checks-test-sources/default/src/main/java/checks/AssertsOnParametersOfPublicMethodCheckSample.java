package checks;

class S4274_A {

  public void setPrice(int price1) {
    assert price1 >= 0 && price1 <= 10000;

  }

  public int getPrice(int a) {
    int price2 = 10;
    assert price2 >= 0 && price2 <= 10000;
    return 0;
  }

  public void setPrice1(int price3) {
    if (true) {
      assert price3 > 1000;
    }
  }

  private void setPrice2(int price4) {
    assert price4 >= 0 && price4 <= 10000;
  }

  public void foo(Object a) {
    new S4274_B() {
      void Bar() {
        assert a != null;
      }
    };
    if (a != null) {
      // ...
    }

    assert getPrice(5) > 1;
    assert getPrice(5) > 1 || a != null;

  }
}

class S4274_B {

  public void foo(int a) {
    new Thread() {
      public void run() {
        assert a > 0;
        System.out.println("blah");
      }
    }.start();
  }
}

class S4274_C {

  public S4274_C(int c) {
    assert c > 0;
    // ...
  }

  public synchronized void put(String a, String b) {
    assert ((a != null) && (b != null));
    assert (find1(a) == null);
  }

  public synchronized Integer find1(String a) {
    assert (a != null);
    return 0;
  }

  private static class D {

    public D(int a) {
      assert a > 0;

    }
  }
}
