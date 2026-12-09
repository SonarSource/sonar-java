import java.time.Instant;
import java.util.Date;

@Label(Date.from(Instant.EPOCH))
class AnnotationArgument {
}

@interface Label {
  String value();
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
