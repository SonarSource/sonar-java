package checks;

public class MathClampRangeCheckSample {
  void test(
    double d1, double d2, double d3,
    float f1, float f2, float f3,
    long l1, long l2, long l3,
    int i1, int i2, int i3) {

    Math.clamp(d1, d2, d3);
    Math.clamp(f1, f2, f3);
    Math.clamp(l1, l2, l3);
    Math.clamp(i1, i2, i3);

    Math.clamp(d1, 0.0d, 10.0d);
    Math.clamp(f1, 0.0f, 10.0f);
    Math.clamp(l1, 0L, 10L);
    Math.clamp(i1, 0, 10);

    // equals
    Math.clamp(d1, d2, d2);

    Math.clamp(f1, f1, f3);
    Math.clamp(l1, l2, l1);
    Math.clamp(i1, i2, i1);

    Math.clamp(d1, 5.0d, 5.0d);
    Math.clamp(5.0f, 5.0f, f3);
    Math.clamp(10L, l2, 10L);
    Math.clamp(10, l2, 10);

    Math.clamp(d1, (unknownValue() + 42) * 666, (unknownValue() + 42) * 666);

    // less than
    Math.clamp(i1, i2, i3);

    Math.clamp(l1, 10L, 0L);


    // fix@qf1 {{Swap "max" and "min" arguments}}



    Math.clamp(0, i2, 10);
    Math.clamp(10L, 0, l3);

    Math.clamp(d1, 10.0d, 0.0d); // FN limitation, ExpressionTree.asConstant() does not support "double"
    Math.clamp(0.0f, f2, 10.0f); // FN limitation, ExpressionTree.asConstant() does not support "float"
  }

  int unknownValue() {
    return hashCode();
  }
}
