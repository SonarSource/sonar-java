import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.JSpinner.DateEditor;
import javax.swing.SpinnerDateModel;
import javax.xml.datatype.DatatypeFactory;
import static java.sql.Date.valueOf;
import static java.util.Date.*;

class LegacyApiConversions {
  void schedule(Timer timer, TimerTask task, Instant fireAt) {
    timer.schedule(task, ((Date.from(fireAt))));
    timer.schedule(task, java.util.Date.from(fireAt));
  }

  Object model(Instant initial) {
    return new SpinnerDateModel(from(initial), null, null, 5);
  }

  void calendar(DatatypeFactory factory, DateEditor editor, ZonedDateTime time) {
    factory.newXMLGregorianCalendar(GregorianCalendar.from(time));
    editor.getFormat().setCalendar(GregorianCalendar.from(time));
  }

  void bind(PreparedStatement statement, LocalDate date, LocalTime time) throws SQLException {
    statement.setDate(1, valueOf(date));
    statement.setTime(2, Time.valueOf(time));
  }
}
