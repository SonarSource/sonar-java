package checks;

import java.sql.Blob;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PreparedStatementLoopInvariantCheckSample {

  public void basicCase1(PreparedStatement preparedStatement, List<Order> orders) throws SQLException {
    Date today = java.sql.Date.valueOf(LocalDate.now());
    for(Order order: orders) {

      preparedStatement.setDate(0, today);

      preparedStatement.executeUpdate();
    }
  }

  public void basicCase2(PreparedStatement preparedStatement, List<Order> orders) throws SQLException {
    Date today = java.sql.Date.valueOf(LocalDate.now());
    for(Order order: orders) {
      preparedStatement.setDate(0, today);
      preparedStatement.executeUpdate();
      today = java.sql.Date.valueOf(LocalDate.now());
    }
  }

  public void basicCase3(PreparedStatement preparedStatement, List<Order> orders) throws SQLException {
    for(Order order: orders) {
      Date today = java.sql.Date.valueOf(LocalDate.now());
      preparedStatement.setDate(0, today);
      preparedStatement.executeUpdate();
    }
  }

  public void basicCase4(NoPreparedStatement noPreparedStatement, List<Order> orders) throws SQLException {
    Date today = java.sql.Date.valueOf(LocalDate.now());
    for(Order order: orders) {
      noPreparedStatement.setDate(0, today);
      noPreparedStatement.executeUpdate();
    }
  }

  public void someOtherFunctions(PreparedStatement preparedStatement, List<Order> orders, Blob blob) throws SQLException {
    preparedStatement.setBlob(1, blob);
    preparedStatement.setInt(2, 23);
    preparedStatement.setString(3, "Text");
    preparedStatement.setCursorName("Name");
    preparedStatement.setInt(4, constant);
    preparedStatement.setInt(5, noConstant);
    for(Order order: orders) {
      preparedStatement.setBlob(1, blob);
      preparedStatement.setInt(2, 23);
      preparedStatement.setString(3, "Text");
      preparedStatement.setCursorName("Name");
      preparedStatement.setInt(4, constant);
      preparedStatement.setInt(5, noConstant);
    }
  }

  public void checkNonVarOrFieldAssignment(
    PreparedStatement preparedStatement,
    List<Order> orders,
    String[] strings,
    String[] moreStrings
  ) throws SQLException {
    preparedStatement.setString(0, strings[1]);
    preparedStatement.setString(1, moreStrings[2]);
    for(Order order: orders) {
      preparedStatement.setString(0, strings[1]);
      preparedStatement.setString(1, moreStrings[2]);
      strings[1] = "foo";
      strings[2] = "bar";
    }
  }

  private static final int constant = 23;

  private int noConstant = getLength();

  private int getLength() {
    return 42;
  }

  public void nestedSample(
    PreparedStatement preparedStatement,
    List<Order> orders,
    boolean condition1,
    boolean condition2,
    Date yesterday,
    Date today,
    Date tomorrow,
    Date dayAfterTomorrow
  ) throws SQLException {
    while(true) {

      preparedStatement.setDate(0, yesterday);

      preparedStatement.setDate(0, today);
      preparedStatement.setDate(0, tomorrow);
      preparedStatement.setDate(0, dayAfterTomorrow);
      today = java.sql.Date.valueOf(LocalDate.now());
      if (condition1) do {

        preparedStatement.setDate(0, yesterday);

        preparedStatement.setDate(0, today);
        preparedStatement.setDate(0, tomorrow);
        preparedStatement.setDate(0, dayAfterTomorrow);
        tomorrow = java.sql.Date.valueOf(LocalDate.now());
        if (condition2) {
          for(Order order: orders) {

            preparedStatement.setDate(0, yesterday);

            preparedStatement.setDate(0, today);
            preparedStatement.setDate(0, tomorrow);
            preparedStatement.setDate(0, dayAfterTomorrow);
            dayAfterTomorrow = java.sql.Date.valueOf(LocalDate.now());
          }
        }
        for(int i = 0; i < 10; i++) {

          preparedStatement.setDate(0, yesterday);

          preparedStatement.setDate(0, today);
          preparedStatement.setDate(0, tomorrow);
          preparedStatement.setDate(0, dayAfterTomorrow);
          if (condition2) {
            dayAfterTomorrow = java.sql.Date.valueOf(LocalDate.now());
          }
        }
      } while (true);
    }
  }

  private void postIncDec(PreparedStatement preparedStatement, List<String> uids) throws SQLException {
    int index = 0;
    for (String uid : uids) {
      preparedStatement.setString(index, "");
      index++;
    }

    for (String uid : uids) {
      preparedStatement.setString(index, "");
      index--;
    }

    for (String uid : uids) {
      preparedStatement.setString(index, "");
    }
  }

  private void preIncDec(PreparedStatement preparedStatement, List<String> uids) throws SQLException {
    int index = -1;
    for (String uid : uids) {
      preparedStatement.setString(index, "");
      ++index;
    }

    for (String uid : uids) {
      preparedStatement.setString(index, "");
      --index;
    }

    for (String uid : uids) {
      preparedStatement.setString(index, "");
      foo(++index);
    }

    for (String uid : uids) {
      preparedStatement.setString(index, "");
      foo(~index);
    }

    for (String uid : uids) {
      preparedStatement.setString(index, "");
    }
  }

  private void forCoverage(PreparedStatement preparedStatement, List<String> uids, int[] buf) throws SQLException {
    int index = -1;
    for (String uid : uids) {
      preparedStatement.setString(index, "");
      buf[index]++;
    }
  }

  private static void foo(int arg) {}

  private void forLoop(PreparedStatement preparedStatement) throws SQLException {
    for (int i = 0; i < 10; i++ ) {
      preparedStatement.setString(i, "");
    }

    int index = 0;
    for (int i = 0; i < 10; i++ ) {
      preparedStatement.setString(index, "");
    }
  }

  private void loopVarIsNoInvariant(PreparedStatement preparedStatement, List<String> uids) throws SQLException {
    for (String uid: uids) {
      preparedStatement.setString(0, uid);
    }
  }

  public record Order(String id, String price) {}

  private static class NoPreparedStatement {
    public void setDate(int parameterIndex, java.sql.Date x) throws SQLException {
    }

    public void executeUpdate() {
    }
  }
}
