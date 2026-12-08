package checks;

class DefaultInitializedFieldCheckSample {
  byte b = 0;
  byte b2;
  short s = 0;
  short s1 = 1;
  short s2;
  int i = 0;
  int i1 = 1;
  int i2;
  final int i3 = 0;
  private static final long serialVersionUID = 0;
  long l = 0;
  long l1 = (0L);
  long l2 = 0xFFFF_FFFF_FFFF_FFFFL;
  long l3;
  long l4 = 0x0000_0000_0000_0000L;
  long l5 = 0b00000000_00000000_00000000_00000000;
  float f = 0;
  float f1 = 0.f;
  float f2 = 1.f;
  float f3;
  float f4 = 1_000_000F;
  float f5 = 1_000_000_000_000_000_000f;
  float f6 = 1_000_000;
  float f7 = 0_000_000;
  float f8 = 0_000_000f;
  float f9 = (float) 1_000_000d;
  float f10 = 123_456e-7f;
  float f11 = 1_000.0f;
  double d = 0.;
  double d1 = 1.;
  double d2;
  double d3 = 0.00000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000001;
  double d4 = 1_000_000D;
  double d5 = 1_000_000_000_000_000_000d;
  double d6 = 1_000_000;
  double d7 = 0_000_000;
  double d8 = 0_000_000d;
  double d9 = 1_000_000f;
  double d10 = 123_456e-7d;
  double d11 = 1_000.0f;
  char c = 0;
  char c1 = '\u0000';

  char c2 = '0';
  char c3;
  char ch4 = '\0';
  boolean bool = false;
  boolean bool1 = true;
  boolean bool2;
  Object o = null;
  Object o2;
  String str = null;
  String str1 = "a";
  String str2;
  Integer int1 = null;
  Integer int2 = 0;

  byte castedByte = (byte) 0;
  float castedFloat = (float) 0.0;
  Integer castedInteger = (Integer) null;

  Object other1 = new Object();
  int other2 = Integer.valueOf(42);

  void method() {}

  class ExplicitInit {
      private Bar<String> bar = null;
      private Bar<String>[] barArray = null;
  }

  static final long staticInit;

  static {
    staticInit = 0;
  }

  static class Bar<T> { }
}
