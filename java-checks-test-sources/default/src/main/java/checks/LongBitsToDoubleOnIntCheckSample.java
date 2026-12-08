package checks;

class LongBitsToDoubleOnIntCheckSample {
  void foo() {
    byte b = 1;
    short s = 1;
    Double.longBitsToDouble('c');

    Double.longBitsToDouble(s);
    Double.longBitsToDouble(b);
    Double.longBitsToDouble(1);
    Double.longBitsToDouble(1L);
    Double.longBitsToDouble(Long.valueOf(1l));
  }

  static class callOther {
    public static double getDouble() {
      return Double.longBitsToDouble(Other.getLong());
    }
    public static double getByte() {
      return Double.longBitsToDouble(Other.getByte());
    }
  }

  static class Other {
    public static long getLong() {
      return Long.MAX_VALUE;
    }

    public static byte getByte() {
      return 1;
    }
  }
}
