class CalendarFactory {
  Object instance() {
    return java.util.GregorianCalendar.getInstance();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
