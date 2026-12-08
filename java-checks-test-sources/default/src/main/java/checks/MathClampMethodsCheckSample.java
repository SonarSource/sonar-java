package checks;

public class MathClampMethodsCheckSample {

  public void testNoncompliant(int min, int max, int value) {
    int clampedValueConditional1 = value > max ? max : value < min ? min : value;

    int clampedValueConditional2 = value < min ? min : value > max ? max : value;

    int clampedValueConditional4 = value > max ? max : Math.min(min, value);
    int clampedValueConditional5 = value < min ? Math.max(max, value) : value;
    int clampedValueConditional6 = value < min ? Math.max(max, value) : value > max ? max : value;
    int clampedValueConditional7 = value < min ? Math.max(max, value) : value < max ? value : max;

    int conditionalValue = value == max ? max : value;
    int conditionalValue2 = value > max ? max : value;

    int clampedValueMethodInvocation1 = Math.min(min, Math.max(max, value));

    int clampedValueMethodInvocation2 = Math.max(min, Math.min(max, value));

    int clampedValueMethodInvocation3 = Math.min(Math.min(min, value), max);
    int clampedValueMethodInvocation4 = Math.max(Math.max(min, value), min);

    int clampValueMethodInvocation5 = Math.min(Math.max(min, value), min > value ? min : value);
    int clampValueMethodInvocation6 = Math.max(Math.min(min, value), max < value ? max : value);
    int clampValueMethodInvocation7 = Math.min(max < value ? max : value, Math.min(min, value));
    int a = Math.max(min, Math.max(value, max));
    int maxValue = Math.max(Math.max(value, min), max);

    int nonClamped1 = Math.min(min, value);
    int nonClamped2 = Math.max(value, max);
    double rand = Math.random();
    int methodInvocation = getMin();
    double clamped = Double.min(min, Double.max(max, value));

    int clampedMath = Math.clamp(value, min, max);
  }

  private void testConditional(int min, int max, int value) {
    int a1 = value > max ? max : value < min ? min : value;
    int a2 = value > max ? max : value > min ? value : min;
    int a3 = value > max ? max : Math.max(min, value);

    int a4 = value > min ? value < max ? value : max : min;
    int a5 = value > min ? value > max ? max : value : min;
    int a6 = value > min ? Math.min(value, max) : min;

    // -------

    int a7 = value < min ? min : value > max ? max : value;
    int a8 = value < min ? min : value < max ? value : max;

    int a9 = value < min ? min : Math.min(max, value);

    int a10 = value < max ? value > min ? value : min : max;
    int a11 = value < max ? value < min ? min : value : max;

    int a12 = value < max ? Math.max(min, value) : max;

    int b1 = value > max ? max : value;
    int b2 = value > max ? value : value < min ? min : value;
    int b3 = value > max ? max : value > max ? value : max;

    int maxValue = value > min ? min : value > max ? max : value;

    int b4 = value > max ? max : (value < min ? min : value);

    // -----
    int c1 = max > value ? min > value ? min : value : max;
    int c2 = max > value ? min < value ? value : min : max;
    int c3 = max < value ? max : min > value ? min : value;
    int c4 = max < value ? max : min < value ? value : min;

    int c11 = max > value ? value > min ? value : min : max;
    int c12 = max > value ? value < min ? min : value : max;
    int c13 = max < value ? max : value > min ? value : min;
    int c14 = max < value ? max : value < min ? min : value;

    int c5 = min > value ? min : max > value ? value : max;
    int c6 = min > value ? min : max < value ? max : value;
    int c7 = min < value ? max > value ? value : max : min;
    int c8 = min < value ? max < value ? max : value : min;

    int c15 = min > value ? min : value > max ? max : value;
    int c16 = min > value ? min : value < max ? value : max;
    int c17 = min < value ? value > max ? max : value : min;
    int c18 = min < value ? value < max ? value : max : min;

    var testCases = new int[] {
      value > max ? max : (value < min ? min : value),
      max < value ? max : (value < min ? min : value),
      value <= max ? (value < min ? min : value) : max,
      max >= value ? (value < min ? min : value) : max,
      max >= value ? (min > value ? min : value) : max,
      max >= value ? (value >= min ? value : min) : max,
      value > max ? max : (min > value ? min : value),
      value > max ? max : (value >= min ? value : min),
      value > max ? max : (min <= value ? value : min)
    };

    int t1 = value > min ? value > max ? value : max : min; // Complaint - coverage
    int t2 = value > min ? value > max ? value : value : min; // Complaint - coverage
    int t3 = value > min ? value > max ? max : max : min; // Complaint - coverage

    int t4 = value > max ? max : value > min ? min : value; // Complaint - coverage
    int t5 = value > max ? max : value > min ? value : value; // Complaint - coverage
    int t6 = value > max ? max : value > min ? min : min; // Complaint - coverage
  }

  private int getMin() {
    return 0;
  }

}
