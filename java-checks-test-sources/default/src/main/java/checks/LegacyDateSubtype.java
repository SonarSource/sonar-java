package checks;

import java.util.Date;

public class LegacyDateSubtype extends Date {
  public static final Date EPOCH = new Date(0);
  public Date date;

  public static Date epoch() {
    return EPOCH;
  }

  public Date date() {
    return date;
  }

  public interface Provider {
    LegacyDateSubtype get();
  }
}
