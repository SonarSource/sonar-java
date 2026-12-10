import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Function;
import javax.swing.SpinnerDateModel;

@Label(
  Date.from(Instant.EPOCH)) // Noncompliant {{Use the "java.time" API for date and time.}}
  //   ^^^^
class ConversionMisuses {
  void storedConversion(Instant instant) {
    Object date = Date.from(instant); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                 ^^^^
  }

  Object returnedConversion(Instant instant) {
    return Date.from(instant); // Noncompliant {{Use the "java.time" API for date and time.}}
    //          ^^^^
  }

  Function<Instant, Object> conversionReference() {
    return Date::from; // Noncompliant {{Use the "java.time" API for date and time.}}
    //           ^^^^
  }

  void inferredParameter(Instant instant) {
    Collections.singleton( // Noncompliant {{Use the "java.time" API for date and time.}}
    //          ^^^^^^^^^
      Date.from(instant)); // Noncompliant {{Use the "java.time" API for date and time.}}
      //   ^^^^
  }

  void objectParameter(Map<String, Object> properties, ZonedDateTime time) {
    properties.put("lastModified", GregorianCalendar.from(time)); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                                               ^^^^
  }

  void expressionQualifiedConversion(Timer timer, TimerTask task, Instant time, SpinnerDateModel model) {
    timer.schedule(task, Date.from(time));
    timer.schedule(task, model.getDate() // Noncompliant {{Use the "java.time" API for date and time.}}
    //                         ^^^^^^^
      .from(time)); // Noncompliant {{Use the "java.time" API for date and time.}}
    // ^^^^
  }
}

@interface Label {
  String value();
}
