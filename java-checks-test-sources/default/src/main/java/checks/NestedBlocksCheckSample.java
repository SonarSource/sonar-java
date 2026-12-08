package checks;

class NestedBlocksCheckSample {
  private void f(String s, boolean b) {
    if (false) {
      {

      }
    }

    {
      System.out.println();
    }

    while (b) {
    }

    do {
    } while (false);

    for (int i = 0; i < 42; i++) {
    }

    switch (s) {
      case "a": {
      }
      case "b": {
        break;
      }
      case "c": {
        doSomething();
      }
      case "d": {
        doSomething();
        break;
      }
      case "e": {
        doSomething();
        doSomething();
      }
      case "f": {
        doSomething();
        doSomething();
        break;
      }
      case "0":
    }

    switch (s) {
      case "a": {
        {
          System.out.println();
        }
      }
      case "b":
        {
          doSomething();
        }
        {
          doSomething();
          break;
        }
      case "b2":
        {
          doSomething();
        }
        {
          doSomething();
        }
        break;
      case "c":
        {
          doSomething();
        }
        break;
      case "d":
        {
          doSomething();
        }
        return;
      case "e":
        {
          doSomething();
        }
        doSomething();
    }
  }


  private void doSomething() {
  }

  {
    {
    }
  }

  static {
    {
    }
  }
}
