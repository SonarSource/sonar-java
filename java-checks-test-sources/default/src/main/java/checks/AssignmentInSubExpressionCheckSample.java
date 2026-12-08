package checks;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

abstract class AssignmentInSubExpressionCheckSample {

  int b, i, index, node;
  Integer plop, something;
  int[] foo, _stack;
  AssignmentInSubExpressionCheckSample obj;

  @interface MyAnnotation {
    String value();
  }

  AssignmentInSubExpressionCheckSample foo() {
    int a = 0;
    a = 0;
    System.out.println(a);
    System.out.println(a = 0);

    System.out.println(a += 0);

    System.out.println(a == 0);

    a = b = 0;
    a += foo[i];

    _stack[
           index = 0
           ] = node;

    while ((foo = bar()) != null) {
    }

    if ((plop = something) != null) {
    }

    if ((a = b = 0) != 1) {
    }

    while ((foo = bar()) == null) {
    }

    while ((foo = bar())[0] <= 0) {
    }

    while ((foo = bar())[0] < 0) {
    }

    while ((foo = bar())[0] >= 0) {
    }

    while ((foo = bar())[0] > 0) {
    }

    while ((obj = foo()).index != 0) {
    }

    while ((a += 0) > 42) {
    }

    i = a + 0;
    i = (a = bar()[0]) + 5;

    while (null != (foo = bar())) {
    }

    if ((a += b) > 0) {
    }

    return null;
  }

  boolean field;
  EventBus eventBus;

  @MyAnnotation(value = "toto")
  int[] bar() {
    eventBus.register(event -> field = !field);
    eventBus.register(event -> { field = !field; });
    eventBus.register(event -> { if(field = !field) return; });
    return null;
  }

  interface EventBus {
    void register(Consumer<Object> test);
  }

  void sonarJava1516() {
    Set<Integer> ids;
    while ((ids = getNextIds()).size() > 0) {
      defaultValue();
    }
  }

  abstract Set<Integer> getNextIds();

  void sonarJava1516_bis(List<Integer> ids) {
    Integer a;
    while (!ids.isEmpty()) {
      int x = (a = ids.remove(0)) + 5;
    }
  }

  int j, c, len;
  byte[] bresult;
  char[] lineBuffer;

  void sonarJava2193() {
    int i = j = 0;
    int l = i;
    int k = (l += 1);
    double a = b = c = defaultValue();
    byte[] result;
    result = (bresult = new byte[len]);
    char[] buf = lineBuffer = new char[128];
  }

  abstract int defaultValue();

  class SonarJava2821 {
    private Integer field = 0;

    void fun(List<Integer> list) {
      list.forEach(e -> field += e);
      list.forEach(e -> SonarJava2821.this.field &= e);
      list.forEach(e -> field = field + e);
    }
  }

  class java14 {
    private static final java.util.Random RAND = new java.util.Random();
    private int a;

    // equivalent version of 'bar', which do not raise issues
    void foo() {
      String temp;
      String temp2 = "";

      switch (RAND.nextInt(10)) {
        case 1 -> temp = "partial";
        case 2 -> temp = "whole";
        case 3, 5 -> temp = "none";
        case 7 -> {
          System.out.println(a = 0);
        }
        default -> {
          temp = "empty";
          temp2 = "default";
        }
      }
    }

    void bar() {
      String temp;
      String temp2 = "";

      switch (RAND.nextInt(5)) {
        case 1:
          temp = "partial";
          break;
        case 2:
          temp = "whole";
          break;
        case 3, 5:
          temp = "none";
          break;
        default:
          temp = "empty";
          temp2 = "default";
          break;
      }
    }

    private String b;
    void qix() {
      String s = switch (RAND.nextInt(10)) {
        case 1 -> b = "wrong assigment";
        case 2 -> {
          b = "valid assignment";
          yield "actual value being returned";
        }
        default -> "defautl value";
      };
    }
  }
}
