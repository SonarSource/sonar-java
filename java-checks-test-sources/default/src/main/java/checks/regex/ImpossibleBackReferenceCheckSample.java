package checks.regex;

public class ImpossibleBackReferenceCheckSample {

  void noncompliant(String str) {
    str.matches("\\1" +

      "(.)");

    str.matches("\\k<name>" +

      "(?<name>.)");

    str.matches("(.)|" +

      "\\1");

    str.matches("\\1");

    str.matches("\\2(.)");

    str.matches("(.)\\2(.)");
    str.matches("(?<x>.)\\k<y>(?<y>.)");
    str.matches("(?<nothername>)\\k<name>");

    str.matches("\\k<name>(?<name>.)");
    str.matches("(?<name>.)|\\k<name>");
    str.matches("(?:\\1(.))*");
    str.matches("\\1|(.)");
    str.matches("(.)\\2(.)\\1");
    str.matches("(?:\\1\\2|x(.))*");
    str.matches("(.)(?:\\1\\2\\3|x(.))*");
    str.matches("(\\1)");
    str.matches("(\\1)*");
    str.matches("(?:\\1|x(.))?");
    str.matches("(?:\\1|x(.)){1,1}");
  }

  void compliant(String str) {
    str.matches("(.)\\1");
    str.matches("(?:(.)\\1)*");
    str.matches("(.)\\1(.)\\2");
    str.matches("(?:x(.)|\\1)*");
    str.matches("(?<name>)\\k<name>");
    str.matches("(?<name>)\\1");
    // This produces an FP in IntelliJ
    str.matches("(?:\\1|x(.))*");
    str.matches("(?:\\1|x(.))+");
    str.matches("(?:\\1|x(.)){0,2}");
    str.matches("(?:\\1|x(.)){1,2}");
    str.matches("(?:\\1\\2|(x)(.))*");
    str.matches("(.)(?:\\1\\2|x(.))*");
    str.matches("(1)\\11");
    str.matches("(1)(2)(3)(4)(5)(6)(7)(8)(9)(a)\\11(b)");
    str.matches("(1)(2)(3)(4)(5)(6)(7)(8)(9)(a)(b)\\11");
  }

  @org.hibernate.validator.constraints.URL(regexp = "\\1(.)")

  String url;

}
