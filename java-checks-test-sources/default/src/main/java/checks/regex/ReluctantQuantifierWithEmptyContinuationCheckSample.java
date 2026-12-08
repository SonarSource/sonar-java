package checks.regex;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.validation.constraints.Email;
import org.apache.commons.lang3.RegExUtils;

public class ReluctantQuantifierWithEmptyContinuationCheckSample {

  void noncompliant(String str) {
    // ====== Reluctant quantifier that will only ever match the empty string ======
    // Partial match
    Pattern.compile(".*?").matcher(str).find();
    Pattern.compile(".+?").matcher(str).find();
    Pattern.compile(".{4}?").matcher(str).find();
    Pattern.compile(".{2,4}?").matcher(str).find();
    Pattern.compile(".*?x?").matcher(str).find();

    Pattern.compile(".*?()").matcher(str).find();
    Pattern.compile(".*?x?^").matcher(str).find();
    str.split(".*?x?^");
    Matcher mPartial = Pattern.compile(".*?").matcher(str);
    mPartial.find();
    RegExUtils.removeAll(str, ".*?");
    Pattern p = Pattern.compile(".*?");
    RegExUtils.removeAll(str, p);

    // ====== Unnecessarily reluctant quantifier ======
    // Full match (implicitly end with end anchor "$")
    str.matches(".*?");
    Matcher mFull = Pattern.compile(".*?").matcher(str);
    mFull.matches();
    str.matches(".*?()");
    str.matches(".*?()*");
    str.matches(".*?((?=))*");
    str.matches(".*?(?!x)");
    // Followed explicitly by end anchor ("$")
    Pattern.compile(".*?$").matcher(str).matches();
    Pattern.compile(".*?()$").matcher(str).matches();
    // The match type does not change anything
    Pattern.compile(".*?$").matcher(str).find();
    Pattern.compile(".*?()$").matcher(str).find();
    // Even when the match type is both or unknown, the reluctant quantifier is still useless if we have an explicit "$"
    Matcher mBoth = Pattern.compile(".*?$").matcher(str);
    mBoth.find();
    mBoth.matches();
    Pattern.compile(".*?$").matcher(str);
    Pattern.compile(".*?()$").matcher(str);
  }
  // Full match
  @Email(regexp = ".*?")
  void fullMatch() { }

  @jakarta.validation.constraints.Email(regexp = ".*?")
  void fullMatchJakarta() { }

  Matcher compliant(String str) {
    str.matches(".*?x");
    str.matches(".*?x?");
    str.split(".*?x");
    str.matches("(.*?)x?");
    str.matches(".*?x*");
    Pattern.compile("(.*?)x?").matcher(str).matches();
    Matcher m = Pattern.compile(".*?").matcher(str);
    m.find();
    m.matches();

    Pattern.compile(".*?");

    Matcher m2 = Pattern.compile(".*?").matcher(str);
    return m2;
  }

}
