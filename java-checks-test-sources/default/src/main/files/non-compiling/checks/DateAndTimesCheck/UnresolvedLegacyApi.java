import java.time.Instant;
import java.util.Date;

class UnresolvedLegacyApi {
  void schedule(UnavailableScheduler scheduler, Instant time) {
    scheduler.startAt(Date.from(time));
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
