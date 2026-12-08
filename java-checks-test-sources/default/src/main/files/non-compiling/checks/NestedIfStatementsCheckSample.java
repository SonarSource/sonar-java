class NestedSwitchStatementCheck {
  void switchExpressions(int i, boolean cond) {
    int j = switch (i) {
      case 1: {
        if (cond) {
          switch (i) {
            case 1 -> {
              if (false) {
              }
            }
          }
        }
        yield 1;
      }
      default:
        yield 2;
    };
  }
}
