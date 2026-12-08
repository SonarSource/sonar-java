package checks;

import java.util.regex.Pattern;

class BareDotRegexpCheckSample {

  private static final String DOT = ".";
  private static final String ESCAPED_DOT = "\\.";

  void noncompliant(String filename) {
    filename.split(".");

    filename.split(".", 2);
    filename.split(DOT);
    filename.replaceAll(".", "_");
    filename.replaceFirst(".", "_");
    filename.matches(".");
    Pattern.compile(".");
    Pattern.compile(DOT);
    Pattern.compile(".", Pattern.DOTALL);
    Pattern.matches(".", filename);
  }

  void compliant(String filename, String regex, int flags) {
    filename.split("\\.");
    filename.split(ESCAPED_DOT);
    filename.split(Pattern.quote("."));
    filename.split("[.]");
    filename.split(".*");
    filename.split(regex);
    filename.replace(".", "_");
    filename.replaceAll("\\.", "_");
    filename.replaceFirst("\\.", "_");
    filename.matches("\\.");
    Pattern.compile("\\.");
    Pattern.compile(".", Pattern.LITERAL);
    Pattern.compile(".", Pattern.LITERAL | Pattern.CASE_INSENSITIVE);
    Pattern.compile(regex);
    Pattern.compile(".", flags);
    Pattern.matches("\\.", filename);
  }

}
