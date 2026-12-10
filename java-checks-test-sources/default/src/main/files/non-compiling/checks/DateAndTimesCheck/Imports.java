import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Calendar.Builder;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

import static java.sql.Date.from;
import static java.util.Date.from;

class Imports {
  Builder builder = new Builder();

  void createLegacyValues() {
    Date now = new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^
    Date date = new Date(1499159427440L); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^
    Calendar calendar = Calendar.getInstance(); // Noncompliant {{Use the "java.time" API for date and time.}}
//           ^^^^^^^^
    java.sql.Date sqlDate = new java.sql.Date(1499159427440L); // Noncompliant {{Use the "java.time" API for date and time.}}
//                ^^^^^^^
    java.sql.Time sqlTime = new java.sql.Time(1499159427440L); // Noncompliant {{Use the "java.time" API for date and time.}}
//                ^^^^^^^
  }
}
