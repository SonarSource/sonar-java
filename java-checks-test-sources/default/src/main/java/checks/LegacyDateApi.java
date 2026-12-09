package checks;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface LegacyDateApi {
  Date[] dates();

  Date[][] dateMatrix();

  List<Date> dateList();

  Instant[] instants();

  List<Instant> instantList();

  List rawList();

  Timestamp[] timestamps();

  class Response {
    public Map<String, List<Date[]>> dates;
    public List<? extends Date> upperBound;
    public Map<String, ? super Date> lowerBound;
  }
}
