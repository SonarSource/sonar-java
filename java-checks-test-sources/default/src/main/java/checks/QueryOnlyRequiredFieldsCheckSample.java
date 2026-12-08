package checks;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class QueryOnlyRequiredFieldsCheckSample {

  private static final String NON_COMPLIANT_SQL_QUERY = "SELECT * FROM table";
  private static final String COMPLIANT_SQL_QUERY = "SELECT user FROM table";
  private String nonCompliantSqlQuery = "SELECT * FROM table";
  private String compliantSqlQuery = "SELECT user FROM table";

  public void examples(
    Connection connection,
    Statement statement,
    PreparedStatement preparedStatement,
    CallableStatement callableStatement,
    String sqlQuery,
    boolean b) throws SQLException {

    connection.prepareStatement(NON_COMPLIANT_SQL_QUERY);
    connection.prepareStatement(COMPLIANT_SQL_QUERY);

    try (PreparedStatement s = connection.prepareStatement(nonCompliantSqlQuery)) {
      s.execute();
    }

    try (PreparedStatement s = connection.prepareStatement(compliantSqlQuery)) {
      s.execute();
    }

    connection.prepareStatement("   selEcT * fRoM myTable");
    connection.prepareStatement("   sElEcT user fRoM myTable");
    connection.prepareStatement("SELECTABLE 2*2 FROMAGE");
    connection.prepareCall("   sElEcT * fRoM myTable");

    String requestNonCompiliant = "   SeLeCt * FrOm myTable";
    connection.prepareStatement(requestNonCompiliant);

    String requestCompiliant = "   SeLeCt user FrOm myTable";
    connection.prepareStatement(requestCompiliant);

    connection.prepareCall("   sElEcT * fRoM myTable");

    statement.execute("SELECT     * FROM table");
    statement.execute("select * FROM table", 0);
    statement.execute("SELECT *  FROM table", new int[0]);
    statement.execute("SELeCT * FROM table", new String[0]);
    statement.executeQuery("select * FROM table");

    String noSqlCompiliant = "SELECTABLE * FROM table";
    statement.execute(noSqlCompiliant);
    statement.execute("SELECT* FROM table");
    statement.execute("SELECT *FROM table");

    String requestNonCompiliant2 = requestNonCompiliant;
    preparedStatement.executeQuery(requestNonCompiliant2); // False Negative

    String undefinedQuery;
    if (b) {
      undefinedQuery = "Select * FrOm myTable"; // False Negative
    } else {
      undefinedQuery = "Select user FrOm myTable";
    }
    connection.prepareStatement(undefinedQuery);

    for (int i = 0; i < 10; i++) {
      connection.prepareStatement("SELECT * FROM table");
      connection.prepareStatement("SELECT user FROM table");
    }

    preparedStatement.executeQuery("SELECT * FROM table");
    callableStatement.execute("SELECT * FROM table");

    connection.prepareStatement("update * fRoM myTable");
    connection.prepareStatement(sqlQuery);
    statement.executeLargeUpdate("UPDATE * fRoM myTable");
    statement.executeUpdate("UPDATE * fRoM myTable");
  }
}
