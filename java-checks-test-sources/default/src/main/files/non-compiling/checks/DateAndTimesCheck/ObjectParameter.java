import java.time.ZonedDateTime;
import java.util.GregorianCalendar;
import java.util.Map;

class ObjectParameter {
  void put(Map<String, Object> properties, ZonedDateTime time) {
    properties.put("lastModified", GregorianCalendar.from(time));
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
