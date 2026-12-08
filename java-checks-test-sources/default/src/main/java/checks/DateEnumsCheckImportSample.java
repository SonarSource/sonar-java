package checks;

import java.time.LocalDate;

public class DateEnumsCheckImportSample {
  LocalDate date = LocalDate.of(2024, 1, 15);
  // fix@qf1 {{Replace with Month.JANUARY.}}




  LocalDate date2 = LocalDate.of(2024, java.time.Month.MARCH, 15);
  LocalDate date3 = LocalDate.of(2024, java.time.Month.JUNE, 1);
  LocalDate date4 = LocalDate.of(2024, java.time.Month.SEPTEMBER, 10);
  LocalDate date5 = LocalDate.of(2024, java.time.Month.DECEMBER, 25);

}

