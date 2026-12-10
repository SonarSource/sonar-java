import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import static java.sql.Time.valueOf;

class JdbcConversions {
  void bindDate(PreparedStatement statement) throws SQLException {
    statement.setDate(1, Date.valueOf(LocalDate.now()));
    statement.setDate(2, Date.valueOf("2026-12-08")); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                        ^^^^^^^
  }

  void bindTime(PreparedStatement statement) throws SQLException {
    statement.setTime(3, valueOf(LocalTime.NOON));
    statement.setTime(4, valueOf("12:00:00")); // Noncompliant {{Use the "java.time" API for date and time.}}
    //                   ^^^^^^^
  }
}
