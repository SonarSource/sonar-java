import checks.LegacyDateFields;
import java.util.Date;
import java.util.List;

class LegacyUpperBoundField {
  int size(LegacyDateFields response) {
    List<? extends Date> dates = response.upperBound;
    return dates.size();
  }
}
