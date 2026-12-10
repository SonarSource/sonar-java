import java.text.DateFormat;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;

class UnresolvedConversionTargets {
  void missingApi(UnavailableScheduler scheduler, Instant time) {
    Date start = Date.from(time); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^
    scheduler.startAt(start);
    Date fromUnresolvedMethod = scheduler.read(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^^^^^^^^^^^
    Date fromUnresolvedField = scheduler.date; // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^^^^^^^^^^
  }

  void wrongArity(DateFormat formatter, ZonedDateTime time) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                           ^^^^^^^^^
    GregorianCalendar calendar = GregorianCalendar.from(time); // Noncompliant {{Use the "java.time" API for date and time.}}
//                    ^^^^^^^^
    formatter.setCalendar(calendar, null); // Noncompliant {{Use the "java.time" API for date and time.}}
//  ^^^^^^^^^
  }

  void unresolvedCalls() {
    missing(new Date());
    new Unavailable(new Date());
    WithUnavailableReturn.convert(new Date());
  }

  void invalidAssignment() {
    Date date = new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^
    date += "";
  }

  void invalidCondition() {
    Object value = new Date() ? "then" : "else";
  }
}

class WithUnavailableReturn {
  static Unavailable convert(Object date) {
    return null;
  }
}

class IncompleteReturn {
  {
    return new Date();
  }
}

@When(DateConstants.DATE)
class AnnotationExample {}

@interface When {
  String value();
}

class DateConstants {
  static final Date DATE = new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//                  ^^^^
}
