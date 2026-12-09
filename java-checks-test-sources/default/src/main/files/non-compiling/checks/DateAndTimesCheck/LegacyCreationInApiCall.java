import java.time.Instant;
import java.util.Collections;
import java.util.Date;

class LegacyCreationInApiCall {
  Instant first() {
    return Collections.singletonList(new Date()).get(0).toInstant();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
