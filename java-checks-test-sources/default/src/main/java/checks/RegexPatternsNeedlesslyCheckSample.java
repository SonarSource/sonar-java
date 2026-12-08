package checks;

import java.util.regex.Pattern;

class RegexPatternsNeedlesslyCheckSample {

  private static final String STRCONST = "constant";
  private static final String ONE_CHAR_STRCONST = "a";
  private final String finalField = "";
  private static String staticNotFinal = "";

  private static final Pattern myRegex = Pattern.compile("myRegex");
  private static final Pattern myRegex1 = ((Pattern.compile("myRegex")));
  private static final Pattern myRegex2;
  private final Pattern myRegex3 = Pattern.compile("myRegex");
  private static Pattern myRegex4 = Pattern.compile("myRegex");
  private static final boolean bool1 = "".matches("myRegex2");
  private static final String str1 = "".replaceFirst("a", "b");
  private static final String str2 = "".replaceAll("a", "b");

  static {
    myRegex2 = ((Pattern.compile("myRegex")));
    Pattern localPattern = Pattern.compile(".*");
  }

  void foo(String param) {
    Pattern regex = Pattern.compile("regex1");
    Pattern.compile(STRCONST);
    Pattern.compile(param);
    Pattern.compile(finalField);
    Pattern.compile(staticNotFinal);
    Pattern.compile(RegexPatternsNeedlesslyCheckSample.STRCONST);
    Pattern.compile(this.finalField);
    Pattern.compile(RegexPatternsNeedlesslyCheckSample.staticNotFinal);
    Pattern regex3 = Pattern.compile(param);
    Pattern regex4 = Pattern.compile(param.toString());

    param.matches(param);
    param.matches("myRegex2");
    param.matches(STRCONST);
    param.matches(RegexPatternsNeedlesslyCheckSample.STRCONST);
    param.matches(finalField);
    param.matches(staticNotFinal);

    param.replaceFirst("a", "b");
    param.replaceFirst(STRCONST, "b");
    param.replaceFirst(finalField, " ");
    param.replaceFirst(staticNotFinal, " ");

    param.replaceAll("a", " ");
    param.replaceAll(STRCONST, "b");
    param.replaceAll(finalField, " ");
    param.replaceAll(staticNotFinal, " ");

    param.split("aa");
    param.split(STRCONST);
    param.split(finalField);
    param.split(staticNotFinal);

    // RegEx metacharacters
    param.split("$");
    param.split("*");
    param.split(".");
    param.split("a");
    param.split(ONE_CHAR_STRCONST);

    param.split("\2");
    param.split("\\");
    param.split("/a");
    param.split("\\a");

    param.split("\\a");
    param.split("\\2");
    param.split("\\-");
    param.split("\\*");
    param.split("\\.");
    param.split("\\=");
    param.split("\\_");
    param.split("\\{");
    param.split("\\" + '\uD801');
    param.split("\\" + '\uDFFE');
    param.split("\\|");
    param.split("\\\\");
    param.split("//++");
    param.split("\\?q");
    param.split("\t");
    param.split("\n");
  }

  private static final Pattern COMPILED = Pattern.compile(".*");
  enum E {

    INSTANCE1(Pattern.compile(".*")),
    INSTANCE2(COMPILED);

    private final Pattern pattern;
    E(Pattern pattern) {
      this.pattern = pattern;
    }
  }
}
