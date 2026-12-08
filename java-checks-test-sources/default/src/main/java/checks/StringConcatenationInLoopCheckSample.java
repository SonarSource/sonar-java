package checks;

class StringConcatenationInLoopCheckSample {

  static class Inner {
    public String s1;
  }

  String field;

  void method(String[] array, java.util.List<Object> list) {
    String s = "";
    Inner inner = new Inner();
    int i = 0;
    for (; i < 10; i++) {
      s = i + " : " + s;
      s += i;
      inner.s1 = i + " : " + inner.s1;
    }
    for (Object j : list) {
      s = j + " : " + s;
    }
    do {
      s = i + " : " + s;
    } while (i < 20);
    while (i < 20) {
      s = i + " : " + s;
      inner.s1 = i + inner.s1 + " : ";
      s = ((s + " : "));
      inner = new Inner();
      i = i + 1;
      s = i + ":";
      inner.s1 = i + ":";
    }
    s += "a" + "b";
    s = s + "a" + "b";
    for (int j = 0; j < 10; j++) {
      MyObject myObject = new MyObject();
      myObject.stringProperty = "a" + "b";
      myObject.stringProperty += "a";
      MyObject.newInstance().stringProperty = "a" + "b";
      MyObject.newInstance().stringProperty += "b";
      MyObject.newInstance().stringProperty = "b" + MyObject.newInstance().stringProperty;
    }
    for (int j=0; j < array.length; j++) {
      array[i] = "a" + array[i];
      foo()[i].field = "a" + array[j];
    }
  }

  StringConcatenationInLoopCheckSample[] foo() {
    return new StringConcatenationInLoopCheckSample[0];
  }

  static class MyObject {
    String stringProperty;

    static MyObject newInstance() {
      return new MyObject();
    }
  }

  void foo(StringConcatenationInLoopCheckSample p, Object o) {
    while (true) {
      (this).field += "abc";

      (p = this).field += "abc"; // not supported... unclear how to handle it
      ((StringConcatenationInLoopCheckSample) o).field += "abc"; // not supported... unclear how to handle it
    }
  }
}
