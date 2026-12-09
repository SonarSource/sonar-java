import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalTime;
import static java.sql.Time.valueOf;

class JdbcTimeStringConversion {
  void bind(PreparedStatement statement) throws SQLException {
    statement.setTime(3, valueOf(LocalTime.NOON));
    statement.setTime(4, valueOf("12:00:00"));
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
