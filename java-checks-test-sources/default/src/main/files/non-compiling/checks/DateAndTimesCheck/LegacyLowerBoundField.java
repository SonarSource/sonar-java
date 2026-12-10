import checks.LegacyDateApi.Response;
import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

class LegacyLowerBoundField {
  int schedule(Timer timer, TimerTask task, Instant time, Response response) {
    timer.schedule(task, Date.from(time));
    return response.lowerBound.size();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
