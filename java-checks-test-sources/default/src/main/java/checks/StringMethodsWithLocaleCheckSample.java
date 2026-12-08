package checks;

import static java.lang.String.format;

class StringMethodsWithLocaleCheckSample {

  private static final String MY_TEMPLATE = "%t";

  void foo(java.util.Date date) {
    String myString ="";
    myString.toLowerCase();

    myString.toUpperCase();
    myString.toLowerCase(java.util.Locale.US);
    myString.toUpperCase(java.util.Locale.US);

    myString.format("foo");
    myString.format("foo", "bar", "qix");
    myString.format(java.util.Locale.US, "foo", "bar", "qix");
    format("foo");

    // dates
    myString.format("%t", date);

    myString.format(java.util.Locale.US, "%T", date);
    format("%t" + 42, date);

    format("%1$tDc", date);

    // integer values : only when comma is used
    format("%d", 42);
    format("%0+(15d", 42);
    format("%%0+,(15d", 42);
    format("%1$0+,(15d", 42);
    format("%1$+,(015d", 42);

    // any floating point format
    format("this will display my value in dollar: %f$" + " (dollars)", 42.01234f);
    format("this will display my value in dollar: %0+,(15.25f$" + " (dollars)", 12345.01234f);

    format(MY_TEMPLATE, date);
  }
}
