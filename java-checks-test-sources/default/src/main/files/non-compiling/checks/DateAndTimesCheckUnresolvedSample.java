package checks;

import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import org.joda.time.LocalDate;

class DateAndTimesCheckUnresolvedSample {
  LocalDate jodaDate;

  void calls(UnavailableScheduler scheduler, Timer timer, TimerTask task, Instant instant) {
    Date unknownSource = scheduler.loadDate(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^^^^
    scheduler.schedule(Date.from(instant)); // Noncompliant
//                     ^^^^^^^^^^^^^^^^^^
    timer.schedule(task, Date.from(instant), 1L, 2L); // Noncompliant
//                       ^^^^^^^^^^^^^^^^^^
  }

  static class Callback extends UnavailableCallback {
    public Date refresh(Date date) {
      return date;
    }
  }
}
