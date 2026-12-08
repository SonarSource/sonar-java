package checks;

import org.apache.commons.lang.time.DateUtils;
import java.util.Calendar;
import java.util.Date;

import static org.apache.commons.lang.time.DateUtils.truncate;

class DateUtilsTruncateCheckSample {
  public void foo(Date date, Calendar calendar, Object object, int field) {
    DateUtils.truncate(date, field);

    DateUtils.truncate(calendar, field);
    DateUtils.truncate(object, field);
    truncate(date, field);
    truncate(calendar, field);
    truncate(object, field);
  }
}

class DateUtilsTruncateCheckSampleB {
  public void truncate(Date date, int field) {
  }
  
  public void foo(Date date, int field) {
    truncate(date, field);
  }
}
