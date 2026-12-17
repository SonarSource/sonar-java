package checks;

import java.util.Map;
import net.logstash.logback.argument.StructuredArgument;
import net.logstash.logback.argument.StructuredArguments;
import net.logstash.logback.marker.Markers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import static net.logstash.logback.argument.StructuredArguments.kv;
import static net.logstash.logback.argument.StructuredArguments.value;

class PrintfMisuseCheckStructuredArgumentsSample {
  private static final Logger log = LoggerFactory.getLogger(PrintfMisuseCheckStructuredArgumentsSample.class);
  private static final Marker MARKER = MarkerFactory.getMarker("audit");

  void structuredArgumentsWithoutPlaceholder(String id, Map<String, Object> map) {
    log.info("Retrieved manifest", kv("id", id));
    log.warn("Failed to retrieve", kv("id", id), kv("reason", "timeout"));
    log.debug("Retrieved manifest", value("id", id));
    log.info("Retrieved manifest", StructuredArguments.entries(map));
    log.error("Failed", kv("id", id), new IllegalStateException());
    log.info("Retrieved manifest", new Object[] {kv("id", id)});
    log.info("Retrieved manifest", new StructuredArgument[] {kv("id", id), value("name", id)});
    log.info("Retrieved manifest", Markers.append("id", id));
    log.info("Retrieved manifest {0}", kv("id", id));
    log.info(MARKER, "Retrieved manifest", kv("id", id));
  }

  void structuredArgumentsMixedWithPlaceholders(String id, StructuredArgument arg) {
    log.info("Retrieved {}", id, kv("id", id));
    log.info("Retrieved {}", kv("id", id));
    log.info("Retrieved {}", arg);
    log.info("Retrieved {} and {}", id, kv("id", id));
    log.info("Retrieved {}", id, kv("id", id), new IllegalStateException());
  }

  void otherArgumentsAreStillReported(String id) {
    log.info("Retrieved {}", kv("id", id), id); // Noncompliant {{2nd argument is not used.}}
    log.info("Retrieved manifest", id, kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
    log.info("Retrieved {}", id, kv("id", id), id); // Noncompliant {{3rd argument is not used.}}
    log.info("Retrieved {} {} {}", id, kv("id", id)); // Noncompliant {{Not enough arguments.}}
    log.info("Retrieved {}"); // Noncompliant {{Not enough arguments.}}
    log.info(MARKER, "Retrieved {}", kv("id", id), id); // Noncompliant {{2nd argument is not used.}}
    log.info("Failed", new IllegalStateException(), kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
  }

  void structuredArgumentsNotTypedAsSuch(String id, boolean condition) {
    Object structured = kv("id", id);
    log.info("Retrieved manifest", structured); // Noncompliant {{String contains no format specifiers.}}
    log.info("Retrieved manifest", (Object) kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
  }

  void conditionalStructuredArguments(String id, boolean condition) {
    log.info("Retrieved manifest", condition ? kv("id", id) : kv("name", id));
    log.info("Retrieved manifest", (condition ? kv("id", id) : kv("name", id)));
    log.info("Retrieved manifest", condition ? kv("id", id) : condition ? kv("name", id) : value("name", id));
    log.info("Retrieved manifest", condition ? kv("id", id) : id); // Noncompliant {{String contains no format specifiers.}}
    log.info("Retrieved manifest", condition ? id : kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
    log.info("Retrieved {}", id, condition ? kv("id", id) : id); // Noncompliant {{2nd argument is not used.}}
  }

  void otherFormattingMethodsAreNotAffected(String id) {
    String.format("Retrieved manifest", kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
    java.text.MessageFormat.format("Retrieved manifest", kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
    java.util.logging.Logger.getLogger("").log(java.util.logging.Level.INFO, "Retrieved manifest", kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
    org.apache.logging.log4j.LogManager.getLogger().info("Retrieved manifest", kv("id", id)); // Noncompliant {{String contains no format specifiers.}}
  }
}
