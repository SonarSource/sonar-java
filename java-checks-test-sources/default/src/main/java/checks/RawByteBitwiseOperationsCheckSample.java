package checks;

class RawByteBitwiseOperationsCheckSample {
  byte b = 100;

  void foo() {
    RawByteBitwiseOperationsCheckSample a = new RawByteBitwiseOperationsCheckSample();
    int value = 1;
    long longValue = 1L;
    byte b = 100;

    value = (value << 8) + b;

    value = readByte() + (value << 8);

    value = b | (value << 8);

    value = (value << 8) | readByte();


    value = (value << 8) + (b & 0xff);
    value = (0xff & readByte()) + (value << 8);
    value = (0xff & b) | (value << 8);
    value = (value << 8) | (readByte() & 0xff);
    value = (value << 8) | (readByte() | 0xaa);

    longValue = (longValue << 8) + a.b;

    longValue = a.readByte() | (longValue << 8);


    value += b;
    value += readByte();
    value = value & b;

    boolean bar = bar() & bar();
  }

  byte readByte() { return 0;}

  boolean bar() { return true; }
}
