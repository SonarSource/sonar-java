package checks;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class LegacyDateFields {
  public Date date;
  public Calendar calendar;
  public Object value;
  public Map<String, List<Date[]>> dates;
  public List<? extends Date> upperBound;
  public static Map<String, ? super Date> lowerBound;
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
