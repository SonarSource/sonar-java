package checks;

class Switch {
  public void f(String str, char ch) {
    switch (0) {
      case 0:
        break;
      case 1:
        break;
      foo:

      break;
      bar:
      break;
      case 2:
        int a = 0;
        break;
      default:
        break;
    }

    switch (str) {
      case "NEW":
      case "NEW_WITH_AT_LEAST_ONE_WORD": {
        newSwitch:
        switch (ch) {
          // Empty word
          case ',':
        }
      }
    }
  }
}
