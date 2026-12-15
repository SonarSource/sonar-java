package checks;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import org.joda.time.LocalDate;

class DateAndTimesCheckUnresolvedSample {
  LocalDate jodaDate;

  void calls(UnavailableScheduler scheduler, Timer timer, TimerTask task, Instant instant) {
    Date unknownSource = scheduler.loadDate();
    scheduler.schedule(Date.from(instant));
    timer.schedule(task, Date.from(instant), 1L, 2L);
    Timestamp.from(instant);
  }

  static class Callback extends UnavailableCallback {
    public Date refresh(Date date) {
      return date;
    }
  }
}
