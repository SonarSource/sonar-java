package checks;

public class SwitchRedundantKeywordCheckSample {

  int switchExpression(String mode) {
    int nonCompliant = switch (mode) {
      case "a" -> {

        yield 1;

      }

      default -> {
        yield 2;
      }
    };

    int compliant1 = switch (mode) {
      case "a" -> 1;
      case "b" -> {
        doSomethingElse();
        yield 1;
      }
      default -> 2;
    };


    int compliant2 = switch (mode) {
      case "a": { yield 1; }
      default: {
        yield 2;
      }
    };

    int compliant3 = switch (mode) {
      case "a":
        yield 1;
      default:
        yield 2;
    };

    return nonCompliant + compliant1 + compliant2 + compliant3;
  }


  int switchStatement(String mode) {
    int result = 0;

    switch (mode) {
      case "a" -> {
        result = 1;
      }
      case "d" -> {
        throw new IllegalArgumentException();
      }
      case "a1" -> {
        mode = "";
        result = 1;
      }
      case "b" -> {
        if (mode.equals("b")) {
          doSomethingElse();
        }
      }
      case "c" -> {
        return 1;
      }
      default -> doSomethingElse();
    }

    switch (mode) {
      case "a" -> {

        result = 1;
        break;

      }

      case "b" -> {
        result = 2;
        break;
      }
      default -> {
        doSomethingElse();
        result = 3;
        break;

      }
    }

    my_for:
    for (int i = 0; i < 10; i++) {
      switch (i) {
        case 9 -> {
          System.out.println("Hello");
          break my_for;
        }
        default -> System.out.println("Splash!");
      }
    }

    switch (mode) {
      case "a" -> result = 1;
      case "b" -> {

        result = 2;
      }

      case "c" -> {
      }
      default -> {
        doSomethingElse();
        result = 2;
      }
    }


    switch (mode) {
      case "a": { result = 1; break; }
      case "b": {
        result = 2;
        break;
      }
      default: {
        doSomethingElse();
        result = 3;
        break;
      }
    }

    switch (mode) {
      case "a": result = 1; break;
      case "b":
        result = 2;
        break;
      default:
        doSomethingElse();
        result = 3;
        break;
    }

    switch (mode) {
      case "a": result = 1;
      default: {
        doSomethingElse();
        result = 2;
      }
    }
    return result;
  }

  private void doSomethingElse() {
  }
}
