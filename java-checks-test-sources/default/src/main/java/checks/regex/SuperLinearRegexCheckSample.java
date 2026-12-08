package checks.regex;

import java.util.regex.Pattern;
import javax.validation.constraints.Email;

public class SuperLinearRegexCheckSample {

  @Email(regexp = "(.*-)*@.*")

  String email;

  @jakarta.validation.constraints.Email(regexp = "(.*-)*@.*")

  String email2;

  void realWorldExamples(String str) {
    String cloudflareAttack = "(?:(?:\"|'|\\]|\\}|\\\\|\\d|(?:nan|infinity|true|false|null|undefined|symbol|math)|\\`|\\-|\\+)+[)]*;?((?:\\s|-|~|!|\\{\\}|\\|\\||\\+)*.*(?:.*=.*)))";
    String stackOverflowAttack = "^[\\s\\u200c]+|[\\s\\u200c]+$";
    str.matches(cloudflareAttack);
    str.replaceAll(stackOverflowAttack, "");
  }

  void fullAndPartialMatches(String str) {
    Pattern p1 = Pattern.compile("(.*,)*");
    Pattern p2 = Pattern.compile("(.*,)*");
    p1.matcher(str).find();
    p2.matcher(str).find();
    p2.matcher(str).matches();
  }

  void alwaysExponential(String str) {
    str.matches("(.*,)*?");
    str.matches("(.?,)*?");
    str.matches("(a|.a)*?");
    str.matches("(?:.*,)*(X)\\1");
    str.matches("(.*,)*\\1");
  }

  void polynomialInJava9(String str) {
    str.matches("(.*,)*");
    str.matches("(.*,)*.*");
    str.split("(.*,)*X");
    str.matches("(.*,)*X");
    str.matches("(.*?,)+");
    str.matches("(.*?,){5,}");
    str.matches("((.*,)*)*+");
    str.matches("((.*,)*)?");
    str.matches("(?>(.*,)*)");
    str.matches("((?>.*,)*)*");
    str.matches("(.*,)* (.*,)*");
    str.split("(.*,)*$");
    str.matches("(.*,)*$");
    str.matches("(.*,)*(..)*");
    str.matches("(.*,)*(.{2})*");
  }

  void alwaysQuadratic(String str) {
    // Always polynomial when two non-possessive quantifiers overlap in a sequence
    str.matches("x*\\w*");
    str.matches(".*.*X");
    str.matches("x*a*x*");
    str.matches("x*,a*x*");
    str.matches("x*(xy?)*");
    str.matches("(ab)*a(ba)*"); // False Negative :-(
    str.matches("x*xx*");
    str.matches("x*yx*");
    str.matches("x*a*b*c*d*e*f*g*h*i*x*");
    str.matches("x*a*b*c*d*e*f*g*h*i*j*x*"); // FN because we forget about the first x* when the maximum number of tracked repetitions is exceeded
    str.matches("x*a*b*c*d*e*f*g*h*i*j*x*x*");
    // Non-possessive followed by possessive quantifier is actually polynomial
    str.matches(".*\\s*");
    str.matches(".*\\s*+");
    str.matches(".*+\\s*");
    str.matches(".*+\\s*+");
    str.matches(".*,\\s*+,");
    str.matches("\\s*\\s*+,");
    str.matches("a*\\s*+,");
    str.matches("[a\\s]*\\s*+,");
    str.matches("[a\\s]*b*\\s*+,");
    str.matches("\\s*+[a\\s]*b*,");
    str.matches("\\s*+b*[a\\s]*,");
    // Implicit reluctant quantifier in partial match also leads to polynomial runtime
    str.split("\\s*,");
    str.split("\\s*+,");
    str.matches("(?s:.*)\\s*,(?s:.*)");
    str.matches("(?s:.*)\\s*+,(?s:.*)");
    str.split(",\\s*+");
    str.split(",\\s*+,");
    str.split("\\s*+");
  }

  void differentPolynomials(String str) {
    // quadratic (O(n^2))
    str.matches("x*x*");
    // cubic (O(n^3))
    str.matches("x*x*x*");
    // O(n^4)
    str.matches("x*x*x*x*");
    // O(n^5)
    str.matches("x*x*x*x*x*");
    // cubic
    str.matches("[^=]*.*.*=.*");
  }

  void fixedInJava9(String str) {
    str.matches("(.?,)*X");
  }

  void notFixedInJava9(String str) {
    // The back reference prevents the Java 9+ optimization from being applied
    str.matches("(.?,)*\\1");
    str.matches("(?:(.?)\\1,)*"); // FN because RegexTreeHelpers.intersects can't currently handle backreferences inside the repetition
  }

  void compliant(String str) {
    str.split("(.*,)*");
    str.matches("(?s)(.*,)*.*");
    str.matches("(.*,)*(?s:.)*");
    str.matches("(?s)(.*,)*(.?)*");
    str.matches("(a|b)*");
    str.matches("(x*,){1,5}X");
    str.matches("((a|.a),)*");
    str.matches("(.*,)*[\\s\\S]*");
    str.matches("(?U)(.*,)*(.|\\s)*");
    str.matches("(x?,)?");
    str.matches("(?>.*,)*");
    str.matches("([^,]*+,)*");
    str.matches("(.*?,){5}");
    str.matches("(.*?,){1,5}");
    str.matches("([^,]*,)*");
    str.matches("(;?,)*");
    str.matches("(;*,)*");
    str.matches("x*|x*");
    str.matches("a*b*");
    str.matches("a*a?b*");
    str.matches("a*(a?b)*");
    str.matches("a*(ab)*");
    str.split("x*x*");
    str.matches("(?s)x*.*");
    str.matches("x*(?s)*"); // Coverage
    str.matches("(.*,)*("); // Rule is not applied to syntactically invalid regular expressions
  }

}
