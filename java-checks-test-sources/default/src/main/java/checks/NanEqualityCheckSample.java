package checks;

import static java.lang.Double.NaN;

class NanEqualityCheckSample {

  void noncompliantDoubleNaN() {
    double result = Math.sqrt(-1);
    if (result == Double.NaN) { }

    if (result != Double.NaN) { }

  }

  void noncompliantFloatNaN() {
    float value = 0.0f / 0.0f;
    if (value == Float.NaN) { }

    if (value != Float.NaN) { }

  }

  void noncompliantReversedOperandOrder() {
    double result = 0.0;
    if (Double.NaN == result) { }

    if (Double.NaN != result) { }

  }

  void noncompliantNaNComparedToItself() {
    if (Double.NaN == Double.NaN) { }

  }

  void noncompliantInExpressions() {
    double x = 1.0;
    boolean isNan = x == Double.NaN;

    boolean notNan = x != Double.NaN;

    String s = x != Double.NaN ? "valid" : "invalid";

  }

  boolean noncompliantInReturn(double x) {
    return x == Double.NaN;

  }

  void noncompliantWithParentheses(double x) {
    if (x == (Double.NaN)) { }

    if ((x) == Double.NaN) { }

  }

  void compliantIsNaN() {
    double result = Math.sqrt(-1);
    if (Double.isNaN(result)) { }
    if (!Double.isNaN(result)) { }
  }

  void compliantFloatIsNaN() {
    float value = 0.0f / 0.0f;
    if (Float.isNaN(value)) { }
  }

  void compliantRegularComparisons() {
    double a = 1.0;
    double b = 2.0;
    if (a == b) { }
    if (a == 0.0) { }
    if (a == Double.POSITIVE_INFINITY) { }
    if (a == Double.MAX_VALUE) { }
  }

  void compliantInstanceIsNaN() {
    Double d = Double.valueOf(1.0);
    if (d.isNaN()) { }
  }

  void noncompliantStaticImportNaN() {
    double x = 1.0;
    if (x == NaN) { }

    if (NaN == x) { }

    if (x != NaN) { }

  }

  void compliantCustomNaN() {
    CustomClass c = new CustomClass();
    if (c.value == CustomClass.NaN) { }
  }

  void compliantLocalVariableNaN() {
    double NaN = -1.0;
    double x = 1.0;
    if (x == NaN) { }
  }

  void compliantEqualsOnDoubles() {
    Double a = 1.0;
    Double b = Double.NaN;
    if (a.equals(b)) { }
    if (a.equals(Double.NaN)) { }
    if (Double.valueOf(1.0).equals(Double.NaN)) { }
    if (a.equals(0.0)) { }
  }

  void compliantEqualsOnFloats() {
    Float a = 1.0f;
    Float b = Float.NaN;
    if (a.equals(b)) { }
    if (a.equals(Float.NaN)) { }
  }

  void compliantComparisonOperatorsWithNaN() {
    double x = 1.0;
    if (x > Double.NaN) { }
    if (x >= Double.NaN) { }
    if (x < Double.NaN) { }
    if (x <= Double.NaN) { }
    if (Double.NaN > x) { }
    if (Double.NaN >= x) { }
    if (Double.NaN < x) { }
    if (Double.NaN <= x) { }
  }

  void compliantComparisonOperatorsWithFloatNaN() {
    float x = 1.0f;
    if (x > Float.NaN) { }
    if (x >= Float.NaN) { }
    if (x < Float.NaN) { }
    if (x <= Float.NaN) { }
  }

  static class CustomClass {
    static final double NaN = -1.0;
    double value;
  }

}
