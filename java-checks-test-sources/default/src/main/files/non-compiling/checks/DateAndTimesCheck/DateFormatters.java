import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

class DateFormatters {
  void declarations() {
    DateFormat factoryFormatter = DateFormat.getDateInstance(); // Noncompliant {{Use the "java.time" API for date and time.}}
//             ^^^^^^^^^^^^^^^^
    SimpleDateFormat patternFormatter = new SimpleDateFormat("yyyy-MM-dd"); // Noncompliant {{Use the "java.time" API for date and time.}}
//                   ^^^^^^^^^^^^^^^^
    DateTimeFormatter modern = DateTimeFormatter.ofPattern("uuuu-MM-dd");
    modern.format(LocalDate.of(2020, 12, 25));
  }

  String inlineFormatting() {
    return new SimpleDateFormat("yyyy-MM-dd").format(new Date(0)); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  }

  void passToApi(FormatterApi api) {
    api.accept(DateFormat.getDateInstance());
    SimpleDateFormat methodArgument = new SimpleDateFormat("yyyy-MM-dd");
    api.accept(methodArgument);

    new FormatterApi(new SimpleDateFormat("yyyy-MM-dd"));
    SimpleDateFormat constructorArgument = new SimpleDateFormat("yyyy-MM-dd");
    new FormatterApi(constructorArgument);
  }

  void readFromApi(FormatterApi api) {
    DateFormat fromMethod = api.read();
    DateFormat fromField = api.formatter;
  }

  void passToBroadApi(MessageFormat messageFormat) {
    DateFormat broad = DateFormat.getDateInstance(); // Noncompliant {{Use the "java.time" API for date and time.}}
//             ^^^^^
    messageFormat.setFormat(0, broad);
  }
}

class FormatterApi {
  DateFormat formatter; // Noncompliant {{Use the "java.time" API for date and time.}}
//           ^^^^^^^^^

  FormatterApi(DateFormat argument) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                        ^^^^^^^^
  }

  void accept(DateFormat value) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                       ^^^^^
  }

  DateFormat read() { // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^^^^^^^
    return formatter;
  }
}
