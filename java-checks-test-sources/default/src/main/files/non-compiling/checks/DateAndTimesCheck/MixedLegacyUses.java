import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

class MixedLegacyUses {
  java.util.Calendar first, second; // Noncompliant {{Use the "java.time" API for date and time.}}
  //        ^^^^^^^^

  int firstMonth = java.util.Calendar.JANUARY; // Noncompliant {{Use the "java.time" API for date and time.}}
  //                                  ^^^^^^^

  void schedule(Timer timer, TimerTask task, Instant time) {
    timer.schedule(task, Date.from(time));
  }
}
