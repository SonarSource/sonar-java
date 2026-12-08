package checks;

import io.restassured.exception.PathException;

import java.util.List;

import java.util.function.Supplier;

public class ReplaceUnusedExceptionParameterWithUnnamedPatternCheckSample {
  public void simpleNonCompliant() {

    List<String> elements = List.of();
    int value = 0;
    try {
      var elem = elements.get(10);
      value = Integer.parseInt(elem);
    } catch (NumberFormatException nfe) {

      //                           fix@qf1 {{Replace "nfe" with "_"}}

      System.err.println("Wrong number format");
    } catch (IndexOutOfBoundsException ioob) {

      //                               fix@qf2 {{Replace "ioob" with "_"}}

      System.err.println("No such element");
    }
  }

  public void simpleCompliant() {
    List<String> elements = List.of();
    int value = 0;
    try {
      var elem = elements.get(10);
      value = Integer.parseInt(elem);
    } catch (NumberFormatException _) {
      System.err.println("Wrong number format");
    } catch (IndexOutOfBoundsException _) {
      System.err.println("No such element");
    }
  }

  public void severalExceptionNonCompliant() {
    try {

    } catch (NumberFormatException | IndexOutOfBoundsException e) {

    } catch (PathException | ClassCastException e) {

    }
  }

  public void severalExceptionCompliant() {
    try {

    } catch (NumberFormatException | IndexOutOfBoundsException _) {

    } catch ( PathException | ClassCastException _) {

    }
  }

  public void nestedExceptionNonCompliant() {
    try {
    } catch (IndexOutOfBoundsException e) {
      try {

      } catch (NumberFormatException k) {
        try {

        } catch (PathException _) {

        }
      }
    }
  }

  public void codeInsideCatchBlockNonCompliant() {
    try {
    } catch (Exception e) {
      int x = 0;
      foo(new RuntimeException());
      e();
    }
  }

  public void useExceptionCompliant() {
    try {
    } catch (Exception e) {
      var x = e;
    }

    try {
    } catch (Exception e) {
      foo(e);
    }

    try {
    } catch (Exception e) {
      throw e;
    }

    try {
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    try {
    } catch (Exception e) {
      var s = e.getStackTrace();
    }

    try {
    } catch (Exception e) {
      Supplier<Integer> s =() -> {
        var x = e;
        return 0;
      };
    }
  }

  public void foo(Exception e) {
  }

  public void e(){}

  public void raiseWhenInsideLambdaInUnresolvedMethod() {
    MyTask task = new MyTask();
    try {
      Integer.parseInt("x");
    } catch (NumberFormatException e) {
      task.run(() -> System.out.println(e.getMessage()));
    }
  }
}
