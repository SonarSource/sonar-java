import java.util.Date; // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^^^^^^^^^^^
import java.util.Calendar; // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^^^^^^^^^^^^^^^

import java.sql.Date; // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^^^^^^^^^^
import java.util.GregorianCalendar; // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^^^^^^^^^^^^^^^^^^^^^^^^

import java.util.Locale;

import java.time.LocalDateTime;
import java.time.Instant;

import static java.util.Date.from; // Noncompliant {{Use the "java.time" API for date and time.}}
//            ^^^^^^^^^^^^^^^^^^^
import static java.sql.Date.from; // Noncompliant {{Use the "java.time" API for date and time.}}
//            ^^^^^^^^^^^^^^^^^^

class MultipleImports {
}
