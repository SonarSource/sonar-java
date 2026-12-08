package checks.regex;

import java.util.regex.Pattern;

import static java.util.regex.Pattern.compile;

public class RedundantRegexAlternativesCheckSample {

  public void f(Pattern pattern) {
    f(compile("" +
      "." +

      "|a"));

    f(compile("" +
      "a" +

      "|."));

    f(compile("" +
      "(.)" +

      "|(a)"));

    f(compile("(a)|(.)"));
    f(compile("a|(.)"));
    f(compile("(a)|."));
    f(compile("" +
      "a" +
      "|b" +

      "|bc?"));

    f(compile("" +
      "a" +
      "|b" +

      "|bc*"));

    f(compile("a|b|bc+"));
    f(compile("" +
      "a" +
      "|b" +
      "|a" +




      "|b" +




      "|a" +
      "|b" +
      "|a" +
      "|b"));
    f(compile("" +
      "[1-2]" +

      "|[1-4]" +

      "|[1-8]" +

      "|[1-3]"));

    f(compile("" +
      "1" +

      "|[1-2]"));

    f(compile("" +
      "1" +

      "|2" +

      "|[1-2]" +

      "|4" +

      "|[1-6]" + // the winner, the superset of all others

      "|5" +

      "|[2-5]"));

    f(compile("" +
      "a" +
      "|b+" +

      "|b" +

      "|c" +
      "|b"));

    f(compile("" +
      "a" +
      "|b" +

      "|bb*"));

    f(compile("|a"));
    f(compile("[ab]|a"));
    f(compile(".*|a"));
    f(compile("[ab]"));
    f(compile(".*"));
    f(compile("[\uD83D\uDE02]" + "[\uD83D\uDE0A]"));

    // POSIX character classes are not handled
    compile("\\p{Space}|x");
    compile("x|\\p{Space}");
    compile("\\p{Space}| ");
    compile("\\p{Lower}|a");
  }
}
