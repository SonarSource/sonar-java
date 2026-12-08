package checks.regex;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.regex.Pattern.compile;

public class RegexLookaheadCheckSample {

  public void test(String str) {
    // Positive lookahead
    compile("(?=a)b");

    compile("(?=ac)ab");
    compile("(?=a)bc");
    compile("(?=a)a");
    compile("(?=a)..");
    compile("(?=a)ab");
    compile("a(?=b)");
    compile("(?=abc)ab");
    compile("(?=abc)abcd");

    // Negative Lookahead
    compile("(?!a)a");
    compile("(?!ab)ab");
    compile("(?!a)ab").matcher(str).find();
    compile("(?!abc)abcd");
    compile("(?!ab)..");

    // Lookbehind are not considered
    compile("(?<=a)b");
    compile("(?<!a)b");

    // Match type can influence the result:
    // With "partial" match, "both" or "unknown", what comes after can be a prefix:
    compile("(?=abc)ab").matcher(str).find();
    Matcher bothMatcher = compile("(?=abc)ab").matcher(str);
    bothMatcher.find();
    bothMatcher.matches(); // Will never match, but no issue reported on the regex
    compile("(?=abc)ab");
    // Same for negative lookahead:
    compile("(?!abc)ab").matcher(str).find();
    Matcher bothMatcherNegative = compile("(?!abc)ab").matcher(str);
    bothMatcherNegative.find();
    bothMatcherNegative.matches(); // Will never match, but no issue reported on the regex
    compile("(?!abc)ab");

    // For full match, what comes after can not be a prefix of the lookahead, we report additional issues:
    compile("(?=abc)ab").matcher(str).matches();
    // For negative lookahead, the continuation can still be a prefix
    compile("(?!abc)ab").matcher(str).matches();

    compile("a(?!:abc):ab").matcher(str).matches();
    compile("a(?!:..c):ab").matcher(str).matches();
    compile("a(?!:abc):ab").matcher(str).find();

    // Other examples
    str.matches("(?=.*foo-bar)\\w*");
    compile("(?=.*foo-bar)\\w*$"); // False negative because boundaries aren't yet supported by intersects
    compile("(?=.*foo-bar)\\w*");

    compile("(?=.*foo)(?=.*bar)(?=.*baz)rest-of-pattern-baz").matcher(str).find();
    compile("(?=.*foo)(?=.*bar)(?=.*baz)rest-of-pattern-baz").matcher(str).matches(); // FN because there are consecutive lookaheads and intersects can't handle lookaheads

    // string regex and pattern regex share the same string literal
    String pattern_str = "(?=a)b";
    Pattern pattern = compile(pattern_str);
    "".matches(pattern_str);
    pattern.matcher("").matches();
  }
}
