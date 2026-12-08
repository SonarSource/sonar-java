package checks.regex;

import org.hibernate.validator.constraints.URL;

public class ReluctantQuantifierCheckSample {

  @URL(regexp = "<.+?>")

  String url;

  void noncompliant(String str) {
    str.matches("<.+?>");

    str.matches("<\\S+?>");

    str.matches("<\\D+?>");

    str.matches("<\\W+?>");

    str.matches("<.{2,5}?>");

    str.matches("<\\S{2,5}?>");

    str.matches("<\\D{2,5}?>");

    str.matches("<\\W{2,5}?>");


    str.matches("<.{2,}?>");

    str.matches("\".*?\"");

    str.matches(".*?\\w");

    str.matches(".*?\\W");

    str.matches(".*?\\p{L}");

    str.matches(".*?\\P{L}");

    str.matches("\\[.*?\\]");

    str.matches(".+?[abc]");

    str.matches("(?-U:\\s)*?\\S");
    str.matches("(?U:\\s)*?\\S");

    str.matches("(?U:a|\\s)*?\\S");
    str.matches("\\S*?\\s");
    str.matches("\\S*?(?-U:\\s)");
    str.matches("\\S*?(?U:\\s)");

    str.matches("\\S*?(?U)\\s");


    // coverage
    str.matches("(?:(?m))*?a");
    str.matches("(?:(?m:.))*?(?:(?m))");

    // This replacement might not be equivalent in case of full match, but is equivalent in case of split
    str.matches(".+?[^abc]");

    str.matches(".+?\\x{1F4A9}");

    str.matches("<abc.*?>");

    str.matches("<.+?>|otherstuff");

    str.matches("(<.+?>)*");

    str.matches("\\S+?[abc]");

    str.matches("\\D+?[abc]");

    str.matches("\\w+?[abc]");

    str.matches("\\S*?[abc]");

    str.matches("\\D*?[abc]");

    str.matches("\\w*?[abc]");

    str.matches("\\S+?[^abc]");

    str.matches("\\s+?[^abc]");

  }

  void compliant(String str) {
    str.matches("<[^>]++>");
    str.matches("<[^>]+>");
    str.matches("<[^>]+?>");
    str.matches("<.{42}?>"); // Adding a ? to a fixed quantifier is pointless, but also doesn't cause any backtracking issues
    str.matches("<.+>");
    str.matches("<.++>");
    str.matches("<--.?-->");
    str.matches("<--.+?-->");
    str.matches("<--.*?-->");
    str.matches("/\\*.?\\*/");
    str.matches("<[^>]+>?");
    str.matches("");
    str.matches(".*?(?:a|b|c)"); // Alternatives are currently not covered even if they contain only single characters
  }
  
  void no_intersection(String str) {
    str.matches("<\\d+?>");
    str.matches("<\\s+?>");
    str.matches("<\\w+?>");

    str.matches("<\\s{2,5}?>");
    str.matches("<\\d{2,5}?>");
    str.matches("<\\w{2,5}?>");

    str.matches("\\d+?[abc]");
    str.matches("\\s+?[abc]");
    str.matches("\\W+?[abc]");

    str.matches("\\W*?[abc]");
    str.matches("\\s*?[abc]");
    str.matches("\\d*?[abc]");

    str.matches("\\d*?\\p{L}");
    str.matches("\\d*?\\P{L}"); // There is an intersection but we currently do not support p{.} and P{.}

    str.matches("\\p{L}*?\\D"); // There is an intersection but we currently do not support p{.} and P{.}
    str.matches("\\P{L}*?\\d"); // There is an intersection but we currently do not support p{.} and P{.}
  }
}
