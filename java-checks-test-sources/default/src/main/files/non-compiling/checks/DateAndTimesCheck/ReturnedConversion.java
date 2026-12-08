import java.time.Instant;
import java.util.Date;

class ReturnedConversion {
  Object create(Instant instant) {
    return Date.from(instant);
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
