package checks;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.Temporal;

public class SimpleTemporalInstantiationCheckSample {

  static Temporal[] method(Instant instant, ZoneId zoneId, Clock clock) {
    return new Temporal[]{

      LocalDate.now(),
      LocalDate.from(Instant.now()),
      LocalDate.from(LocalDate.now()),

      // fix@qf0 {{Replace with now()}}

      LocalDate.from(LocalTime.now()),
      LocalDate.from(YearMonth.now()),
      LocalDate.from(Year.now()),


      LocalDate.from(Instant.now(clock)),
      LocalDate.from(ZonedDateTime.now(clock)),
      LocalDate.from(OffsetDateTime.now(clock)),
      LocalDate.from(clock.instant()),
      LocalDate.now(clock),
      LocalTime.now(clock),
      YearMonth.now(clock),
      Year.now(clock),

      LocalDate.from(LocalDate.now(clock)),

      // fix@qf1 {{Replace with now(clock)}}

      LocalDate.from(LocalTime.now(clock)),
      LocalDate.from(YearMonth.now(clock)),
      LocalDate.from(Year.now(clock)),

      LocalDate.from(instant),
      LocalDate.from(instant.atZone(ZoneId.of("UTC"))),
      LocalDate.from(zonedDateTime()),

      LocalDate.now(),
      LocalDate.from(LocalDate.now()),

      LocalDate.now(ZoneId.of("UTC")),
      LocalDate.from(Instant.now().atZone(ZoneId.of("UTC"))),

      // fix@qf2 {{Replace with now(ZoneId.of("UTC"))}}


      LocalDate.now(ZoneId.of("UTC")),
      LocalDate.from(ZonedDateTime.now(zoneId)),

      // fix@qf3 {{Replace with now(zoneId)}}


      LocalDate.now(ZoneId.of("UTC")),
      LocalDate.from(OffsetDateTime.now(ZoneId.of("Asia/Tokyo"))),

      LocalTime.now(),
      LocalTime.from(Instant.now()),

      LocalTime.now(),
      LocalTime.from(LocalTime.now()),

      LocalTime.now(zoneId),
      LocalTime.from(LocalTime.now(zoneId)),

      LocalTime.now(ZoneId.of("UTC")),
      LocalTime.from(Instant.now().atZone(ZoneId.of("UTC"))),

      LocalTime.now(ZoneId.of("UTC")),
      LocalTime.from(ZonedDateTime.now(ZoneId.of("UTC"))),

      LocalTime.now(ZoneId.of("UTC")),
      LocalTime.from(OffsetDateTime.now(ZoneId.of("UTC"))),

      YearMonth.now(),
      YearMonth.from(Instant.now()),

      YearMonth.now(),
      YearMonth.from(YearMonth.now()),

      YearMonth.now(ZoneId.of("UTC")),
      YearMonth.from(Instant.now().atZone(ZoneId.of("UTC"))),

      YearMonth.now(ZoneId.of("UTC")),
      YearMonth.from(ZonedDateTime.now(ZoneId.of("UTC"))),

      YearMonth.now(ZoneId.of("UTC")),
      YearMonth.from(OffsetDateTime.now(ZoneId.of("UTC"))),

      YearMonth.now(ZoneId.of("UTC")),
      YearMonth.from(LocalDate.now(ZoneId.of("UTC"))),

      Year.now(),
      Year.from(Instant.now()),

      Year.now(),
      Year.from(Year.now()),

      Year.now(zoneId),
      Year.from(Year.now(zoneId)),

      Year.now(ZoneId.of("UTC")),
      Year.from(Instant.now().atZone(ZoneId.of("UTC"))),

      Year.now(ZoneId.of("UTC")),
      Year.from(ZonedDateTime.now(ZoneId.of("UTC"))),

      Year.now(ZoneId.of("UTC")),
      Year.from(OffsetDateTime.now(ZoneId.of("UTC"))),

      Year.now(ZoneId.of("UTC")),
      Year.from(LocalDate.now(ZoneId.of("UTC"))),

      Year.now(ZoneId.of("UTC")),
      Year.from(YearMonth.now(ZoneId.of("UTC")))
    };
  }

  public static ZonedDateTime zonedDateTime() {
    return ZonedDateTime.now(ZoneId.of("UTC"));
  }

}
