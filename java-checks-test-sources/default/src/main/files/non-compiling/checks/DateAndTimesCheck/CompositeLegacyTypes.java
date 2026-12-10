import checks.LegacyDateApi;
import checks.LegacyDateApi.Response;
import java.time.Instant;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

class CompositeLegacyTypes {
  void legacyBoundary(Timer timer, TimerTask task, Instant time) {
    timer.schedule(task, Date.from(time));
  }

  long arrayReturn(LegacyDateApi api) {
    return api.dates()[0].getTime(); // Noncompliant {{Use the "java.time" API for date and time.}}
    //         ^^^^^
  }

  int multidimensionalArrayReturn(LegacyDateApi api) {
    return api.dateMatrix().length; // Noncompliant {{Use the "java.time" API for date and time.}}
    //         ^^^^^^^^^^
  }

  int genericReturn(LegacyDateApi api) {
    return api.dateList().size(); // Noncompliant {{Use the "java.time" API for date and time.}}
    //         ^^^^^^^^
  }

  int nestedGenericField(Response response) {
    return response.dates.size(); // Noncompliant {{Use the "java.time" API for date and time.}}
    //              ^^^^^
  }

  int upperBoundField(Response response) {
    return response.upperBound.size(); // Noncompliant {{Use the "java.time" API for date and time.}}
    //              ^^^^^^^^^^
  }

  int lowerBoundField(Response response) {
    return response.lowerBound.size(); // Noncompliant {{Use the "java.time" API for date and time.}}
    //              ^^^^^^^^^^
  }
}
