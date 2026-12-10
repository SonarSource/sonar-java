import static checks.LegacyDateSubtype.EPOCH;

class LegacySubtypeStaticField {
  long use() {
    return EPOCH.getTime();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
