package checks.regex;

import static java.util.regex.Pattern.compile;

public class SuperfluousCurlyBraceCheckSample {

  void noncompliant() {
    compile("ab{1,1}c");

    compile("ab{1}c");

    compile("ab{0,0}c");

    compile("ab{0}c");

  }

  void compliant() {
    compile("abc");
    compile("ac");
  }

}
