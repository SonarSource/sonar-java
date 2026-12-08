package checks;

import java.io.File;

class InappropriateRegexpCheckSample {

  private static final String MY_REGEX = ".";

  void replaceAll() {
    "".replaceAll(".", "");

    "".replaceAll("|", "_");

    "".replaceAll(File.separator, "");

    "".replaceAll("\\.", "");
    "".replaceAll("\\|", "");

    "".replaceAll(MY_REGEX, "");
  }
  void replaceFirst() {
    "".replaceFirst(".", "");

    "".replaceFirst("|", "_");

    "".replaceFirst(File.separator, "");

    "".replaceFirst("\\.", "");
    "".replaceFirst("\\|", "");
  }
}
