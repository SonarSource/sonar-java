package checks;

class S9395CheckSample {

  void variableInitialization() {
    int intVar = 100_000_000;
    long longVar = 100_000_000_000L;

    float f1 = intVar;

    float f2 = longVar;

    double d1 = longVar;


    double d2 = intVar;
    float f3 = (float) intVar;
    float f4 = (float) longVar;
    double d3 = (double) longVar;

    byte byteVar = 1;
    short shortVar = 1;
    char charVar = 'a';
    float f5 = byteVar;
    float f6 = shortVar;
    float f7 = charVar;
    double d4 = byteVar;
    double d5 = shortVar;

    float f8 = 42;
    float f9 = 16_777_216;
    float f10 = 16_777_217;

    float f11 = 3.14f;

    double d6 = 42L;
    double d7 = 9_007_199_254_740_992L;
    double d8 = 9_007_199_254_740_993L;


    float f12 = 0;

    long longLit = 100L;
    float f13 = longLit;
    float f14 = 100L;

    int intVal = 42;
    double d9 = intVal;
  }

  void assignment() {
    int intVar = 100_000_000;
    long longVar = 100_000_000_000L;

    float floatField;
    double doubleField;

    floatField = intVar;

    floatField = longVar;
    doubleField = longVar;
    doubleField = intVar;
    floatField = (float) intVar;
  }

  void compoundAssignment() {
    long longVar = 100_000_000_000L;
    int intVar = 100;
    float floatVar = 1.0f;
    double doubleVar = 1.0;

    floatVar += intVar;

    floatVar += longVar;
    doubleVar += longVar;
    doubleVar += intVar;
    floatVar += (float) intVar;

    floatVar -= longVar;
    floatVar *= intVar;
    doubleVar -= longVar;
  }

  void methodArguments(int intVar, long longVar) {
    takeFloat(intVar);

    takeFloat(longVar);
    takeDouble(longVar);
    takeDouble(intVar);
    takeFloat((float) intVar);
    takeFloat(42);
  }

  void takeFloat(float f) {}
  void takeDouble(double d) {}

  void constructorArguments(int intVar, long longVar) {
    new FloatHolder(intVar);

    new FloatHolder(longVar);
    new DoubleHolder(longVar);
    new DoubleHolder(intVar);
    new FloatHolder((float) intVar);
  }

  static class FloatHolder {
    FloatHolder(float f) {}
  }

  static class DoubleHolder {
    DoubleHolder(double d) {}
  }

  float returnIntAsFloat(int intVar) {
    return intVar;

  }

  float returnLongAsFloat(long longVar) {
    return longVar;
  }

  double returnLongAsDouble(long longVar) {
    return longVar;
  }

  double returnIntAsDouble(int intVar) {
    return intVar;
  }

  float returnExplicitCast(int intVar) {
    return (float) intVar;
  }

  float returnSmallLiteral() {
    return 42;
  }

  void ternaryExpression(boolean condition, int intA, int intB) {
    float f = condition ? intA : intB;

  }

  void parenthesizedExpression(int intVar) {
    float f = (intVar);

    float f2 = ((intVar));

  }

  void multipleParams(int intVar, long longVar) {
    takeTwoFloats(intVar, longVar);

  }

  void takeTwoFloats(float a, float b) {}

  void lambdaReturnDoesNotAffect(int intVar) {
    Runnable r = () -> {
      float f = intVar;
    };
  }

  void intArithmeticToFloat(int a, int b, long c) {
    float f1 = a + b;
    float f2 = a / b;
    float f3 = a * b;
    double d1 = c - a;
    float f4 = (a / b);

    float f5 = a % b;

    float f6 = (float) a / b;
  }

  float field;

  void intArithmeticNotReportedByS2184(int a, int b, long c, float fv, double dv) {
    float f1 = (a * b);

    float f2 = ((a + b));

    fv = (a - b);

    fv += a * b;

    dv -= c + a;

    fv += a / b;
    fv *= (a / b);
    field = a / b;
    takeFloatVarargs(a * b, "x", "y");

    takeFloatVarargs(a / b);

    takeFloatVarargs(a * b, "x");
    takeFloat((a * b));

    takeFloat(a * b);
  }

  float returnParenthesizedArithmetic(int a, int b) {
    return (a * b);

  }

  float returnArithmetic(int a, int b) {
    return a * b;
  }

  void hexAndBinaryLiterals() {
    float f1 = 0xFF;
    float f2 = 0x1000001;

    float f3 = 0b1;
    int hexMask = 0xFF000000;
    float f4 = hexMask;

    float f5 = 0xFF000000;
  }

  void negativeLiterals() {
    float f1 = -1;
    float f2 = -16_777_216;
    float f3 = -16_777_217;

    double d1 = -42L;
  }

  static final int SMALL_CONSTANT = 100;
  static final int LARGE_CONSTANT = 20_000_000;

  void namedConstants() {
    float f1 = SMALL_CONSTANT;
    float f2 = LARGE_CONSTANT;

  }

  void varargs(int intVar) {
    takeFloatVarargs(intVar, "a", "b");

    takeFloatVarargs(42, "a");
    takeFloatVarargs((float) intVar, "a");
  }

  void takeFloatVarargs(float f, Object... args) {}

  float returnWithLambdaInside(int intVar) {
    Runnable r = () -> {
      int x = 1;
    };
    return intVar;
  }

  float returnWithAnonymousClassInside(int intVar) {
    Object obj = new Object() {
      int getValue() { return intVar; }
    };
    return intVar;
  }

  void largeLongLiteralToFloat() {
    float f = 20_000_000L;

  }

  int nonFloatingPointReturn(int intVar) {
    return intVar;
  }

  double returnIntAsDoubleFromLambda() {
    java.util.function.IntToDoubleFunction f = (int x) -> {
      return x;
    };
    return 0;
  }

  float returnLongFromLambdaInside(long longVar) {
    java.util.function.LongSupplier s = () -> {
      return longVar;
    };
    return 0f;
  }
}
