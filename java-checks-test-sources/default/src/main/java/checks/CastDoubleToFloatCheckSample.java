package checks;

class CastDoubleToFloatCheckSample {

  double someDouble = 1.0;

  double getDouble() {
    return 1.0;
  }

  void noncompliant() {
    float a = (float) 3.14;

    // fix@qf1 {{Replace with a float literal}}


    float b = (float) 0.5;

    // fix@qf2 {{Replace with a float literal}}


    float c = (float) 1.0;

    // fix@qf3 {{Replace with a float literal}}


    float d = (float) 3.14159;

    // fix@qf4 {{Replace with a float literal}}


    float e = (float) 1e10;

    // fix@qf5 {{Replace with a float literal}}


    float f = (float) 1.5e-3;

    // fix@qf6 {{Replace with a float literal}}


    float g = (float) .5;

    // fix@qf7 {{Replace with a float literal}}


    float h = (float) 3.14d;

    // fix@qf8 {{Replace with a float literal}}


    float i = (float) 3.14D;

    // fix@qf9 {{Replace with a float literal}}


    float j = (float) (3.14);

    // fix@qf10 {{Replace with a float literal}}


    float k = (float) 0x1.0p10;

    // fix@qf11 {{Replace with a float literal}}


    float l = (float) -0.5;

    // fix@qf12 {{Replace with a float literal}}


    float m = (float) +3.14;

    // fix@qf13 {{Replace with a float literal}}


    float n = (float) -0.0;

    // fix@qf14 {{Replace with a float literal}}


    float o = (float) -(0.5);

    // fix@qf15 {{Replace with a float literal}}


    float p = (float) +(3.14);

    // fix@qf16 {{Replace with a float literal}}


    float q = -(float) -0.5;

    // fix@qf17 {{Replace with a float literal}}

  }

  void compliant() {
    float a = 3.14f;
    float b = 3.14F;
    float c = (float) someDouble;
    float d = (float) getDouble();
    float e = (float) (someDouble + 1.0);
    float f = (float) 42;
    float g = (float) 42L;
    int h = (int) 3.14;
    double i = (double) 3.14f;
    float j = (float) Math.PI;
    float k = (float) 1e300;
    float l = (float) 1e-46;
    float m = (float) 1.000000059604644775390625001;
  }
}
