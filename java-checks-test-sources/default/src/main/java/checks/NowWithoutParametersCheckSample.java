package checks;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import static java.time.ZonedDateTime.now;

public class NowWithoutParametersCheckSample {

  void nowWithoutParameters() {
    LocalDateTime dateTime = LocalDateTime.now();

    LocalDate date = LocalDate.now();

    LocalTime time = LocalTime.now();

    MonthDay monthDay = MonthDay.now();

    OffsetDateTime offsetDateTime = OffsetDateTime.now();

    OffsetTime offsetTime = OffsetTime.now();

    Year year = Year.now();

    YearMonth yearMonth = YearMonth.now();

    ZonedDateTime zonedDateTime = ZonedDateTime.now();

    ZonedDateTime zonedDateTime1 = now();

  }

  void nowWithParameters(Clock clock, ZoneId zoneId) {
    LocalDateTime dateTime = LocalDateTime.now(ZoneId.systemDefault());
    LocalDate date = LocalDate.now(clock);
    LocalTime time = LocalTime.now(ZoneId.of("Europe/Zurich"));
    MonthDay monthDay = MonthDay.now(ZoneId.of("UTC"));
    OffsetDateTime offsetDateTime = OffsetDateTime.now(zoneId);
  }

  void nowOnInstant() {
    Instant instant = Instant.now();
  }

  Year nowOnOtherPatterns() {
    System.out.println(OffsetTime.now());

    String formatted = ZonedDateTime.now().format(DateTimeFormatter.ISO_DATE);

    return Year.now();

  }

}
