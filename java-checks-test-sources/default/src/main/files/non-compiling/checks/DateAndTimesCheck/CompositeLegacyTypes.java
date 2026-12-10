import checks.LegacyDateApi;
import checks.LegacyDateApi.Response;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

class CompositeLegacyTypes {
  Date[][] localDates; // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^
  Map<String, List<Date[]>> localMap; // Noncompliant {{Use the "java.time" API for date and time.}}
//                          ^^^^^^^^
  List<? extends Date> localUpperBound; // Noncompliant {{Use the "java.time" API for date and time.}}
//                     ^^^^^^^^^^^^^^^
  Map<String, ? super Date> localLowerBound; // Noncompliant {{Use the "java.time" API for date and time.}}
//                          ^^^^^^^^^^^^^^^
  void legacyBoundary(Timer timer, TimerTask task, Instant time) {
    timer.schedule(task, Date.from(time));
  }

  long arrayReturn(LegacyDateApi api) {
    Date[] dates = api.dates();
    return dates[0].getTime(); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^
  }

  int multidimensionalArrayReturn(LegacyDateApi api) {
    Date[][] dates = api.dateMatrix();
    return dates.length;
  }

  int genericReturn(LegacyDateApi api) {
    List<Date> dates = api.dateList();
    return dates.size();
  }

  int nestedGenericField(Response response) {
    Map<String, List<Date[]>> dates = response.dates;
    return dates.size();
  }

  int upperBoundField(Response response) {
    List<? extends Date> dates = response.upperBound;
    return dates.size();
  }

  int lowerBoundField(Response response) {
    Map<String, ? super Date> dates = response.lowerBound;
    return dates.size();
  }
}
