package checks;

class LiteralToStringByConcatenationCheckConstantsSample {

  static final char LETTER = 'a';
  static final int NUMBER = 97;

  static final String LEADING = LETTER + ("" + 1);

  static final String TRAILING = "" + 1 + LETTER;

  static final String MEMBER = "" + 1 + Constants.LETTER;

  static final String MINIMUM = "" + 1 + Character.MIN_VALUE;

  static final String NUMERIC = NUMBER + ("" + 1);

  static final String ARITHMETIC = (LETTER + 1) + ("" + 1);


  interface Constants {
    char LETTER = 'b';
  }
}
