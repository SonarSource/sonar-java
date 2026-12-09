import checks.LegacyDateFields;
import java.util.Date;

class OtherLegacyCreation {
  Object assign(LegacyDateFields response) {
    response.date = new Date();
    return new Date();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
