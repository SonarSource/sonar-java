package checks;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.Calendar;
import java.util.Calendar.Builder;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SpinnerDateModel;
import static java.sql.Date.valueOf;
import static java.util.Calendar.*;
import static java.util.Date.UTC;

class DateAndTimesCheckSample {
  Date field = new Date(); // Noncompliant {{Use the "java.time" API for date and time.}}
//     ^^^^^
  Calendar cachedCalendar = Calendar.getInstance();
  Date importedDate;
  Date importedDateThroughPeer;
  Date first, second; // Noncompliant
//            ^^^^^^
  DateFormat formatter; // Noncompliant
//           ^^^^^^^^^
  SimpleDateFormat simpleFormatter; // Noncompliant
//                 ^^^^^^^^^^^^^^^
  Map<String, List<Date[]>> nestedDates; // Noncompliant
//                          ^^^^^^^^^^^
  List<? extends Date> upperBound; // Noncompliant
//                     ^^^^^^^^^^
  Map<String, ? super Date> lowerBound; // Noncompliant
//                          ^^^^^^^^^^
  List<Instant> instants;

  DateAndTimesCheckSample(Date initialDate) { // Noncompliant
//                             ^^^^^^^^^^^
  }

  <T extends Comparable<T>> void recursiveBound(T value) {
  }

  Date[][] dateMatrix() { // Noncompliant
//^^^^^^^^
    return null;
  }

  List<Date> dateList() { // Noncompliant
//^^^^^^^^^^
    return null;
  }

  Date currentDate() { // Noncompliant
//^^^^
    return Date.from(Instant.now()); // Noncompliant
//         ^^^^^^^^^^^^^^^^^^^^^^^^
  }

  void declarations(Date parameter) { // Noncompliant
//                       ^^^^^^^^^
    Date local = (new Date()); // Noncompliant
//       ^^^^^
    java.sql.Date jdbcDate = valueOf(LocalDate.now()); // Noncompliant
//                ^^^^^^^^
    Time jdbcTime = Time.valueOf(LocalTime.now()); // Noncompliant
//       ^^^^^^^^
    GregorianCalendar gregorianCalendar = new GregorianCalendar(); // Noncompliant
//                    ^^^^^^^^^^^^^^^^^
    Timestamp timestamp = new Timestamp(0); // Noncompliant
//            ^^^^^^^^^
    Timestamp.from(Instant.now()); // Noncompliant
//  ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    Object stored = Date.from(Instant.now());
    Calendar.Builder builder = new Calendar.Builder(); // Noncompliant
//                   ^^^^^^^
  }

  void acceptLegacyValues(
    ProjectApi api, Date incoming, Date reassigned, Date ignoredByGenericApi, // Noncompliant
//                                                       ^^^^^^^^^^^^^^^^^^^
    List<Date> dates, Calendar... calendars) {
    api.accept(incoming);
    reassigned = api.loadDate();
    Collections.singleton(ignoredByGenericApi);
    api.accept(dates);
    api.acceptCalendars(calendars);
    api.acceptCalendars(((cachedCalendar)));
    api.accept(first);
  }

  void lambdaParameters(List<Date> dates) { // Noncompliant
//                                 ^^^^^
    dates.forEach(date -> date.getTime());
    dates.forEach((var date) -> date.getTime());
    dates.forEach((Date date) -> date.getTime()); // Noncompliant
//                      ^^^^
  }

  void assignFromOutsideApi(ProjectApi api, ResultSet resultSet, DateAndTimesCheckSample peer,
    AtomicReference<Date> reference) throws SQLException { // Noncompliant
//                        ^^^^^^^^^
    Date fromProject = ((api.loadDate()));
    Date fromJdbc = resultSet.getDate(1);
    Timestamp timestampFromJdbc = resultSet.getTimestamp(2);
    List<Date> fromCompositeReturn = api.loadDates();
    Date fromStatic = ProjectApi.loadDefaultDate();
    Date fromConditional = peer == this ? (Date) resultSet.getDate(1) : new Date();
    Date fromConditionalFallback = peer == this ? new Date() : resultSet.getDate(1);
    this.importedDate = api.loadDate();
    peer.importedDateThroughPeer = api.loadDate();
    Date fromGeneric = api.identity(null); // Noncompliant
//       ^^^^^^^^^^^
    Date fromGenericClass = reference.get(); // Noncompliant
//       ^^^^^^^^^^^^^^^^
    Date fromObject = (Date) api.loadObject(); // Noncompliant
//       ^^^^^^^^^^
    api.identity(
      new Date()); // Noncompliant
//    ^^^^^^^^^^
  }

