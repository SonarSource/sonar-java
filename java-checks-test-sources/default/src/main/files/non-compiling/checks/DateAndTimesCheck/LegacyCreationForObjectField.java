import checks.LegacyDateFields;
import java.util.Date;

class LegacyCreationForObjectField {
  void assign(LegacyDateFields response) {
    response.value = new Date();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
