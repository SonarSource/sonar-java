import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

class DeclarationBoundaries implements DateMatrixApi {
  Date first, // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^^
    second; // Noncompliant {{Use the "java.time" API for date and time.}}
//  ^^^^^^
  Date ownField; // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^^^^^
  Date fieldFromApi = DateBoundaryApi.DEFAULT_DATE;
  Date fieldForApi = new Date();
  Date assignedFromApi;

  Date someMethod( // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^
    Date date) { // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^
    return Date.from(Instant.EPOCH);
  }

  void arguments(DateBoundaryApi api, Date required,
    Date broad, // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^
    Date inferred, // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^
    Date own, // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^
    Date receiver, // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^
    Date compared) { // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^
    api.accept((required));
    api.accept((this.fieldForApi));
    api.acceptObject(broad);
    api.acceptGeneric(inferred);
    acceptHere(own);
    receiver.before(compared); // Noncompliant {{Use the "java.time" API for date and time.}}
//  ^^^^^^^^
  }

  void varargs(DateBoundaryApi api, Date[] packed, GregorianCalendar expanded, Date[] broad) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                                                                                    ^^^^^
    api.acceptMany(packed);
    api.acceptCalendars(expanded);
    api.acceptObjects(broad);
  }

  void assignments(DateBoundaryApi api) {
    Date returned = (api.read());
    Date staticField = DateBoundaryApi.DEFAULT_DATE;
    Date instanceField = api.date;
    Date assigned;
    assigned = api.read();
    this.assignedFromApi = api.date;
    Date mixed = api.read(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^
    mixed = new Date();
    Date defaulted = null;
    defaulted = api.read();
    Date ownResult = readHere(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^
    Date ownValue = this.ownField; // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^
    var inferredFromApi = api.read();
    var local = Date.from(Instant.EPOCH); // Noncompliant {{Use the "java.time" API for date and time.}}
//      ^^^^^
    Calendar localCalendar = Calendar.getInstance(); // Noncompliant {{Use the "java.time" API for date and time.}}
//           ^^^^^^^^^^^^^
    Calendar built = new Calendar.Builder().build(); // Noncompliant {{Use the "java.time" API for date and time.}}
//           ^^^^^
  }

  void generics(DateBoundaryApi api,
    DateGenericApi<Date> generic, // Noncompliant {{Use the "java.time" API for date and time.}}
//                       ^^^^^^^
    List<Date> explicit,
    List<Date> inferred) { // Noncompliant {{Use the "java.time" API for date and time.}}
//             ^^^^^^^^
    api.acceptList(explicit);
    generic.accept(inferred.get(0));
    Date fromList = explicit.get(0); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^
    Date fromGeneric = generic.read(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^^
    Date fromGenericField = generic.date; // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^^^^^^^
    Date fromGenericMethod = api.readGeneric(); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^^^^^^^^
    List<Date> fromConcreteGenericApi = generic.dates();
  }

  void specializedSinks(
    DateGenericApi<Date> generic, // Noncompliant {{Use the "java.time" API for date and time.}}
//                       ^^^^^^^
    Date substituted, // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^^
    GregorianCalendar bounded,
    Date vararg) {
    generic.accept(substituted);
    generic.acceptBounded(bounded);
    generic.acceptMany(vararg);
  }

  Date readHere() { // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^
    return new Date();
  }

  @Override
  public Date[][] matrix() { // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^
    return new Date[0][0];
  }

  void localAlias(DateBoundaryApi api) {
    Date fromApi = api.date;
    Date localAlias = fromApi; // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^^^^^^^
  }

  String format() {
    return String.format("%s", new Date()); // Noncompliant {{Use the "java.time" API for date and time.}}
//                             ^^^^^^^^^^
  }

  void cloneArray(Date[] dates) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                       ^^^^^
    Date[] copy = dates.clone(); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^
  }

  <T extends Date & AutoCloseable> void resource(T value) throws Exception { // Noncompliant {{Use the "java.time" API for date and time.}}
//                                                 ^^^^^
    try (value) {
    }
  }

  void acceptHere(Date value) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                     ^^^^^
  }
}

interface DateMatrixApi {
  Date[][] matrix(); // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^^^^^
}

abstract class DateBoundaryApi {
  static final Date DEFAULT_DATE = new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//                  ^^^^^^^^^^^^
  Date date; // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^

  abstract Date read(); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^
  abstract <T> T readGeneric();
  abstract void accept(Date value); // Noncompliant {{Use the "java.time" API for date and time.}}
//                          ^^^^^
  abstract void accept(String value);
  abstract void acceptObject(Object value);
  abstract <T> void acceptGeneric(T value);
  abstract void acceptMany(Date... values); // Noncompliant {{Use the "java.time" API for date and time.}}
//                                 ^^^^^^
  abstract void acceptCalendars(Calendar... values); // Noncompliant {{Use the "java.time" API for date and time.}}
//                                          ^^^^^^
  abstract void acceptObjects(Object... values);
  abstract void acceptList(List<Date> values); // Noncompliant {{Use the "java.time" API for date and time.}}
//                                    ^^^^^^
}

abstract class DateGenericApi<T> {
  T date;
  abstract T date();

  abstract T read();
  abstract List<Date> dates(); // Noncompliant {{Use the "java.time" API for date and time.}}
//         ^^^^^^^^^^
  abstract void accept(T value);
  abstract <C extends Calendar> void acceptBounded(C value); // Noncompliant {{Use the "java.time" API for date and time.}}
//                                                   ^^^^^
  abstract <D extends Date> void acceptMany(D... values); // Noncompliant {{Use the "java.time" API for date and time.}}
//                                               ^^^^^^
}
