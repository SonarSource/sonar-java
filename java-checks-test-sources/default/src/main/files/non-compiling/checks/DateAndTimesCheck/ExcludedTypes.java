import java.sql.Timestamp;
import java.time.Instant;
import org.joda.time.LocalDate;

class ExcludedTypes {
  LocalDate currentDate = LocalDate.now();

  void initTimestamp() {
    Timestamp timestamp = new Timestamp(System.currentTimeMillis());
  }

  Timestamp timestamp() {
    return new Timestamp(System.currentTimeMillis());
  }

  Instant instant() {
    return Instant.now();
  }
}
