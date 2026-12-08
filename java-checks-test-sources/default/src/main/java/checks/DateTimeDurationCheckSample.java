package checks;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

class DateTimeDurationCheckSample {

  private static final ZoneId UTC = ZoneId.of("UTC");

  void nonCompliantExamples(LocalDateTime localDateTime1, LocalDateTime localDateTime2) {
    Duration duration = Duration.between(LocalDateTime.now(), LocalDateTime.now().plusDays(1));

    Duration duration2 = Duration.between(LocalDateTime.now().atZone(UTC), LocalDateTime.now().plusDays(1));

    long nanos = ChronoUnit.NANOS.between(LocalDateTime.now(), LocalDateTime.now().plusNanos(1));

    long nanos2 = ChronoUnit.NANOS.between(LocalDateTime.now(), LocalDateTime.now().plusNanos(1).atZone(UTC));

    long micros = ChronoUnit.MICROS.between(localDateTime1, localDateTime2);

    long millis = ChronoUnit.MILLIS.between(localDateTime1, localDateTime2);

    long seconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), LocalDateTime.now().plusSeconds(5));

    long minutes = ChronoUnit.MINUTES.between(LocalDateTime.now(), LocalDateTime.now().plusMinutes(5));

    long hours = ChronoUnit.HOURS.between(localDateTime1, localDateTime2);

    long halfDays = ChronoUnit.HALF_DAYS.between(localDateTime1, localDateTime2);

    long days = ChronoUnit.DAYS.between(localDateTime1, localDateTime2);

    long days2 = ChronoUnit.DAYS.between(localDateTime1, localDateTime2.atZone(UTC));

  }

  void compliantExamples(LocalDateTime localDateTime1, LocalDateTime localDateTime2) {
    Duration duration = Duration.between(LocalTime.now(), LocalTime.now().plusHours(1));
    long weeks = ChronoUnit.WEEKS.between(localDateTime1, localDateTime2);
    long months = ChronoUnit.MONTHS.between(localDateTime1, localDateTime2);
    long years = ChronoUnit.YEARS.between(localDateTime1, localDateTime2);
    long decades = ChronoUnit.DECADES.between(localDateTime1, localDateTime2);
    long centuries = ChronoUnit.CENTURIES.between(localDateTime1, localDateTime2);
    long millenia = ChronoUnit.MILLENNIA.between(localDateTime1, localDateTime2);
  }

}
