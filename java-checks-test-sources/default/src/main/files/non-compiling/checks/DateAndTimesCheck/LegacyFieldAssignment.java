import checks.LegacyDateFields;
import java.util.Collections;
import java.util.Date;

class LegacyFieldAssignment {
  void assign(LegacyDateFields response) {
    response.upperBound = Collections.emptyList();
    response.date = new Date();
    response.date = (new java.util.Date());
  }
}
