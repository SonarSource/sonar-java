package checks;

import java.util.List;

class LiteralToStringByConcatenationCheckSample {

  private static final String EMPTY = "";
  static final String CONSTANT = "" + 42;

  static final String PARENTHESIZED_CONSTANT = ("" + 42);

  final String instanceField = "" + 42;
  static String staticField = "" + 42;
  static final Runnable LAMBDA = () -> System.out.println("" + 42);
  static final List<String> LIST = List.of("" + 1);
  static final String FORMATTED = String.format("%s", "" + 42);
  static final String[] ARRAY = {"" + 1};
  static final String CONDITIONAL = true ? "" + 1 : "x";

  static final String NESTED = "a" + ("" + 1);

  static final String REPEATED = ("" + 1) + ("" + 2);

  static final String LONGER = "" + 3 + 4;

  static final String TRAILING = 3 + "" + 4;

  static final String ARITHMETIC = (1 + 2) + ("" + 4);

  static final String BOOLEAN = "" + true;

  static final String CHARACTER = "" + 'A';

  static final String FLOAT = "" + 3.14f;

  static final String DOUBLE = "" + 2.5d;

  static final String LONG = "" + 42L;

  static final String HEX = "" + 0xff;

  static final String ESCAPED = "\"\\\n" + ("" + '\t');

  static final String CONTROL = "" + '\0';

  static final String DYNAMIC = System.getProperty("prefix") + ("" + 1);

  static final String ORDINARY = "a" + "b";
  static final String LITERAL = "a1";
  static final String NON_CONSTANT = ("" + 1) + (1 / 0);

  static final String UNICODE = "" + '\u0041';

  static final String OTHER_ESCAPES = "" + '\r' + '\b' + '\f';

  static final String WITH_TEXT_BLOCK = """
    text""" + ("" + 1);

  static final int SELECTOR = 1;
  static final String SWITCHED = switch (SELECTOR) {
    case 1 -> "" + 1;
    default -> "";
  };

  interface Constants {
    String INTERFACE_CONSTANT = "" + 42;

  }

  @interface WithDefault {
    String value() default "" + 1;

    String[] values() default {"" + 1};

  }

  @SuppressWarnings("" + 1)

  void annotated() {
  }

  @SuppressWarnings(value = "" + 1)

  void named() {
  }

  @SuppressWarnings({"" + 1})

  void arrayAnnotation() {
  }

  @SuppressWarnings(value = {"" + 1,

    ("" + 2)})

  void namedArrayAnnotation() {
  }

  void assignmentInArguments(String s) {
    System.out.println(s = "" + 1);
  }

  String switchOnString(String input) {
    switch (input) {
      case "" + 42:

        return "" + 1;
      default:
        return input;
    }
  }

  void loopVariable() {
    for (String s = "" + 0; s.isEmpty(); ) {
      break;
    }
  }

  String convertLiterals(int value) {
    String itemCount = "" + 123;

    String enabled = "" + true;

    String ratio = "" + 3.14f;

    String initial = "" + 'A';

    String timeout = 42L + "";

    String rate = ("") + (2.5d);

    return itemCount + enabled + ratio + initial + timeout + rate;
  }

  String longerConcatenations() {
    String leading = "" + 3 + 4;

    String trailing = 3 + "" + 4;

    String computedFirst = 3 + 4 + "";
    return leading + trailing + computedFirst;
  }

  String explicitOrOrdinaryConcatenation(int value) {
    String explicitInteger = Integer.toString(123);
    String explicitBoolean = Boolean.toString(true);
    String explicitGeneric = String.valueOf(3.14f);
    String prefixed = "items=" + 123;
    String variable = "" + value;
    String absent = "" + null;
    String text = "" + "ready";
    String block = "" + """
      ready""";
    String constant = EMPTY + 123;
    String computed = "" + (1 + 2);
    return explicitInteger + explicitBoolean + explicitGeneric + prefixed + variable + absent + text + block + constant + computed;
  }
}
