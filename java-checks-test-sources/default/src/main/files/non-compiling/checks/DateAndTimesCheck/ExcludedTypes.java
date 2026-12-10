import java.sql.Timestamp;
import org.joda.time.LocalDate;

class ExcludedTypes {
  LocalDate currentDate = LocalDate.now();

  void initTimestamp() {
    Timestamp timestamp = new Timestamp(System.currentTimeMillis());
  }
}
