import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

class JdbcDateStringConversion {
  void bind(PreparedStatement statement) throws SQLException {
    statement.setDate(1, Date.valueOf(LocalDate.now()));
    statement.setDate(2, Date.valueOf("2026-12-08"));
  }
}

// Noncompliant@0 {{Use the "java.time" API for date and time.}}
