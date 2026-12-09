import checks.LegacyDateApi;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

class ProjectLegacyDateCaller {
  long arrayElementTime(LegacyDateApi provider) {
    return provider.dates()[0].getTime();
  }

  int matrixLength(LegacyDateApi provider) {
    return provider.dateMatrix().length;
  }

  int listSize(LegacyDateApi provider) {
    return provider.dateList().size();
  }

  Instant date(LegacyDateApi provider) {
    Date date = provider.dateList().get(0);
    return date.toInstant();
  }

  Instant dates(LegacyDateApi provider) {
    Date[][] dates = provider.dateMatrix();
    List<Date> otherDates = provider.dateList();
    return dates[0][0].toInstant().plusMillis(otherDates.get(0).getTime());
  }

  long upperBound(LegacyDateApi provider) {
    List<? extends Date> dates = provider.dateUpperBound();
    return dates.get(0).getTime();
  }

  int lowerBound(LegacyDateApi provider) {
    Map<String, ? super Date> dates = provider.dateLowerBound();
    return dates.size();
  }
}
