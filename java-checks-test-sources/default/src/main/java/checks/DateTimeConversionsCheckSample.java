package checks;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;

public class DateTimeConversionsCheckSample {

  private Instant instant;
  private TemporalAccessor temporalAccessor;
  private LocalDate date;
  private LocalTime time;
  private LocalDateTime dateTime;
  private MonthDay monthDay;
  private Year year;
  private YearMonth yearMonth;
  private ZonedDateTime zonedDateTime;
  private OffsetDateTime offsetDateTime;
  private OffsetTime offsetTime;
  private ZoneId zoneId;
  private ZoneOffset zoneOffset;

  void instant() {
    Instant.from(date);

    Instant.from(time);

    Instant.from(dateTime);

    Instant.from(DayOfWeek.MONDAY);

    Instant.from(Month.JANUARY);

    Instant.from(monthDay);

    Instant.from(year);

    Instant.from(yearMonth);

    Instant.from((TemporalAccessor) date);


    Instant.from(zonedDateTime);
    Instant.from(temporalAccessor);
    Instant.from(offsetDateTime);
    Instant.from(zonedDateTime);
    Instant.from(date.atStartOfDay(ZoneId.systemDefault()));
    date.atStartOfDay(zoneId).toInstant();
    date.atStartOfDay().toInstant(ZoneOffset.UTC);
  }

  void localDateTimeTypes() {
    LocalDate.from(instant);

    LocalTime.from(instant);

    LocalDateTime.from(instant);

    DayOfWeek.from(instant);

    Month.from(instant);

    MonthDay.from(instant);

    Year.from(instant);

    YearMonth.from(instant);

    LocalDate.from((TemporalAccessor) instant);


    LocalDateTime.from(ZonedDateTime.now());
    LocalDate.from(instant.atZone(zoneId));
    LocalTime.from(instant.atZone(zoneId));
    LocalDateTime.ofInstant(instant, zoneId);
    LocalDateTime.from(instant.atOffset(zoneOffset));
    Year.from(instant.atZone(zoneId));
  }

  void zoneAwareDateTimeTypes() {
    ZonedDateTime.from(instant);

    ZonedDateTime.from(dateTime);

    OffsetDateTime.from(instant);

    OffsetTime.from(instant);

    ZonedDateTime.from(((TemporalAccessor) instant));


    ZonedDateTime.ofInstant(instant, zoneId);
    ZonedDateTime.from(dateTime.atZone(zoneId));
    OffsetDateTime.from(instant.atOffset(ZoneOffset.UTC));
    OffsetTime.from(instant.atOffset(ZoneOffset.UTC));
  }

}
