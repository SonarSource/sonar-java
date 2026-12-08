package checks.regex;

import javax.validation.constraints.Pattern;

public class SingleCharacterAlternationCheckSample {

  @Pattern(regexp = "x|y|z")

  String pattern;

  @jakarta.validation.constraints.Pattern(regexp = "x|y|z")

  String jakartaPattern;

  void nonCompliant() {
    String str = "abc123";
    str.matches("a|b|c");

    str.matches("a|(b|c)");

    str.matches("abcd|(e|f)gh");

    str.matches("(a|b|c)*");

    str.matches("\\d|x");
    str.matches("\\P{L}|\\d");
    str.matches("\\u1234|\\x{12345}");
    str.matches("😂|😊");
    str.matches("\ud800\udc00|\udbff\udfff");
    str.matches("[😂😊]");
    str.matches("[\ud800\udc00\udbff\udfff]");
  }

  void compliant() {
    String str = "abc123";
    str.matches("ab|cd");
    str.matches("a|\\b|c");
    str.matches("^|$");
    str.matches("|");
  }

}
