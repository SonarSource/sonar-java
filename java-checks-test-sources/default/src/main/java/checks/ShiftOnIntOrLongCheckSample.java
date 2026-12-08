package checks;

class ShiftOnIntOrLongCheckSample {
  byte value;

  void ignoreZeroWhenAligned() {
    byte b1, b2;
    b2 = (byte) (value >> 0);
    b1 = (byte) (value >> 8);
  }

  public int shift(int a) {
    int b;
    b = a <<  31;
    b = a >> -31;
    b = a <<  32;
    b = a >> -32;

    b = a <<  33;
    b = a >> -33;

    a <<=  31;
    a >>= -31;
    a <<=  32;
    a >>= -32;
    a <<=  33;
    a >>= -33;
    return b << +48;
  }

  public long shift(long a) {
    long b;
    b = a >>  63;
    b = a << -63;
    b = a >>  64;
    b = a << -64;
    b = a >>  65;
    b = a << -65;

    a >>=  63;
    a <<= -63;
    a >>=  64;
    a <<= -64;
    a >>=  65;
    a <<= -65;

    return b >> +96;
  }

  public long shiftOtherCases(long a, long b) {
    long c;
    long[] d = new long[]{1L};
    Long[] e = new Long[]{1L};
    c = a >> b;
    c = a << (b + 3);
    c = a >> returnLong();
    c = (a - 3) << (b + 3);
    c = (a - 3) >> 63;
    c = (a - 3) << 64;
    c = (a - 3) >> 96;
    c = returnLong() << 97;
    c = d[0] >> 98;
    c = e[0] << 99;
    c = a >> 0x0009;
    c = a << 0x0000;
    return c;
  }

  public int shiftOtherCases(int a, int b) {
    int c;
    int[] d = new int[]{1};
    Integer[] e = new Integer[]{1};
    c = a << b;
    c = a >> (b + 3);
    c = a << returnInt();
    c = (a - 3) >> (b + 4);
    c = (a - 3) << 31;
    c = (a - 3) >> 32;
    c = (a - 3) << 48;
    c = returnInt() >> 49;
    c = d[0] << 50;
    c = e[0] >> 51;
    c = a << 0x0009;
    c = a >> 0x0000;
    return c;
  }

  public void cornerCase() {
    long a;
    a = 1 << 0;
    a = 1 << 1;
    a = 1 << 1L;
    a = 1 << 1l;
    a = 0xfffffffffffffffeL << 7;
    a = 0xffffffffffffffffL << 7;
    a = 0x8000000000000000L << 7;
    a = 1 << 0x8000000000000000L;
  }

  public int returnInt() {
    return 0;
  }

  public long returnLong() {
    return 0L;
  }

  void aligned(byte b1, byte b2) {
    b1 = (byte) (value >> 8);
    b2 = (byte) (value >> 0);
    b2 = (byte) (value << 0);
    System.out.println();
    b2 = (byte) (value >> 0);
    System.out.println();
    System.out.println();
    b2 = (byte) (value >> 0);
    b2 = (byte) (value    >> 0);
  }
}
