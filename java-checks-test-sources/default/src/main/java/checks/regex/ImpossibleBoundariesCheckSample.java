package checks.regex;

import javax.validation.constraints.Email;
import java.util.regex.Pattern;

public class ImpossibleBoundariesCheckSample {

  @Email(regexp = "$USER")

  String email;

  void noncompliant(String str) {

    str.matches("$[a-z]^");
    str.matches("$[a-z]");

    str.matches("$(abc)");

    str.matches("[a-z]^");

    str.matches("\\Z[a-z]");

    str.matches("\\z[a-z]");

    str.matches("[a-z]\\A");

    str.matches("($)a");

    str.matches("a$|$a");

    str.matches("^a|a^");

    str.matches("a(b|^)");

    str.matches("(?=abc^)");

    str.matches("(?!abc^)");

    str.matches("abc(?=^abc)");

    str.matches("abc(?<=$abc)");

    str.matches("abc(?<=abc$)def");

    str.matches("abc(?<!abc$)def");

    str.matches("(?:abc(X|^))*Y?");

  }

  void probablyNonCompliant(String str) {
    str.matches("$.*");
    str.matches("$.?");

    str.matches("$a*");
    str.matches("$a?");
    str.matches("$[abc]*");
    str.matches("$[abc]?");

    str.matches(".*^");
    str.matches(".?^");

    str.matches("a*^");
    str.matches("a?^");
    str.matches("[abc]*^");
    str.matches("[abc]?^");


    str.matches("$.*^");

    str.matches("$.?^");

    str.matches("$a*^");

    str.matches("$a?^");

    str.matches("$[abc]*^");

    str.matches("$[abc]?^");
  }

  void compliant(String str) {
    str.matches("^[a-z]$");
    str.matches("^$");
    str.matches("^(?i)$");
    str.matches("^$(?i)");
    str.matches("^abc$|^def$");
    str.matches("(?i)^abc$");
    str.matches("()^abc$");
    str.matches("^abc$()");
    str.matches("^abc$\\b");
    str.matches("(?=abc)^abc$");
    str.matches("(?=^abc$)abc");
    str.matches("(?!^abc$)abc");
    str.matches("abc(?<=^abc$)");
    str.matches("^\\d$(?<!3)");
    str.matches("(?=$)");
    str.matches("(?i)(true)(?=(?:[^']|'[^']*')*$)");
    str.matches("(?:abc(X|$))*Y?");
    str.matches("(?:x*(Xab|^)abc)*Y?");
    Pattern.compile("^(0\\d{2}-\\d{8}(-\\d{1,4})?)|(0\\d{3}-\\d{7,8}(-\\d{1,4})?)$");
    Pattern.compile("^(((13[0-9])|(15([0-3]|[5-9]))|(18[0,5-9]))\\d{8})|(0\\d{2}-\\d{8})|(0\\d{3}-\\d{7})$");
    Pattern.compile("^((?<major>[0-9]{1,9})?(\\.(?<minor>[0-9]{1,9})(\\.$|[.-](?<micro>[0-9]{1,9}))?)?)([.-]?(?<qualifier>.+?))??([.-]redhat-(?<suffixversion>[0-9]{1,9}))?$");
  }

  void consideringNewLines() {
    Pattern.compile("a\\n^b$", Pattern.MULTILINE);
    Pattern.compile("(?m)a\\n^b$");
    Pattern.compile("a\\n^b$");

    // Even if the usage of "$" is suspicious and redundant, we do not raise an issue
    Pattern.compile("a$\nb", Pattern.MULTILINE);
    Pattern.compile("(?m)a$\nb");
    Pattern.compile("(?m)^1$\n2");
    Pattern.compile("a$\nb");

    Pattern.compile("^a$\r?\n?");
    Pattern.compile("^a$\r?\n?b");
    Pattern.compile("^a$.*", Pattern.DOTALL);
    Pattern.compile("^a$.*");
  }

}