  void assignments(Instant instant) {
    Date assignedLater; // Noncompliant
//       ^^^^^^^^^^^^^
    assignedLater = ((Date.from(instant)));
    this.field = new Date();
    Calendar built = new Calendar.Builder().build(); // Noncompliant
//           ^^^^^
    Calendar configured = new Builder().setInstant(0L).build(); // Noncompliant
//           ^^^^^^^^^^
    Date candidate = instant == null ? new Date() : Date.from(instant); // Noncompliant
//       ^^^^^^^^^
    assignedLater = candidate;
    String label = "Date: ";
    label += candidate;
    label += new Date(); // Noncompliant
//           ^^^^^^^^^^
  }

  void expressions(Instant instant, ZonedDateTime time) {
    boolean later = new Date().after( // Noncompliant
//                  ^^^^^^^^^^
      Date.from(instant)); // Noncompliant
//    ^^^^^^^^^^^^^^^^^^
    new SimpleDateFormat("yyyy").format(0L); // Noncompliant
//  ^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    new GregorianCalendar().getTimeInMillis(); // Noncompliant
//  ^^^^^^^^^^^^^^^^^^^^^^^
    Object built = new Calendar.Builder().build(); // Noncompliant
//                 ^^^^^^^^^^^^^^^^^^^^^^
    Calendar.getInstance().getTime(); // Noncompliant
//  ^^^^^^^^^^^^^^^^^^^^^^
    getInstance().getTime(); // Noncompliant
//  ^^^^^^^^^^^^^
    DateFormat.getDateInstance().format(0L); // Noncompliant
//  ^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    java.sql.Date.valueOf("2026-01-01").toLocalDate(); // Noncompliant
//  ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    Time.valueOf("12:00:00").toLocalTime(); // Noncompliant
//  ^^^^^^^^^^^^^^^^^^^^^^^^
    Collections.singleton(Date.from(instant)); // Noncompliant
//                        ^^^^^^^^^^^^^^^^^^
    Collections.singletonMap("date", GregorianCalendar.from(time)); // Noncompliant
//                                   ^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    long epochMillis = UTC(70, 0, 1, 0, 0, 0);
    int fieldCount = Calendar.getInstance().FIELD_COUNT; // Noncompliant
//                   ^^^^^^^^^^^^^^^^^^^^^^
    Date copied = new Date() { // Noncompliant
//                ^^^^^^^^^^
      Date copy() { // Noncompliant
//    ^^^^
        return this;
      }
    }.copy();
  }

  void interoperableExpressions(Timer timer, TimerTask task, Instant instant, ZonedDateTime time,
    PreparedStatement statement, ProjectApi api) throws SQLException {
    timer.schedule(task, Date.from(instant));
    timer.schedule(task, ((java.util.Date.from(instant))));
    timer.schedule(task, (Date) (instant == null ? new Date() : Date.from(instant)));
    new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
    statement.setDate(1, valueOf(LocalDate.now()));
    statement.setTime(2, Time.valueOf(LocalTime.now()));
    statement.setTimestamp(3, Timestamp.from(instant));
    Timestamp timestamp = new Timestamp(0);
    statement.setTimestamp(4, timestamp);
    statement.setObject(5, Timestamp.from(instant)); // Noncompliant
//                         ^^^^^^^^^^^^^^^^^^^^^^^
    api.acceptCalendars(GregorianCalendar.from(time), GregorianCalendar.from(time));
    api.acceptDateAndLabels(Date.from(instant));
    Calendar forwarded = new Calendar.Builder().build();
    api.acceptCalendars(forwarded);
    api.accept((Object) Date.from(instant)); // Noncompliant
//                      ^^^^^^^^^^^^^^^^^^
    ProjectApi.loadDefaultDate();
  }

  interface ProjectApi {
    Date loadDate(); // Noncompliant
//  ^^^^
    List<Date> loadDates(); // Noncompliant
//  ^^^^^^^^^^
    static Date loadDefaultDate() { // Noncompliant
//         ^^^^
      return null;
    }
    Object loadObject();
    <T> T identity(T value);
    void accept(Date value); // Noncompliant
//                   ^^^^^
    void accept(List<Date> values); // Noncompliant
//                         ^^^^^^
    void accept(Object value);
    void acceptCalendars(Calendar... values); // Noncompliant
//                                   ^^^^^^
    void acceptDateAndLabels(Date date, String... labels); // Noncompliant
//                                ^^^^
  }

  abstract static class ProjectApiImplementation implements ProjectApi {
    public List<Date> loadDates() {
      return null;
    }

    public void acceptCalendars(Calendar... values) {
      Calendar local = values[0]; // Noncompliant
//             ^^^^^
    }
  }

  static class DateComparator implements Comparator<Date> {
    public int compare(Date first, Date second) {
      return first.compareTo(second);
    }
  }
}
