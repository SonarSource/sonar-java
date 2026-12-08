package checks;

class BitwiseAndWithZeroCheckSample {

  private static final int READ_PERMISSION = 0x04;

  int getFlags() {
    return 42;
  }

  void noncompliantPatterns() {
    int flags = getFlags();
    int result;

    // Basic cases
    result = flags & 0;
    result = 0 & flags;

    // Hex zero
    result = flags & 0x0;
    result = flags & 0x00;
    result = flags & 0X0;

    // Long zero
    result = (int) (flags & 0L);
    result = (int) (flags & 0x00L);

    // Binary zero
    result = flags & 0b0;
    result = flags & 0B0;

    // Octal zero (leading zero)
    result = flags & 00;

    // Compound assignment
    flags &= 0;
    flags &= 0x0;
    flags &= 0L;

    // Parenthesized zero
    result = flags & (0);
    result = (0) & flags;
    flags &= (0);

    // Nested in comparison (issue on the & expression)
    if ((flags & 0) == 0) { }
    if ((flags & 0) != 0) { }
  }

  void compliantPatterns() {
    int flags = getFlags();
    int mask = 0xFF;
    int result;

    // Non-zero bitmask
    result = flags & 0x01;
    result = flags & 0xFF;
    result = flags & 1;

    // Variable operands
    result = flags & mask;
    result = flags & READ_PERMISSION;

    // Two variables
    int a = 1, b = 2;
    result = a & b;

    // Non-zero compound assignment
    flags &= 0x0F;

    // Different operators (covered by S2437)
    result = flags | 0;
    result = flags ^ 0;

    // Parenthesized non-zero
    result = flags & (0x0F);

    // Long non-zero bitmask
    long longResult = flags & 0xFFL;
    longResult = flags & 0x0FL;
  }
}
