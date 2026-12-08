package checks;

import java.util.*;
import static java.util.Calendar.MONTH;

class InvalidDateValuesCheckSample {

  public final static int MINUTE = Calendar.MINUTE;
  boolean b;

  int foo() {
    Date d = new Date();
    d.setDate(25);
    d.setDate(32);

    d.setDate(0);

    d.setDate(-1);

    d.setYear(2014);
    d.setMonth(11);
    d.setMonth(12);
    d.setHours(23);
    d.setHours(24);
    d.setMinutes(59);
    d.setMinutes(61);
    d.setSeconds(61);
    d.setSeconds(63);
    d.setSeconds(-1);
    java.sql.Date d1 = new java.sql.Date(0L);
    d1.setHours(23);
    d1.setHours(24);
    d1.setMinutes(59);
    d1.setMinutes(61);
    d1.setSeconds(61);
    d1.setSeconds(63);
    Calendar cal = Calendar.getInstance();
    cal.set(Calendar.MONTH, 11);
    cal.set(Calendar.MONTH, 12);
    cal.set(MONTH, 12);
    cal.set(2, 12);// literal arguments aren't supported
    cal.set(Calendar.DAY_OF_MONTH, 11);
    cal.set(Calendar.DAY_OF_MONTH, 32);
    cal.set(Calendar.HOUR_OF_DAY, 11);
    cal.set(Calendar.HOUR_OF_DAY, 24);
    cal.set(Calendar.MINUTE, 59);
    cal.set(Calendar.MINUTE, 61);
    cal.set(InvalidDateValuesCheckSample.MINUTE, 61);// support only Calendar members
    cal.set(Calendar.SECOND, 61);
    cal.set(Calendar.SECOND, 63);
    cal.set(Calendar.HOUR_OF_DAY, -2);
    GregorianCalendar gc = new GregorianCalendar();
    gc = new GregorianCalendar(2015, 11, 31);
    gc = new GregorianCalendar(2015, 12, 31);
    gc = new GregorianCalendar(2015, 11, 31);
    gc = new GregorianCalendar(2015, 11, 32);
    gc = new GregorianCalendar(2015, 11, 31, 23, 59);
    gc = new GregorianCalendar(2015, 11, 31, 24, 60);

    gc = new GregorianCalendar(2015, 11, 31, 23, 59);
    gc = new GregorianCalendar(2015, 11, 31, 23, 61);
    gc = new GregorianCalendar(2015, 11, 31, 23, 59, 61);
    gc = new GregorianCalendar(2015, 11, 31, 23, 59, 63);

    gc = new GregorianCalendar(2015, -1, 31, 23, 59, +63);
    gc = new GregorianCalendar(2015, -foo(), 31, 23, 59, 63);

    cal.set(Calendar.DAY_OF_WEEK_IN_MONTH, 11);

    b = cal.get(Calendar.MONTH) == 11;
    b = cal.get(Calendar.MONTH) == foo();
    b = cal.get(Calendar.MONTH) == 12;
    b = cal.get(Calendar.DAY_OF_MONTH) != 11;
    b = cal.get(Calendar.DAY_OF_MONTH) != foo();
    b = cal.get(Calendar.DAY_OF_MONTH) != 32;
    b = 31 == d.getDate();
    b = foo() == d.getDate();
    b = 32 == d.getDate();
    b = -1 == d.getDate();
    b = 0 == d.getDate();
    b = d1.getSeconds() == -1;
    b = cal.get(Calendar.DST_OFFSET) == 0;
    return 0;
  }

  class RollingCalendar extends GregorianCalendar {

    RollingCalendar() {
      super();
    }

    RollingCalendar(String s) {
      super(2015, 12, 31);
    }

    RollingCalendar(int i) {
      super(2015, 11, 31, 1, 1, 1);
    }
  }
}
