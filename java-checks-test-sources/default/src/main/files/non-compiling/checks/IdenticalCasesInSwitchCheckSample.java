package checks;

class IdenticalCasesInSwitchCheckSample {
  void foo(WeekendDay weekendDay){
    int i = switch (weekendDay) {
      case SATURDAY:

        trivial();
        yield 1;
      case SUNDAY:

        trivial();
        yield 1;
    };

    int j = switch (weekendDay) {
      case SATURDAY -> {
        trivial();
        yield 1;
      }
      case SUNDAY -> {
        trivial();
        yield 1;
      }
    };

    int k = switch (weekendDay) {
      case SATURDAY:
        f(1);
        yield 1;
      case SUNDAY:
        f(2);
        yield 1;
    };

    int l = switch (1) {
      case 1:
        trivial();
        yield 1;
      case 2:
        trivial();
        yield 1;
      default:
        trivial();
        yield 1;
    };
  }

  private void trivial() {
  }

  private void f(int i) {
  }

  public enum WeekendDay {
    SATURDAY, SUNDAY
  }

}
