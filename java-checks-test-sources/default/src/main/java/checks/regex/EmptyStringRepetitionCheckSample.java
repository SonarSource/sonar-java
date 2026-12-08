package checks.regex;

import org.hibernate.validator.constraints.URL;

class EmptyStringRepetitionCheckSample {

  private static final String REPLACEMENT = "empty";

  @URL(regexp = "(?:)*")

  String url;

  void noncompliant(String input) {
    input.replaceFirst("(?:)*", REPLACEMENT);

    input.replaceFirst("(?:)?", REPLACEMENT);
    input.replaceFirst("(?:)+", REPLACEMENT);
    input.replaceFirst("()*", REPLACEMENT);
    input.replaceFirst("()?", REPLACEMENT);
    input.replaceFirst("()+", REPLACEMENT);
    input.replaceFirst("xyz|(?:)*", REPLACEMENT);

    input.replaceFirst("(?:|x)*", REPLACEMENT);
    input.replaceFirst("(?:x|)*", REPLACEMENT);
    input.replaceFirst("(?:x|y*)*", REPLACEMENT);
    input.replaceFirst("(?:x*|y*)*", REPLACEMENT);
    input.replaceFirst("(?:x?|y*)*", REPLACEMENT);
    input.replaceFirst("(?:x*)*", REPLACEMENT);
    input.replaceFirst("(?:x?)*", REPLACEMENT);
    input.replaceFirst("(?:x*)?", REPLACEMENT);
    input.replaceFirst("(?:x?)?", REPLACEMENT);
    input.replaceFirst("(?:x*)+", REPLACEMENT);
    input.replaceFirst("(?:x?)+", REPLACEMENT);
    input.replaceFirst("(x*)*", REPLACEMENT);
    input.replaceFirst("((x*))*", REPLACEMENT);
    input.replaceFirst("(?:x*y*)*", REPLACEMENT);
    input.replaceFirst("(?:())*", REPLACEMENT);
    input.replaceFirst("(?:(?:))*", REPLACEMENT);
    input.replaceFirst("((?i))*", REPLACEMENT);
    input.replaceFirst("(())*", REPLACEMENT);
    input.replaceFirst("(()x*)*", REPLACEMENT);
    input.replaceFirst("(()|x)*", REPLACEMENT);
    input.replaceFirst("($)*", REPLACEMENT);
    input.replaceFirst("(\\b)*", REPLACEMENT);
    input.replaceFirst("((?!x))*", REPLACEMENT);
  }

  void compliant(String input) {
    input.replaceFirst("x*|", REPLACEMENT);
    input.replaceFirst("x*|", REPLACEMENT);
    input.replaceFirst("x*", REPLACEMENT);
    input.replaceFirst("x?", REPLACEMENT);
    input.replaceFirst("(?:x|y)*", REPLACEMENT);
    input.replaceFirst("(?:x+)+", REPLACEMENT);
    input.replaceFirst("(?:x+)*", REPLACEMENT);
    input.replaceFirst("(?:x+)?", REPLACEMENT);
    input.replaceFirst("((x+))*", REPLACEMENT);
  }

  void no_duplications(String input) {
    String regex = "(?:)*";

    input.replaceFirst(regex, REPLACEMENT);
    input.replaceFirst(regex, REPLACEMENT);

    String regex2_1 = "(?:";
    String regex2_2 = ")*";

    input.replaceFirst(regex2_1 + regex2_2, REPLACEMENT);
    input.replaceFirst(regex2_1 + regex2_2, REPLACEMENT);

    String regex3_1 = "(?:";
    String regex3_2 = ")*";

    input.replaceFirst(regex3_1 + "x|y" +  regex3_2, REPLACEMENT);
  }
}
