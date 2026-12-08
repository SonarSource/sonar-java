package checks;

class UselessMathematicalComparisonCheckSample {

  static final int CONSTANT_200 = 200;

  void byteComparisons(byte b) {
    if (b > 200) {}

    if (b > 127) {}
    if (b >= 128) {}
    if (b < -200) {}
    if (b < -128) {}
    if (b <= -129) {}
    if (b == 200) {}
    if (b == -200) {}

    if (b < 200) {}
    if (b <= 127) {}
    if (b >= -128) {}
    if (b >= -200) {}
    if (b > -129) {}
    if (b != 200) {}

    if (b > 100) {}
    if (b < -100) {}
    if (b == 0) {}
    if (b <= 126) {}
  }

  void shortComparisons(short s) {
    if (s > 40000) {}
    if (s >= 32768) {}
    if (s < -32769) {}
    if (s <= -32769) {}
    if (s == 40000) {}

    if (s < 32768) {}
    if (s <= 32767) {}
    if (s >= -32768) {}
    if (s != 40000) {}

    if (s > 30000) {}
    if (s < -30000) {}
  }

  void charComparisons(char c) {
    if (c < 0) {}
    if (c > 65535) {}
    if (c >= 65536) {}
    if (c < -1) {}
    if (c == -1) {}
    if (c == 65536) {}

    if (c >= 0) {}
    if (c <= 65535) {}
    if (c != -1) {}

    if (c > 1000) {}
    if (c < 60000) {}
  }

  void intComparisons(int i) {
    if (i > 2147483648L) {}
    if (i >= 2147483648L) {}
    if (i < -2147483649L) {}
    if (i == 2147483648L) {}

    if (i < 2147483648L) {}
    if (i <= 2147483647L) {}
    if (i >= -2147483648L) {}
    if (i != 2147483648L) {}

    if (i > 1000000) {}
    if (i < -1000000) {}
  }

  void reversedOperands(byte b) {
    if (200 < b) {}
    if (200 <= b) {}
    if (-200 > b) {}
    if (200 > b) {}
    if (200 >= b) {}
    if (200 == b) {}
    if (200 != b) {}

    if (100 == b) {}
    if (100 != b) {}
    if (100 < b) {}
    if (-100 > b) {}
  }

  void longVariable(long l) {
    if (l > 9223372036854775807L) {}
    if (l >= Long.MIN_VALUE) {}
    if (l < Long.MIN_VALUE) {}

    if (l > 2147483648L) {}
    if (l < -2147483649L) {}
    if (l != 9223372036854775807L) {}
  }

  void integralVariableAgainstFloatingConstant(byte b, int i, long l) {
    if (b > 200.5) {}
    if (b <= -128.5) {}
    if (b < 127.5) {}
    if (i > 1e10) {}
    if (l > 1e30) {}
    if (l < 1e30) {}

    if (b > Float.MAX_VALUE) {}

    if (b > 126.5) {}
    if (b == 100.0) {}
    if (i > 1e5) {}
    if (l > 1e18) {}
    if (b > Double.NaN) {}
  }

  void boxedVariable(Integer boxed, Byte boxedByte) {
    if (boxed == 5) {}
    if (boxedByte > 200) {}
  }

  // A float or double variable can hold +/-Infinity, so nothing can be concluded from the finite range of the
  // type: "f > 1e40" is true when f is +Infinity. Equality would be decidable, but every equality test on a
  // float or double is already reported by S1244, so floating-point variables are out of scope entirely.
  void floatVariable(float f) {
    if (f > 1e40) {}
    if (f < 1e40) {}
    if (f > Float.MAX_VALUE) {}
    if (f == 1e40) {}
    if (f != 1e40) {}
    if (f == Double.MAX_VALUE) {}
    if (f > 1000000) {}
  }

  void doubleVariable(double d) {
    if (d > 1000000) {}
    if (d > Double.MAX_VALUE) {}
    if (d == Double.POSITIVE_INFINITY) {}
  }

  void reversedFloatingOperands(byte b, float f) {
    if (200.5 < b) {}
    if (1e40 > f) {}
    if (1e40 == f) {}
  }

  void charAgainstNegativeZero(char c) {
    if (c < -0.0) {}
    if (c == -0.0) {}
  }

  void intVariableWithinRange(int b) {
    if (b > 200) {}
  }

  void parenthesizedExpressions(byte b) {
    if ((b) > 200) {}
    if (b > (200)) {}
  }

  void constantExpressions(byte b) {
    if (b > CONSTANT_200) {}
    if (b > 127 + 1) {}
    if (b > 100 * 3) {}
    if (b < -100 - 100) {}
    if (CONSTANT_200 - 100 > b) {}
    if (b > 100 + 1) {}
  }

  void hexConstantsWithSignBit(int i, long l) {
    // Hex int literals with the sign bit set represent valid negative int values.
    // 0xCAFEBABE = -889275714, 0xffffffff = -1, 0x80000000 = Integer.MIN_VALUE
    if (i == 0xCAFEBABE) {}
    if (i == 0xffffffff) {}
    if (i > 0x80000000) {}
    if (i != 0xDEADBEEF) {}
    if (i < 0xFF000000) {}
    if (i >= 0xFFFFFFFF) {}
    if (0xCAFEBABE > i) {}

    // Hex long literals compared to int - truly out of range (0xCAFEBABEL = 3405691582, 0xFFFFFFFFL = 4294967295)
    if (i > 0xCAFEBABEL) {}
    if (i == 0xFFFFFFFFL) {}

    // Hex int literals without sign bit - regular compliant cases
    if (i == 0x7FFFFFFF) {}
    if (i > 0x0CAFEBAB) {}

    // Hex long literals compared to long variable
    if (l == 0xCAFEBABEL) {}
    if (l > 0x7FFFFFFFL) {}
  }

  void octalAndBinaryConstantsWithSignBit(int i) {
    // Binary int literals with sign bit set
    if (i == 0b10000000_00000000_00000000_00000000) {}
    // Octal int literals with sign bit set
    if (i == 037777777777) {}
  }

  void twoVariables(byte a, byte b) {
    if (a > b) {}
  }

  void nonConstantExpression(byte b, int i) {
    if (b > i + 1) {}
  }
}
