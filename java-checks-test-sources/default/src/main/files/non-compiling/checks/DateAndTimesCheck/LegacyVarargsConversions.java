import checks.LegacyCalendarApi;
import java.time.ZonedDateTime;
import java.util.GregorianCalendar;

class LegacyVarargsConversions {
  void setCalendars(LegacyCalendarApi api, ZonedDateTime time) {
    api.setCalendars(GregorianCalendar.from(time), GregorianCalendar.from(time.plusDays(1)), GregorianCalendar.from(time.plusDays(2)));
  }
}
