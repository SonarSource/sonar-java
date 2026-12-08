package checks;

public class RestrictedIdentifiersUsageCheckSample {

  void noncompliant() {
    String var = "var";

    var = "what is this?";

    String record = "record";

  }

  void yield(int i) {

    switch (i) {
      case 1:
        System.out.println(1);
      default:
        System.out.println(i - 1);
    }
  }

  void method(String var) {
    String myVariable = "var";
    String myRecord = "record";

    yield(3); // is allowed if Java version <= 12, otherwise won't compile
  }

  void metho1(String yield) {
  }

  void method2(String record) {
  }

  void record() {
  }

  void var() {
  }

  int minusOne(int i) {
    switch (i) {
      case 1:
        System.out.println(0);
      default:
        System.out.println(i - 1);
    }
    return i - 1;
  }

}
