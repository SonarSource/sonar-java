package checks.regex;

import java.util.regex.Pattern;

public class GraphemeClustersInClassesCheckSample {

  void noncompliant(String str) {
    Pattern.compile("[aaaèaaa]");


    Pattern.compile("[0Ṩ0]");


    Pattern.compile("aaa[è]aaa");
    // two secondary per line: one for the regex location, and one for the cluster location
    Pattern.compile("[èaèaè]");




    Pattern.compile("[èa-dä]");
    Pattern.compile("[èa]" +
      "aaa" +
      "[dè]");

    "abc".replaceFirst("[ä]", "A");
    Pattern.compile("[c̈]");
    Pattern.compile("[e⃝]");
  }

  void compliant(String str) {
    Pattern.compile("[é]");
    Pattern.compile("[e\u0300]");
    Pattern.compile("[e\\u0300]");
    Pattern.compile("[e\\x{0300}]");
    Pattern.compile("[e\u20DD̀]");
    Pattern.compile("[\u0300e]");
    Pattern.compile("[̀̀]");
    Pattern.compile("[̀̀]");

    Pattern.compile("ä");
  }

  @org.hibernate.validator.constraints.URL(regexp = "[èaèaè]")

  String url;


}
