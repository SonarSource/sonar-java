import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

import static checks.LegacyDateFields.lowerBound;

class LegacyLowerBoundField {
  int schedule(Timer timer, TimerTask task, Instant time) {
    timer.schedule(task, Date.from(time));
    return lowerBound.size();
  }
}
