package checks;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;

import static java.time.temporal.ChronoUnit.MINUTES;
import static java.time.temporal.ChronoUnit.YEARS;
import static checks.DurationGetTemporalUnitCheckSample.CustomUnit.CUSTOM_MINUTES;

class DurationGetTemporalUnitCheckSample {

  private static final TemporalUnit STORED_UNIT = ChronoUnit.MINUTES;

  long unsupported(Duration duration) {
    long result = 0;
    result += duration.get(ChronoUnit.MINUTES);

    result += duration.get(ChronoUnit.MILLIS);

    result += duration.get(MINUTES);

    result += duration.get(YEARS);
    result += duration.get(ChronoUnit.MICROS);
    result += duration.get(ChronoUnit.HOURS);
    result += duration.get(ChronoUnit.HALF_DAYS);
    result += duration.get(ChronoUnit.DAYS);
    result += duration.get(ChronoUnit.WEEKS);
    result += duration.get(ChronoUnit.MONTHS);
    result += duration.get(ChronoUnit.DECADES);
    result += duration.get(ChronoUnit.CENTURIES);
    result += duration.get(java.time.temporal.ChronoUnit.MILLENNIA);
    result += duration.get(ChronoUnit.ERAS);
    result += duration.get(ChronoUnit.FOREVER);

    result += duration.get((ChronoUnit.MINUTES));

    return result;
  }

  long supported(Duration duration) {
    long result = 0;
    result += duration.get(ChronoUnit.SECONDS);
    result += duration.get(ChronoUnit.NANOS);
    return result;
  }

  long otherApis(Duration duration) {
    long result = 0;
    result += duration.getSeconds();
    result += duration.getNano();
    result += duration.toMillis();
    result += duration.toMinutes();
    result += duration.toHours();
    result += duration.toDays();
    result += duration.toNanos();
    return result;
  }

  long otherReceiver(CustomDuration custom) {
    return custom.get(ChronoUnit.MINUTES);
  }

  long indirectAndDynamic(Duration duration, TemporalUnit unit, boolean condition) {
    TemporalUnit localUnit = ChronoUnit.MINUTES;
    long result = 0;
    result += duration.get(localUnit);
    result += duration.get(STORED_UNIT);
    result += duration.get(unit);
    result += duration.get(condition ? ChronoUnit.MINUTES : ChronoUnit.SECONDS);
    return result;
  }

  long customUnits(Duration duration) {
    long result = 0;
    result += duration.get(CustomUnit.CUSTOM_MINUTES);

    result += duration.get(CUSTOM_MINUTES);

    return result;
  }

  private static class CustomDuration {
    long get(TemporalUnit unit) {
      return 0;
    }
  }

  enum CustomUnit implements TemporalUnit {
    CUSTOM_MINUTES;

    @Override
    public Duration getDuration() {
      return Duration.ZERO;
    }

    @Override
    public boolean isDurationEstimated() {
      return false;
    }

    @Override
    public boolean isDateBased() {
      return false;
    }

    @Override
    public boolean isTimeBased() {
      return true;
    }

    @Override
    public boolean isSupportedBy(Temporal temporal) {
      return true;
    }

    @Override
    public <R extends Temporal> R addTo(R temporal, long amount) {
      return temporal;
    }

    @Override
    public long between(Temporal first, Temporal second) {
      return 0;
    }
  }
}
