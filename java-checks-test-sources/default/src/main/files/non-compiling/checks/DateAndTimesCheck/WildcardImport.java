import java.util.*;

class WildcardImport {
  void createLegacyValues() {
    Object now = new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
    //               ^^^^
    Object date = new Date(1499159427440L); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                ^^^^
    Object calendar = Calendar.getInstance(); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                         ^^^^^^^^^^^
    Object sqlDate = new java.sql.Date(1499159427440L); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                   ^^^^^^^^^^^^^
    Object sqlTime = new java.sql.Time(1499159427440L); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                   ^^^^^^^^^^^^^
  }
}
