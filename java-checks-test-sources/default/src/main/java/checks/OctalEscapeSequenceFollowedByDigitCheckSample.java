package checks;

class OctalEscapeSequenceFollowedByDigitCheckSample {
  void testNoncompliant() {
    String s1 = "\128";
    String s2 = "\09";
    String s3 = "\7778";
    String s4 = "\1234";
    String s5 = "\789";
    String s6 = "\0000";
    String s7 = "\7777";
    String s8 = "a\128b";
    String s9 = "\12\3456";
    String s10 = "\456";
  }

  void testCompliant() {
    String s1 = "\12";
    String s2 = "\12a";
    String s3 = "\\128";
    String s4 = "128";
    String s5 = "\u0041";
    String s6 = "\n";
    String s7 = "\\08";
    String s8 = "\12" + "8";
    String s9 = "\1\2";
    String s10 = "";
    String s11 = "\377";
    String s12 = "\377a";
    String s13 = "\t9";
    String s14 = "\n0";
    String s15 = "\\\\8";
    String s16 = "\1";
    String s17 = "abc";
    String s18 = "\45";
    String s19 = "\45a";
  }

  void testNoncompliantTextBlock() {
    String tb1 = """
      \128""";
    String tb2 = """
      \09""";
  }

  void testCompliantTextBlock() {
    String tb1 = """
      \12""";
    String tb2 = """
      \12a""";
    String tb3 = """
      \\128""";
    String tb4 = """
      \n0""";
  }

  void testCharacterLiteral() {
    char c1 = '\12';
    char c2 = '\1';
  }

  void testNoncompliantMaxOctal() {
    String s1 = "\3778";
  }
}
