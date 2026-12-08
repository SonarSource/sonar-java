package checks;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

class IntegerToLongTimestampCastCheckSample {

  static final int INT_CONSTANT = 1234567890;

  void noncompliantImplicitWidening() {
    int intVar = 1000;
    new Date(intVar);

    Instant.ofEpochSecond(intVar);
    Instant.ofEpochMilli(intVar);
    new Timestamp(intVar);
  }

  void noncompliantExplicitCast() {
    int intVar = 1000;
    new Date((long) intVar);
    Instant.ofEpochSecond((long) intVar);
    Instant.ofEpochMilli((long) intVar);
    new Timestamp((long) intVar);
  }

  void noncompliantArithmeticOverflow() {
    int days = 365;
    new Date((long) (days * 24 * 60 * 60 * 1000));
  }

  void noncompliantCalendar() {
    int intVar = 1000;
    Calendar cal = Calendar.getInstance();
    cal.setTimeInMillis(intVar);
    cal.setTimeInMillis((long) intVar);
  }

  void noncompliantGregorianCalendar() {
    int intVar = 1000;
    GregorianCalendar cal = new GregorianCalendar();
    cal.setTimeInMillis(intVar);
  }

  void noncompliantNarrowingCast() {
    long longVar = 1234567890L;
    new Date((int) longVar);
  }

  void noncompliantOtherNarrowTypes() {
    short shortVar = 100;
    byte byteVar = 10;
    char charVar = 'A';
    new Date((long) shortVar);
    new Date((long) byteVar);
    new Date((long) charVar);
  }

  void noncompliantMethodReturn() {
    new Date(getSeconds());
  }

  void noncompliantIntConstant() {
    Instant.ofEpochSecond(INT_CONSTANT);
  }

  void noncompliantOfEpochSecondTwoArgs() {
    int intVar = 1000;
    Instant.ofEpochSecond(intVar, 0L);
  }

  void noncompliantParenthesized() {
    int intVar = 1000;
    new Date((intVar));
  }

  void compliantIntLiteral() {
    new Date(0);
    new Date(-1);
    new Date(+1);
    new Date((long) (0));
  }

  void compliantLongVariable() {
    long longVar = 1234567890L;
    new Date(longVar);
    Instant.ofEpochSecond(longVar);
    Instant.ofEpochMilli(longVar);
    new Timestamp(longVar);
  }

  void compliantCurrentTimeMillis() {
    new Date(System.currentTimeMillis());
  }

  void compliantLongLiteral() {
    new Date(1234567890L);
  }

  void compliantCalendar() {
    long longVar = 1234567890L;
    Calendar cal = Calendar.getInstance();
    cal.setTimeInMillis(longVar);
  }

  void compliantLongMethodReturn() {
    new Date(getMillis());
  }

  void compliantNonTimestampCast() {
    int intVar = 1000;
    long result = (long) intVar;
  }

  int getSeconds() {
    return 1000;
  }

  long getMillis() {
    return System.currentTimeMillis();
  }
}
