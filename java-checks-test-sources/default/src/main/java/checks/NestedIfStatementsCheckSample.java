package checks;

class NestedIfStatementsCheckSample {
  private void f(int foo, boolean cond) {
    if (false) {
    }

    if (false) {
    }

    if (false) {
    }

    if (false) {
    }

    if (false) {
      if (true) {
      } else {
        if (false) {
          if (true) {

            if (false) {
            }
          } else if (true) {
          } else {
            if (false) {
            }
          }
        }
      }
    }

    if (false) {
    } else if (false) {
    } else if (false) {
    } else if (false) {
    } else if (false) {
    }

    if (false)
      if (false)
        if (false)
          if (true)
            System.out.println();

    if (false)
      if (false)
        if (false)
          if (false) System.out.println();
          else System.out.println();
        else System.out.println();
      else System.out.println();
    else System.out.println();

    for (int i = 0; i < 0; i++) {
      for (Object o: getObjects()) {
        while (cond) {

          for (int j = 0; i < 0; i++) {
          }

          for (Object p: getObjects()) {
          }

          while (cond) {
          }

          do {
          } while (false);

          if (false) {
          }

          switch (foo) {
          }

          try {
          } catch (Exception e) {
          }
        }
      }
    }
  }

  private Iterable<? extends Object> getObjects() {
    return null;
  }
}
