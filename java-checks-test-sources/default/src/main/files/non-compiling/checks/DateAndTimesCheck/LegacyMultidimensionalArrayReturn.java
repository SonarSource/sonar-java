import checks.LegacyDateApi;
import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

class LegacyMultidimensionalArrayReturn {
  int schedule(Timer timer, TimerTask task, Instant time, LegacyDateApi api) {
    timer.schedule(task, Date.from(time));
    return api.dateMatrix().length;
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
