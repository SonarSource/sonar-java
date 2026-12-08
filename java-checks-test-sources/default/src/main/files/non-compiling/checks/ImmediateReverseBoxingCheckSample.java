package checks;

abstract class ImmediateReverseBoxingCheckSample {
  void intBoxingAndUnboxing(int int1, Integer integer1, String string, Double double1) {
    int int2 = new Integer(1);
    Integer.valueOf(double1);
    int2 = new Unknown();
    int2 = unknownMethod(1);
  }
  void otherThanInts(byte b, double d, float f, long l, short s, char c) {
    Character c1 = new Character();
  }
}
