package checks;

class ToStringUsingBoxingCheckSample {
  private void f() {
    new Byte((byte) 12).toString();

    new Short((short) 0).toString();
    new Integer(0).toString();
    new java.lang.Integer(0).toString();
    new Long(0L).toString();
    new Float(0f).toString();
    new Double(0d).toString();
    new Character('a').toString();
    new Boolean(false).toString();
    new Integer(0).toString(1);
    new Integer(0).toString(1, 2);
    new Integer(0).compareTo(0);
    new Boolean(false).compareTo(true);

    int myInt = 4;
    new Integer(myInt).toString();
    new Integer(myInt).compareTo(0);
    Integer.valueOf(myInt).compareTo(0);

    Integer.toString(0);
    Integer.toString(0, 2);

    boolean myBoolean = true;
    new Boolean(myBoolean).toString();
    Boolean.valueOf(myBoolean).toString();
    Boolean.valueOf(myBoolean).compareTo(false);
    Boolean.toString(myBoolean);
    Boolean.compare(myBoolean, true);

    new RuntimeException("").toString();
    Integer.toString(0);
    Integer.toString(0);
    new Integer(0).getClass().toString();

    new int[0].toString();

    Integer integer = Integer.valueOf(12);
    integer++;
    (integer).toString();
    toString();
  }

  private void trueNegative(String[] array, int i) {
    // When the type of the argument of the wrapper creation is not the same as the argument, the operation requires a cast.
    new Byte("1").toString();
    new Long("2").toString();
    Integer.valueOf("1").compareTo(2);
    Integer.valueOf("1").toString();
    Integer.valueOf(array[i]).compareTo(Integer.valueOf(array[i + 1]));

    // We can not directly use toString here, we have to add "f" or cast it.
    // The quick fix will not compile, but it seems like a corner case
    // due to the arguable choice to have a Float constructor taking a double in the first place...
    new Float(1.2).toString();
    Float.toString(1.2f);
    Float.toString((float) 1.2);
    // With the non-deprecated way, "valueOf" with double does not exist, everything will work just fine
    Float.valueOf(1.2f).toString();

    // Some types can be automatically casted to others
    new Long(0).toString();
    new Float(0).toString();
    new Double(0).toString();
    new Double(1.2f).toString();
    byte myByte = 4;
    new Short(myByte).toString();
  }

  private void quickFixes(boolean myBoolean) {
    new Byte((byte) 1).toString();

    // fix@qf1 {{Use Byte.toString(...) instead}}


    new Short((short) 0).toString();

    // fix@qf2 {{Use Short.toString(...) instead}}


    new java.lang.Integer(0).toString();

    // fix@qf3 {{Use Integer.toString(...) instead}}


    new Integer(0).compareTo(1);

    // fix@qf4 {{Use Integer.compare(...) instead}}



    Boolean.valueOf(myBoolean).compareTo(false);

    // fix@qf5 {{Use Boolean.compare(...) instead}}



    // Special cases, the creation of Integer is in fact completely useless.
    new Integer(0).toString(1);

    // fix@qf6 {{Use Integer.toString(...) instead}}

    new Integer(0).toString(1, 2);

    // fix@qf7 {{Use Integer.toString(...) instead}}

  }
}
