package checks;

class RedundantRangeCheckCheckSample {
  void testCompliant(int x, int y) {
    if (x >= 0) {
    }
    if (x >= 0 && y >= 5) {
    }
    if (x >= 0 || x >= 5) {
    }
    if (x == 0 && x == 5) {
    }
    if (x >= 0 && x <= 10) {
    }
    if (x > 0 && x < 10) {
    }
    if ((x >= 0) && (y >= 5)) {
    }
    boolean flag = true;
    if (flag && x > 0) {
    }
    if (x > 0 && flag) {
    }
    if (flag && x > 0 && x < 10) {
    }
  }

  void testNoncompliant(int x) {
    if (x >= 0 && x >= 5) {

      System.out.println(x);
    }

    if (x >= 5 && x >= 0) {

      System.out.println(x);
    }

    if (x > 0 && x >= 0) {

      System.out.println(x);
    }

    if (x >= 0 && x > 0) {

      System.out.println(x);
    }

    if (x <= 10 && x <= 5) {

      System.out.println(x);
    }

    if (x <= 5 && x <= 10) {

      System.out.println(x);
    }

    if (x < 10 && x < 5) {

      System.out.println(x);
    }

    if (x < 5 && x < 10) {

      System.out.println(x);
    }

    if (x >= 0 && x >= 5 && x >= 10) {
      System.out.println(x);
    }

    if ((x >= 0 && x >= 5) && x >= 10) {
      System.out.println(x);
    }

    if ((x >= 0) && (x >= 5)) {
      System.out.println(x);
    }
  }

  void testLiteralOnLeft(int x) {
    if (5 < x && 10 < x) {
      System.out.println(x);
    }

    if (0 <= x && 5 <= x) {
      System.out.println(x);
    }

    if (5 < x && x < 10) {
    }
  }

  void testIdenticalComparisons(int x) {
    if (x > 5 && x > 5) {
      System.out.println(x);
    }
  }

  void testLongLiterals(int x) {
    if (x >= 0L && x >= 5L) {
      System.out.println(x);
    }
  }

  void testSignedConstants(int x) {
    if (x >= -10 && x >= -5) {

      System.out.println(x);
    }
    if (x >= -5 && x >= -10) {

      System.out.println(x);
    }
    if (x <= +10 && x <= +5) {

      System.out.println(x);
    }
    if (x >= -10 && x >= 5) {

      System.out.println(x);
    }
  }

  void testEdgeCases(int x, int y, int min, int max) {
    if (x >= min && x >= max) {
    }
    if (getVal() >= 0 && getVal() >= 5) {
    }
    if (x >= 0 && y >= 0 && x >= 5) {
    }
  }

  void testMixedOperators(int x) {
    if (x > 5 && x >= 3) {
      System.out.println(x);
    }
    if (x >= 5 && x > 3) {
      System.out.println(x);
    }
    if (x < 5 && x <= 8) {
      System.out.println(x);
    }
    if (x <= 5 && x < 8) {
      System.out.println(x);
    }
  }

  void testSideEffects(int size) {
    if (size >= 0 && refresh() && size >= 5) {
    }
    if (size >= 0 && !refresh() && size >= 5) {
    }
    if (size++ > 3 && size >= 0) {
    }
    if (size >= 0 && size >= 5 && refresh()) {

    }
  }

  void testNonSyntacticallyIdentical(int x) {
    if (x >= 5 && 5 <= x) {
      System.out.println(x);
    }
  }

  boolean refresh() {
    return true;
  }

  int getVal() {
    return 0;
  }
}
