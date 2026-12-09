import java.time.Instant;
import java.util.Collections;
import java.util.Date;

class InferredParameter {
  void useGenericApi(Instant instant) {
    Collections.singleton(Date.from(instant));
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
