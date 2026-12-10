import java.text.DateFormat;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;

class UnresolvedConversionTargets {
  void missingApi(UnavailableScheduler scheduler, Instant time) {
    scheduler.startAt(Date.from(time)); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                     ^^^^
  }

  void wrongArity(DateFormat formatter, ZonedDateTime time) {
    formatter.setCalendar(GregorianCalendar.from(time), null); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                                      ^^^^
  }
}
