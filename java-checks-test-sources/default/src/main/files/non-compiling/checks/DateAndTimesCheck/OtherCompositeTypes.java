import checks.LegacyDateApi;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

class OtherCompositeTypes {
  void schedule(Timer timer, TimerTask task, Instant time, LegacyDateApi api, UnavailableApi unavailableApi) {
    timer.schedule(task, Date.from(time));
    api.instants();
    api.instantList();
    api.rawList();
    api.timestamps();
    unavailableApi.values();
  }

  <T extends Comparable<T>> int count(List<T> values, List<?> unknownValues) {
    return values.size() + unknownValues.size();
  }
}
