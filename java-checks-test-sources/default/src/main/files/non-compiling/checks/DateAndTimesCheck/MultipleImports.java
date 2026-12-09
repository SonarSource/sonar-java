import java.time.Instant;
import java.util.Calendar;
import java.util.Date;

class MultipleImports {
  Instant timestamp = Instant.EPOCH;
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
