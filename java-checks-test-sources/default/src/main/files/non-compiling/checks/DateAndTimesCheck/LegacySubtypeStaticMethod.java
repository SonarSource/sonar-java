import checks.LegacyDateSubtype;

class LegacySubtypeStaticMethod {
  long use() {
    return LegacyDateSubtype.epoch().getTime();
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
