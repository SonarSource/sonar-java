import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.text.DateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.SpinnerDateModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.xml.datatype.DatatypeFactory;
import static java.sql.Date.valueOf;
import static java.util.Date.*;

class LegacyApiConversions {
  void schedule(Timer timer, TimerTask task, Instant fireAt) {
    Date date = Date.from(fireAt);
    timer.schedule(task, ((date)));
    timer.schedule(task, java.util.Date.from(fireAt));
  }

  Date model(Instant initial) { // Noncompliant {{Use the "java.time" API for date and time.}}
//^^^^
    SpinnerDateModel model = new SpinnerDateModel(from(initial), null, null, 5);
    Date date = model.getDate();
    return date;
  }

  void constructorArguments(Instant initial) {
    Date start = from(initial);
    new SpinnerDateModel(start, null, null, 5);

    Date date = from(initial); // Noncompliant {{Use the "java.time" API for date and time.}}
//       ^^^^
    new DefaultMutableTreeNode(date); // Noncompliant {{Use the "java.time" API for date and time.}}
//                             ^^^^
  }

  void calendar(DatatypeFactory factory, DateFormat formatter, ZonedDateTime time) { // Noncompliant {{Use the "java.time" API for date and time.}}
//                                                  ^^^^^^^^^
    factory.newXMLGregorianCalendar(GregorianCalendar.from(time));
    formatter.setCalendar(GregorianCalendar.from(time)); // Noncompliant {{Use the "java.time" API for date and time.}}
//  ^^^^^^^^^
  }

  void bind(PreparedStatement statement, LocalDate date, LocalTime time) throws SQLException {
    statement.setDate(1, valueOf(date));
    statement.setTime(2, Time.valueOf(time));
  }
}
