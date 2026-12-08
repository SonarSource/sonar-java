package checks.regex;

import java.util.regex.Pattern;
import javax.validation.constraints.Email;

public class EscapeSequenceControlCharacterCheckSample {

  void nonCompliant() {
    Pattern.compile("\\ca");

    Pattern.compile("ab\\cbde");

    Pattern.compile("\\cb");
    Pattern.compile("\\cx");
    Pattern.compile("\\c!");
    Pattern.compile("\\c-");
  }

  void compliant() {
    Pattern.compile("\\cA");
    Pattern.compile("\\cG");
    Pattern.compile("\\cX");
    Pattern.compile("\\c@");
    Pattern.compile("\\c[");
    Pattern.compile("\\c\\");
    Pattern.compile("\\c]");
    Pattern.compile("\\c^");
    Pattern.compile("\\c_");

    // Not control character
    Pattern.compile("\\da");
    Pattern.compile("\\\\ca");
  }

  @Email(regexp = "\\ca")

  String email;

}
