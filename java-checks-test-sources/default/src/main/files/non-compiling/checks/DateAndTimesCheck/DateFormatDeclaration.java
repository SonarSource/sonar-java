import java.text.DateFormat;

class DateFormatDeclaration {
  String format(DateFormat formatter, long millis) {
    return formatter.format(millis);
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
