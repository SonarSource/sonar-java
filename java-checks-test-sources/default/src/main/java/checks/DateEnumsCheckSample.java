package checks;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class DateEnumsCheckSample {

  void noncompliantDateCreation() {
    LocalDate date = LocalDate.of(2024, 1, 15);

    LocalDateTime dateTime = LocalDateTime.of(2024, 10, 15, 1, 20);

    YearMonth ym = YearMonth.of(2025, 3);

    MonthDay md = MonthDay.of(2, 16);

    DayOfWeek day = DayOfWeek.of(2);
    Month month = Month.of(10);

  }

  void compliantDateCreation(int monthNumber) {
    LocalDate date = LocalDate.of(2024, Month.JANUARY, 15);
    LocalDateTime dateTime = LocalDateTime.of(2024, Month.DECEMBER, 25, 10, 30);
    YearMonth yearMonth = YearMonth.of(2024, Month.JUNE);
    MonthDay monthDay = MonthDay.of(Month.FEBRUARY, 16);
    LocalDate date2 = LocalDate.of(2024, Month.MARCH, 10);
    LocalDate date3 = LocalDate.of(2024, Month.APRIL, 5);
    LocalDateTime dateTime2 = LocalDateTime.of(2024, Month.MAY, 20, 12, 0);
    YearMonth yearMonth2 = YearMonth.of(2024, Month.JULY);
    MonthDay monthDay2 = MonthDay.of(Month.AUGUST, 1);
    OffsetDateTime offsetDateTime = OffsetDateTime.of(2025, 1, 1, 1, 1, 1, 1, ZoneOffset.UTC);
    ZonedDateTime zdt = ZonedDateTime.of(2026, 12, 21, 3, 33, 33, 4, ZoneId.of("Europe/Paris"));
    LocalDate variableMonth = LocalDate.of(2024, monthNumber, 15);
    LocalDate outOfRangeMonth = LocalDate.of(2024, 13, 1);
    DayOfWeek outOfRangeDay = DayOfWeek.of(8);
  }

  boolean noncompliantDateManipulation(LocalDate date, DayOfWeek day, Month month) {
    if (date.getMonthValue() == 9) {

      return true;
    }
    if (day.getValue() != 3){

      return true;
    }
    if (3 == month.getValue()){

      return true;
    }
    return date.getMonthValue() < 2;
  }

  boolean compliantDateManipulation(LocalDate date, DayOfWeek day, Month month, int monthNumber) {
    if (date.getMonth() == Month.SEPTEMBER) {
      return true;
    }
    if (month == Month.MARCH) {
      return true;
    }
    if (date.getMonthValue() == monthNumber) {
      return true;
    }
    if (date.getMonthValue() == 13) {
      return true;
    }
    if (day.getValue() == 8) {
      return true;
    }
    return day == DayOfWeek.THURSDAY;
  }


  void moreNoncompliantCases(LocalDate date, YearMonth ym, MonthDay md, DayOfWeek day, Month month) {
    LocalDateTime.of(2024, 3, 15, 10, 30);
    LocalDateTime.of(2024, 4, 15, 10, 30, 45);
    LocalDateTime.of(2024, 5, 15, 10, 30, 45, 0);
    YearMonth.of(2024, 6);
    YearMonth.of(2024, 7);
    YearMonth.of(2024, 8);
    MonthDay.of(9, 1);
    MonthDay.of(10, 1);
    MonthDay.of(11, 1);
    Month.of(1);
    Month.of(2);
    DayOfWeek.of(3);
    DayOfWeek.of(4);
    LocalDate.of(2024, 5, 1);
    LocalDate.of(2024, 6, 1);
    LocalDate.of(2024, 7, 1);
    boolean b1 = date.getMonthValue() == 1;
    boolean b2 = date.getMonthValue() != 2;
    boolean b3 = 3 == date.getMonthValue();
    boolean b4 = ym.getMonthValue() == 4;
    boolean b5 = md.getMonthValue() == 5;
    boolean b6 = day.getValue() == 6;
    boolean b7 = 7 == month.getValue();
  }

  void quickfixDateCreation() {
    LocalDate date = LocalDate.of(2024, 1, 15);
    // fix@qf1 {{Replace with Month.JANUARY.}}


    LocalDateTime dateTime = LocalDateTime.of(2024, 10, 15, 1, 20);
    // fix@qf2 {{Replace with Month.OCTOBER.}}


    MonthDay monthDay = MonthDay.of(2, 16);
    // fix@qf3 {{Replace with Month.FEBRUARY.}}


    DayOfWeek day = DayOfWeek.of(2);
    // fix@qf4 {{Replace with DayOfWeek.TUESDAY.}}


    Month month = Month.of(12);
    int i = month.getValue();
    // fix@qf5 {{Replace with Month.DECEMBER.}}

  }

  void quickfixDateManipulation(LocalDate date, DayOfWeek day, Month month) {
    if (date.getMonthValue() == 9) {
      // fix@qf6 {{Replace with date.getMonth().equals(Month.SEPTEMBER).}}

    }
    if (day.getValue() != 3) {
      // fix@qf7 {{Replace with !day.equals(DayOfWeek.WEDNESDAY).}}

    }
    if (3 == month.getValue()) {
      // fix@qf8 {{Replace with Month.MARCH.equals(month).}}

    }
    boolean isSeptember = (LocalDate.now().getMonthValue() != 9);
    // fix@qf9 {{Replace with !LocalDate.now().getMonth().equals(Month.SEPTEMBER).}}

  }

}