import java.time.Instant;
import java.util.Date;

class StoredConversion {
  void create(Instant instant) {
    Object date = Date.from(instant);
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
