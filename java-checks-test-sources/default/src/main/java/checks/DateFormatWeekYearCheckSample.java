package checks;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalField;
import java.time.temporal.WeekFields;
import java.util.Date;
import java.util.Locale;


class DateFormatWeekYearCheckSample {
  private static final String COMPLIANT_DATE_FORMAT = "yyyy/MM/dd";
  private static final String COMPLIANT_PATTERN = "Y-ww";
  private static final String NON_COMPLIANT_PATTERN = "YYYY/MM/dd";
  private static final String IRRELEVANT_PATTERN = "m";
  private static final String NON_INITIALIZED_PATTERN = null;
  private String compliantAndNonFinalPattern = "Y-ww";
  private String nonCompliantAndNonFinalPattern = "y-ww";

  void quickFixes() throws ParseException {
    Date date = new SimpleDateFormat("yyyy/MM/dd").parse("2015/12/31");
    String result = new SimpleDateFormat("YYYY/MM/dd").format(date);

    // fix@qf1 {{Replace year format}}

    result = new SimpleDateFormat("YYYY").format(date);

    // fix@qf2 {{Replace year format}}

    result = new SimpleDateFormat("  Y/MM/dd").format(date);

    // fix@qf3 {{Replace year format}}

    DateTimeFormatter.ofPattern("YYYY");

    // fix@qf4 {{Replace year format}}

    DateTimeFormatter.ofPattern("  Y/MM/dd");

    // fix@qf5 {{Replace year format}}

    DateTimeFormatter.ofPattern("YY");

    // fix@qf6 {{Replace year format}}

  }

  void useSimpleDateFormat() throws ParseException {
    SimpleDateFormat sdf = new SimpleDateFormat();
    sdf = new SimpleDateFormat(COMPLIANT_DATE_FORMAT);
    Date date = new SimpleDateFormat("yyyy/MM/dd").parse("2015/12/31");
    String result = new SimpleDateFormat("YYYY/MM/dd").format(date);
    result = new SimpleDateFormat("YYYY").format(date);
    result = new SimpleDateFormat("  Y/MM/dd").format(date);
    result = new SimpleDateFormat("yyyy/MM/dd").format(date);   //Yields '2015/12/31' as expected
    result = new SimpleDateFormat("YYYY-ww").format(date);
    result = new SimpleDateFormat("ww-YYYY").format(date);
  }

  public void useDateTimeFormatter() {
    DateTimeFormatter.ofPattern(COMPLIANT_PATTERN);
    DateTimeFormatter.ofPattern(IRRELEVANT_PATTERN);
    DateTimeFormatter.ofPattern(NON_INITIALIZED_PATTERN);
    DateTimeFormatter.ofPattern(compliantAndNonFinalPattern);
    DateTimeFormatter.ofPattern(nonCompliantAndNonFinalPattern);
    DateTimeFormatter.ofPattern("Y-ww");
    DateTimeFormatter.ofPattern("YY-ww");
    DateTimeFormatter.ofPattern("YYY-ww");
    DateTimeFormatter.ofPattern("YYYY-ww");
    DateTimeFormatter.ofPattern(" YY/MM/dd ".trim());
    DateTimeFormatter.ofPattern(COMPLIANT_PATTERN, Locale.ENGLISH);
    DateTimeFormatter.ofPattern(IRRELEVANT_PATTERN, Locale.ENGLISH);
    DateTimeFormatter.ofPattern(NON_INITIALIZED_PATTERN, Locale.ENGLISH);
    DateTimeFormatter.ofPattern("Y-ww", Locale.ENGLISH);
    DateTimeFormatter.ofPattern("YY-ww", Locale.ENGLISH);
    DateTimeFormatter.ofPattern("YYY-ww", Locale.ENGLISH);
    DateTimeFormatter.ofPattern("YYYY-ww", Locale.ENGLISH);
    DateTimeFormatter.ofPattern(" YY/MM/dd ".trim(), Locale.ENGLISH);

    DateTimeFormatter.ofPattern("YYYY");

    DateTimeFormatter.ofPattern("  Y/MM/dd");

    DateTimeFormatter.ofPattern("YY");

    DateTimeFormatter.ofPattern("Y");

    DateTimeFormatter.ofPattern(NON_COMPLIANT_PATTERN);

    DateTimeFormatter.ofPattern("YYYY", Locale.ENGLISH);

    DateTimeFormatter.ofPattern("  Y/MM/dd", Locale.ENGLISH);

    DateTimeFormatter.ofPattern("YY", Locale.ENGLISH);

    DateTimeFormatter.ofPattern("Y", Locale.ENGLISH);

    DateTimeFormatter.ofPattern(NON_COMPLIANT_PATTERN, Locale.ENGLISH);

  }

  class CompliantChildOfSimpleDateFormat extends SimpleDateFormat {
    public CompliantChildOfSimpleDateFormat() {
      super();
    }
  }

  class GrandChildOfSimpleDateFormat extends SimpleDateFormat {
    public GrandChildOfSimpleDateFormat() {
      super();
    }
  }

  class NonCompliantChildOfSimpleDateFormat extends SimpleDateFormat {
    public NonCompliantChildOfSimpleDateFormat() {
      super("YYYY");
    }
  }
}
