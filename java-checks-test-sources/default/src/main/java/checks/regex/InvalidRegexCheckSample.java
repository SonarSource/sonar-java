package checks.regex;

import java.util.regex.Pattern;

public class InvalidRegexCheckSample {

  void noncompliant(String str) {
    Pattern.compile("(");



    str.matches("(");
    str.replaceAll("(", "{");

    str.replaceAll("x{1,2,3}|(", "x");



    str.matches("(\\w+-(\\d+)");


  }

  void compliant(String str) {
    Pattern.compile("\\(\\[");
    Pattern.compile("([", Pattern.LITERAL);
    str.equals("([");
    str.replace("([", "{");

    str.matches("");
    str.matches("a|b");

    Pattern.compile("()");

    str.replaceAll("abc", "x");
    str.replaceAll("x{42}", "x");

    str.matches("(\\w+)-(\\d+)");
    // Errors in backreferences are handled by rule S6001
    str.matches("(\\w+)-\\2");
    str.matches("(?<name>\\w+)-\\k<name>");
  }

  @javax.validation.constraints.Pattern(regexp = "(")


  String pattern;

  void unicode16(String str) {
    str.matches("[😂😊]");
    str.matches("[^\ud800\udc00-\udbff\udfff]");
    str.matches("[^\\ud800\\udc00-\\udbff\\udfff]");
  }

}
