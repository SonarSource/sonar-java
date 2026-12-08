package checks;

class HardcodedMathConstantCheckSample {

  // Pi approximations at various precisions (3+ significant digits)
  double pi1 = 3.14;
  double pi2 = 3.14159;
  double pi3 = 3.14159265;
  double pi4 = 3.14159265358979;
  double pi5 = 3.141;

  // E approximations (3+ significant digits)
  double e0 = 2.72;
  double e1 = 2.718;
  double e2 = 2.71828;
  double e3 = 2.71828182845;

  // sqrt(2) approximations (3+ significant digits)
  double sqrt2_0 = 1.41;
  double sqrt2_1 = 1.414;
  double sqrt2_2 = 1.41421;
  double sqrt2_3 = 1.4142135;

  // ln(2) approximations (3+ significant digits)
  double ln2_1 = 0.693;
  double ln2_2 = 0.6931;
  double ln2_3 = 0.69314;
  double ln2_4 = 0.693147;

  // sqrt(3) approximations (4+ significant digits required)
  double sqrt3_1 = 1.732;
  double sqrt3_2 = 1.73205;
  double sqrt3_3 = 1.7320508;

  // ln(10) approximations (4+ significant digits required)
  double ln10_1 = 2.302;
  double ln10_2 = 2.30258;
  double ln10_3 = 2.302585;

  // log10(e) approximations (4+ significant digits required)
  double log10e_2 = 0.4343;
  double log10e_3 = 0.43429;
  double log10e_4 = 0.4342944;

  // phi (golden ratio) approximations (4+ significant digits required)
  double phi_1 = 1.618;
  double phi_2 = 1.61803;
  double phi_3 = 1.618034;

  // Float literals
  float piFloat = 3.14159f;
  float eFloat = 2.718f;

  // Underscore-separated literal (normalize strips underscores)
  double piUnderscore = 3.14_159;

  // D-suffix double literal (normalize strips suffix)
  double piDsuffix = 3.14159d;
  double eDsuffix = 2.71828D;

  // Static final field
  private static final double MY_PI = 3.14159265358979;

  // In arithmetic expressions
  double area(double r) {
    return 3.14159 * r * r;
  }

  double circumference(double r) {
    return 2 * 3.14159 * r;
  }

  double volume(double r) {
    return (4.0 / 3.0) * 3.14159 * r * r * r;
  }

  // Method arguments
  double shifted(double x) {
    return Math.sin(x + 3.14159);
  }

  // Ternary expression
  double pick(boolean b, double x) {
    return b ? 3.14159 : x;
  }


  double compliantPi = Math.PI;
  double compliantE = Math.E;
  double compliantSqrt2 = Math.sqrt(2);
  double compliantSqrt3 = Math.sqrt(3);
  double compliantLn2 = Math.log(2);
  double compliantLn10 = Math.log(10);
  double compliantLog10e = Math.log10(Math.E);
  double compliantPhi = (1 + Math.sqrt(5)) / 2;
  double compliantStrictPi = StrictMath.PI;
  double compliantStrictE = StrictMath.E;


  double unrelated1 = 3.0;
  double unrelated2 = 2.0;
  double unrelated3 = 1.5;
  double unrelated4 = 0.5;
  double unrelated5 = 100.0;
  double unrelated6 = 0.001;


  double zero = 0.0;


  double tooImprecise2 = 3.1;
  double tooImprecise3 = 2.7;
  double tooImprecise4 = 1.4;
  double tooImprecise5 = 0.69;


  double price = 2.30;
  double measurement = 1.73;
  double ratio = 1.62;
  double factor = 0.434;


  double outsideTolerance1 = 3.16;


  double sci1 = 3.14e0;
  double sci2 = 314E-2;


  double hex1 = 0x1.0p0;
  double hex2 = 0X1.0p0;

  // Leading-zero float literal (not octal — octal notation does not apply to floating-point)
  double leadingZeroPi = 03.14159;

  // Leading-dot literal with enough significant digits (3)
  double leadingDot = .693;

  // Float literal with F suffix
  float piFloatF = 3.14159F;

  // Leading-dot literal with enough significant digits
  double leadingDotLn2 = .6931;

  // Negative numbers (unary minus applied to literal - still detected)
  double negativePi = -3.14159;
  double negativeE = -2.71828;

}
