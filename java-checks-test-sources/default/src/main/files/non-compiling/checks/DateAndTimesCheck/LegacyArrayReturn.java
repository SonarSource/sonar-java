import checks.LegacyDateApi;
import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

class LegacyArrayReturn {
  long schedule(Timer timer, TimerTask task, Instant time, LegacyDateApi api) {
    timer.schedule(task, Date.from(time));
    return api.dates()[0].getTime();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
