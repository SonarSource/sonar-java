import java.text.*;
import java.time.Instant;

class SimpleDateFormatConstructor {
  Instant parse(String text) throws ParseException {
    return new SimpleDateFormat("yyyy-MM-dd").parse(text).toInstant();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
