import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

class MixedLegacyUses {
  java.util.Calendar otherUse;

  void schedule(Timer timer, TimerTask task, Instant time) {
    timer.schedule(task, Date.from(time));
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
