import checks.LegacyDateSubtype;

class LegacySubtypeConstructor {
  long use() {
    return new LegacyDateSubtype().date.getTime();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
