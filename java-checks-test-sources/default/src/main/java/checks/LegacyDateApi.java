package checks;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface LegacyDateApi {
  Date[] dates();

  default Instant instant() {
    Date date = dateList().get(0);
    return date.toInstant();
  }

  Date[][] dateMatrix();

  List<Date> dateList();

  List<? extends Date> dateUpperBound();

  Map<String, ? super Date> dateLowerBound();

  Instant[] instants();

  List<Instant> instantList();

  List rawList();

  Timestamp[] timestamps();
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
