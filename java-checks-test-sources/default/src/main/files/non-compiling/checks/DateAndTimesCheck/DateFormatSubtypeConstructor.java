import java.text.FieldPosition;
import java.text.ParsePosition;

class DateFormatSubtypeConstructor {
  Object create() {
    return new java.text.DateFormat() {
      @Override
      public StringBuffer format(java.util.Date date, StringBuffer buffer, FieldPosition position) {
        return buffer;
      }

      @Override
      public java.util.Date parse(String source, ParsePosition position) {
        return null;
      }
    };
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
