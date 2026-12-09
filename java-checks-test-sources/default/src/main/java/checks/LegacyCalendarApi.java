package checks;

import java.util.Calendar;

public interface LegacyCalendarApi {
  void setCalendars(Calendar first, Calendar... others);
}
