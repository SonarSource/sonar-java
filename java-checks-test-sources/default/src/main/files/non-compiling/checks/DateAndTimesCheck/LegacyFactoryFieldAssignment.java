import checks.LegacyDateFields;
import java.time.Instant;
import java.util.Date;
import java.util.GregorianCalendar;

class LegacyFactoryFieldAssignment {
  void assign(LegacyDateFields response, Instant time) {
    response.date = Date.from(time);
    response.calendar = GregorianCalendar.getInstance();
  }
}
