import java.util.Calendar.Builder;

class LegacyNestedTypeImport {
  Builder builder = new Builder(); // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^^^^
}
