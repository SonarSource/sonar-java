import checks.LegacyDateFields;
import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

class LegacyNestedGenericField {
  int schedule(Timer timer, TimerTask task, Instant time, LegacyDateFields response) {
    timer.schedule(task, Date.from(time));
    return response.dates.size();
  }
}
