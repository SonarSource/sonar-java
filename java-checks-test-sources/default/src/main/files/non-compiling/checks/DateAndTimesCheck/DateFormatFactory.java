class DateFormatFactory {
  String format(long millis) {
    return java.text.DateFormat.getDateInstance().format(millis);
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
