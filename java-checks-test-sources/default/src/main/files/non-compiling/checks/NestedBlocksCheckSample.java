class NestedBlocksCheck {
  int switchInJava14(String mode) {
    int i = switch (mode) {
      case "a" -> {
        yield 1;
      }
      default -> {
        doSomethingElse();
        yield 2;
      }
    };

    int result = 0;

    switch (mode) {
      case "a" -> {
        result = 1;
        break;
      }
      default -> {
        doSomethingElse();
        result = 2;
        break;
      }
    };

    return i + switch (mode) {
      case "a":
      {
        yield 1;
      }
      case "b":
      {
        doSomethingElse();
      }
      yield 1;
      case "c":
      {
        doSomethingElse();
      }
      {
        doSomethingElse();
      }
      yield 1;
      default: {
        yield 2;
      }
    };
  }

  private void doSomethingElse() {
  }
}
