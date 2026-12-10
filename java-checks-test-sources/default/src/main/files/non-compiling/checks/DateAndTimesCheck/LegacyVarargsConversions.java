import checks.LegacyCalendarApi;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.GregorianCalendar;

class LegacyVarargsConversions {
  void setCalendars(LegacyCalendarApi api, ZonedDateTime time) {
    GregorianCalendar first = GregorianCalendar.from(time);
    GregorianCalendar second = GregorianCalendar.from(time.plusDays(1));
    GregorianCalendar third = GregorianCalendar.from(time.plusDays(2));
    api.setCalendars(first, second, third);
    Calendar[] packed = {second, third};
    api.setCalendars(first, packed);
  }
}
