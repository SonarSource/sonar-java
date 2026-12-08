package checks;

class StaticFieldUpdateInConstructorCheckSample {
  String field;
  static String staticField;

  static String[] words = {"yolo", "fun"};
  static int value = 14;

  StaticFieldUpdateInConstructorCheckSample() {
    field = "world";
    staticField = "hello";

    StaticFieldUpdateInConstructorCheckSample.staticField = "again";

    words[0] = "noFun";


    value = 42;


    value += 1;


    String var = "boom";
    field = staticField = var = "why so mean, java";


    value++;

    getA().field = "beer";
    getA().staticField = "garden";

    (StaticFieldUpdateInConstructorCheckSample.staticField) = "hello";
    (words)[1] = "polo";

    StaticFieldUpdateInConstructorCheckSample.values()[1] = 14;

    synchronized (new Object()) {
      field = "reworld";
    }
  }

  static StaticFieldUpdateInConstructorCheckSample getA() {
    return null;
  }

  static int[] values() {
    return null;
  }

}
