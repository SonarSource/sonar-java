package checks;

abstract class ImmediateReverseBoxingCheckSample {

  public void processInt(String s, int a) {}
  public void processInteger(String s, Integer... a) {}

  void intBoxingAndUnboxing(int int1, Integer integer1, String string, Double double1) {
    new Integer(int1).intValue();

    new Integer(1 + 2).intValue();

    Integer.valueOf(int1).intValue();
    Integer.valueOf(1 + 2).intValue();
    processInt(string, new Integer(int1));
    new Integer(int1).toString();
    integer1.intValue();
    Integer.valueOf(integer1);

    Double.valueOf(double1);
    Long.valueOf(integer1);
    int int2 = new Integer(1);
    int2 = new Integer(1);
    int2 = new Integer(string);
    Integer integer2 = new Integer(1);
    integer2 = new Integer(1);
  }

  void intUnboxingAndBoxing(int int1, Integer integer1, String string, Number number) {
    new Integer(integer1.intValue());
    new Integer(integer1);

    new Long(integer1);
    new Integer(int1);
    new Integer(string.length());
    new Integer(createInteger().intValue());
    Integer.valueOf(integer1.intValue());
    Integer.valueOf(int1);
    Integer.valueOf(string.length());
    processInteger(string, integer1.intValue());
    processInteger(string, integer1);
    processInteger(string);
    Integer integer2 = integer1.intValue();
    Integer integer3 = int1;
    integer2 = integer1.intValue();
    integer2 = string.length();
    new Integer(number.intValue());
  }

  abstract Integer createInteger();

  void otherThanInts(byte b, double d, float f, long l, short s, char c) {
    new Byte(b).byteValue();
    Byte.valueOf(b).byteValue();
    new Double(1.).doubleValue();
    Double.valueOf(1.).doubleValue();
    new Float(1.).floatValue();
    Float.valueOf(f).floatValue();
    new Long(l).longValue();
    Long.valueOf(l).longValue();
    new Short(s).shortValue();
    Short.valueOf(s).shortValue();
    new Boolean(true).booleanValue();
    int i1 = new Double(d).intValue();
    Character.valueOf(c).charValue();
    new Character(c).charValue();
  }

  void quickFixes(int int1, Integer integer1, Double double1, double doublePrimitive) {
    // Visit METHOD_INVOCATION
    // valueOf - checkForUnboxing
    Double.valueOf(double1.doubleValue());

    // fix@qf1 {{Remove the unboxing}}


    // valueOf - checkForUselessUnboxing
    Double.valueOf(double1);

    // fix@qf2 {{Remove the boxing}}



    // isUnboxingMethodInvocation - checkForBoxing
    new Integer(int1).intValue();

    // fix@qf3 {{Remove the boxing}}


    Integer.valueOf(int1).intValue();

    // fix@qf4 {{Remove the boxing}}



    // else, checkMethodInvocationArguments
    examineInt(Integer.valueOf(int1));

    // fix@qf5 {{Remove the boxing}}


    examineInteger(integer1.intValue());

    // fix@qf6 {{Remove the unboxing}}


    // Visit VARIABLE
    double d1 = Double.valueOf(doublePrimitive);

    // fix@qf7 {{Remove the boxing}}


    Double d2 = double1.doubleValue();

    // fix@qf8 {{Remove the unboxing}}


    // Visit ASSIGNMENT
    d1 = Double.valueOf(doublePrimitive);

    // fix@qf9 {{Remove the boxing}}


    d2 = double1.doubleValue();

    // fix@qf10 {{Remove the unboxing}}


    // Visit NEW_CLASS
    new Integer(integer1.intValue());

    // fix@qf11 {{Remove the unboxing}}

    new Integer(integer1);

    // fix@qf12 {{Remove the boxing}}


  }

  public void examineInt(int a) {
    //...
  }

  public void examineInteger(Integer a) {
    // ...
  }

}
