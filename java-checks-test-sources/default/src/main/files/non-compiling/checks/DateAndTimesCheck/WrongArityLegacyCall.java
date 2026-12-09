import java.text.DateFormat;
import java.time.ZonedDateTime;
import java.util.GregorianCalendar;

class WrongArityLegacyCall {
  void setCalendar(DateFormat formatter, ZonedDateTime time) {
    formatter.setCalendar(GregorianCalendar.from(time), null);
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
