import java.time.Instant;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Supplier;

class ConversionMisuses {
  Object field = new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//               ^^^^^^^^^^

  void storedConversion(boolean flag) {
    Object date = Date.from(Instant.EPOCH); // Noncompliant {{Use the "java.time" API for date and time.}}
//                ^^^^^^^^^^^^^^^^^^^^^^^^
    date = (new Date()); // Noncompliant {{Use the "java.time" API for date and time.}}
//          ^^^^^^^^^^
    date = flag ? new Date() : "none"; // Noncompliant {{Use the "java.time" API for date and time.}}
//                ^^^^^^^^^^
    Date typed = flag ? new Date() : null; // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^
  }

  Object returnedConversion(Instant instant) {
    return Date.from(instant); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^^^^^^^^^
  }

  Date expectedReturn(Instant instant) { // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^
    return Date.from(instant);
  }

  Object switchReturn(boolean flag) {
    return switch (flag ? 1 : 0) {
      case 1 -> new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//              ^^^^^^^^^^
      default -> {
        yield new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//            ^^^^^^^^^^
      }
    };
  }

  Object[] arrayInitializer() {
    return new Object[] { new Date() }; // Noncompliant {{Use the "java.time" API for date and time.}}
//                        ^^^^^^^^^^
  }

  Object returnedVariable(Date date) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                             ^^^^
    return date;
  }

  boolean usesFieldBeforeDeclaration() {
    return this.date.before(new Date());
  }

  Date date; // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^

  long usesDeclaredValues(
    Calendar calendar, // Noncompliant {{Use the "java.time" API for date and time.}}
//           ^^^^^^^^
    Date[] dates) { // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^
    return calendar.getTime().getTime() + dates[0].getTime();
  }

  Object usesDeclaredReturnType(Instant instant) {
    return expectedReturn(instant);
  }

  long usesExemptVariable(javax.swing.SpinnerDateModel model) {
    Date dateFromApi = model.getDate();
    return dateFromApi.getTime(); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^^
  }

  boolean comparesIndependentValues() {
    return Objects.equals(date, new Date()); // Noncompliant {{Use the "java.time" API for date and time.}}
//                              ^^^^^^^^^^
  }

  Supplier<Object> expressionLambda() {
    return () -> new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//               ^^^^^^^^^^
  }

  Supplier<Object> blockLambda() {
    return () -> {
      return new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//           ^^^^^^^^^^
    };
  }

  Supplier<Date> expectedLambdaReturn() { // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^^^^^^^^^^^
    return () -> new Date();
  }

  Runnable voidLambda() {
    return () -> new Date();
  }

  Object nestedUses(Instant instant, Timer timer, TimerTask task) {
    Instant modern = new Date(0).toInstant(); // Noncompliant {{Use the "java.time" API for date and time.}}
//                   ^^^^^^^^^^^
    long millis = Calendar.getInstance().getTime().getTime(); // Noncompliant {{Use the "java.time" API for date and time.}}
//                ^^^^^^^^^^^^^^^^^^^^^^
    Object dates = Collections.singleton(Date.from(instant)); // Noncompliant {{Use the "java.time" API for date and time.}}
//                                       ^^^^^^^^^^^^^^^^^^
    boolean equal = Objects.equals(new Date(), modern); // Noncompliant {{Use the "java.time" API for date and time.}}
//                                 ^^^^^^^^^^
    timer.schedule(task, Date.from(instant));
    timer.schedule(task, new GregorianCalendar().getTime()); // Noncompliant {{Use the "java.time" API for date and time.}}
//                       ^^^^^^^^^^^^^^^^^^^^^^^
    return modern;
  }

  int readFromApi(javax.swing.SpinnerDateModel model) {
    Object raw = model.getDate(); // Noncompliant {{Use the "java.time" API for date and time.}}
//               ^^^^^^^^^^^^^^^
    return model.getDate().getDay(); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^^^^^^
  }

  void widerMethodParameter(Map<String, Object> values, Instant instant) {
    values.put("lastModified", Date.from(instant)); // Noncompliant {{Use the "java.time" API for date and time.}}
//                             ^^^^^^^^^^^^^^^^^^
  }

  Object castToObject() {
    return (Object) new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//                  ^^^^^^^^^^
  }

  Object castToLegacyType() {
    return (Date) new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^^^^^^^^
  }

  boolean typeTest() {
    return new Date() instanceof java.io.Serializable; // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^
  }

  boolean comparison(Instant time) {
    return (Date.from(time)) != null; // Noncompliant {{Use the "java.time" API for date and time.}}
//          ^^^^^^^^^^^^^^^
  }

  void switchStatement(int choice) {
    switch (choice) {
      case 1 -> new Date();
      default -> {}
    }
  }

  void staticMemberThroughInstance() {
    int january = Calendar.getInstance().JANUARY;
  }
}
