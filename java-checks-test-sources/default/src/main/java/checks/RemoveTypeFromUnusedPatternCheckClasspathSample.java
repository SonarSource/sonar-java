package checks;

class RemoveTypeFromUnusedPatternCheckClasspathSample {
  boolean subtypeMatch(RemoveTypeFromUnusedPatternCheckRecord<Number> value) {
    return value instanceof RemoveTypeFromUnusedPatternCheckRecord(String _, Integer _); // Noncompliant
    //                                                             ^^^^^^^^
  }

  boolean exactMatch(RemoveTypeFromUnusedPatternCheckRecord<Number> value) {
    return value instanceof RemoveTypeFromUnusedPatternCheckRecord(_, Number _); // Noncompliant
    //                                                                ^^^^^^^^
  }
}
