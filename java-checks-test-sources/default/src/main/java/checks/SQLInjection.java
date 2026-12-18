package checks;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.hibernate.Session;
import javax.persistence.EntityManager;

import javax.jdo.PersistenceManager;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.PreparedStatementCreatorFactory;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

class SQLInjection {
  private static final String CONSTANT = "SELECT * FROM TABLE";
  public void method(String param, String param2, EntityManager entityManager, jakarta.persistence.EntityManager entityManager2) {
    try {
      Connection conn = DriverManager.getConnection("url", "user1", "password");
      Statement stmt = conn.createStatement();
      ResultSet rs = stmt.executeQuery("SELECT Lname FROM Customers WHERE Snum = 2001");
      rs = stmt.executeQuery("SELECT Lname FROM Customers WHERE Snum = "+param); // Noncompliant {{Make sure using a dynamically formatted SQL query is safe here.}} [[sc=30;ec=79]]
      String query = "SELECT Lname FROM Customers WHERE Snum = "+param;
      rs = stmt.executeQuery(query); // Noncompliant

      boolean bool = false;
      String query2 = "Select Lname ";
      if(bool) {
        query2 += "FROM Customers";
      }else {
        query2 += "FROM Providers";
      }
      query2 = query2 + " WHERE Snum =2001";
      rs = stmt.executeQuery(query2);

      //Prepared statement
      PreparedStatement ps = conn.prepareStatement("SELECT Lname FROM Customers"+" WHERE Snum = 2001");
      ps.executeQuery("SELECT Lname FROM Customers WHERE Snum = "+param); // Noncompliant
      ps  = conn.prepareStatement("SELECT Lname FROM Customers WHERE Snum = "+param); // Noncompliant
      ps = conn.prepareStatement(query2);

      final String queryNoConcatenation = bool ? param : param2;
      conn.prepareStatement(queryNoConcatenation);

      //Callable Statement
      CallableStatement cs = conn.prepareCall("SELECT Lname FROM Customers WHERE Snum = 2001");
      cs.executeQuery(query); // Noncompliant
      cs  = conn.prepareCall("SELECT Lname FROM Customers WHERE Snum = "+param2); // Noncompliant
      cs = conn.prepareCall(query2);
      cs = conn.prepareCall(CONSTANT);
      cs = conn.prepareCall(foo());
      String query3 = "SELECT * from table";
      cs = conn.prepareCall(query3);

      String s;
      String tableName = "TableName";
      String column = " column ";
      String FROM = " FROM ";
      if(true) {
        s = "SELECT" +column+FROM +tableName;
      } else {
        s = "SELECT" +column+"FROM" +tableName;
      }
      cs = conn.prepareCall(s);
      String request = foo() + " FROM table";
      cs = conn.prepareCall(request); // Noncompliant
      new A().prepareStatement(query);
      A a = new A();
      a.prepareStatement(query);
      ps.executeQuery();


      Session session = null;
      session.createQuery("From Customer where id > ?");
      session.createQuery(query); // Noncompliant
      conn.prepareStatement(param);
      conn.prepareStatement(sqlQuery + "plop"); // Noncompliant

      String sql = "SELECT lastname, firstname FROM employee where uid = '" + param + "'";
      entityManager.createNativeQuery(sql); // Noncompliant
      entityManager2.createNativeQuery(sql); // Noncompliant

      String concatenatedQuery0 = "SELECT * ";
      concatenatedQuery0 += "FROM " + param;
      rs = stmt.executeQuery(concatenatedQuery0); // Noncompliant

      String concatenatedQuery = "SELECT * FROM ";
      concatenatedQuery += param;
      rs = stmt.executeQuery(concatenatedQuery); // Noncompliant

      String concatenatedQuery2 = "SELECT * FROM ";
      concatenatedQuery2 += param;
      concatenatedQuery2 += "WHERE Snum =2";
      rs = stmt.executeQuery(concatenatedQuery2); // Noncompliant

      String concatenatedQuery3 = "SELECT * FROM ";
      concatenatedQuery3 += "MYTABLE ";
      concatenatedQuery3 += "WHERE Snum = 2";
      rs = stmt.executeQuery(concatenatedQuery3); // Compliant

    } catch (Exception e) {
    }
  }

  void falseNegative(String param) throws SQLException {
    Connection conn = DriverManager.getConnection("url", "user1", "password");
    String s;
    s = "SELECT FROM " + param;
    conn.prepareStatement(s); // Compliant, false negative

    String s2 = "SELECT";
    s2 = s2 + param;
    conn.prepareStatement(s2); // Compliant, true negative

    String s3;
    s3 = "SELECT";
    s3 += param;
    conn.prepareStatement(s3); // Noncompliant
  }

  void testSecondaryLocations(String param) throws SQLException {
    Connection conn = DriverManager.getConnection("url", "user1", "password");

    String query1 = "SELECT"; // secondary location
  //                ^^^^^^^^>
    query1 += param; // secondary location
  //          ^^^^^>
    conn.prepareStatement(query1); // Noncompliant
  //                      ^^^^^^


    boolean bool = false;
    String query2 = "Select Lname ";
    if(bool) {
      query2 += "FROM Customers";
    } else {
      query2 += param;
    }
    query2 = query2 + " WHERE Snum =2001";
    conn.prepareStatement(query2); // Noncompliant [[secondary=133,135,137,139]]
  }

  void foo(Connection conn, String param) throws SQLException {
    Statement stmt = conn.createStatement();
    String localVar = param;
    String aliasParam;
    aliasParam = param;
    stmt.execute(aliasParam); // OK
    stmt.execute(localVar); // OK
    stmt.execute(param); // OK
    String[] queries = {"test"};
    stmt.execute(queries[0]); // OK
  }

  String foo() {
    return "SELECT * ";
  }

  private String sqlQuery;
  class A {
    void prepareStatement(String s) {

    }
  }

  private static void makeQuery(Connection p_con) {
    try {
      String query = null;
      StringBuffer qryBuffer = new StringBuffer();

      qryBuffer = new StringBuffer();
      qryBuffer.append(" select abc from xyz ");
      qryBuffer.append(" where bulubulu=?");
      query = qryBuffer.toString();

      p_con.prepareStatement(query); // Compliant
    } catch (Exception e) {
      System.out.println("makeQuery");
    }
  }

  PersistenceManager pm;

  void jdo(int id, String name) {
    javax.jdo.Query q = pm.newQuery(Test.class, id + " > query_id "); // Compliant
    q.setFilter("name == " + name); // Noncompliant
  }

  private final String classNameField = getClass().getName();

  void classNameDirectCalls(Statement statement) throws SQLException {
    statement.execute("SELECT " + SQLInjection.class.getName()); // Compliant
    statement.execute("SELECT " + SQLInjection.class.getSimpleName()); // Compliant
    statement.execute("SELECT " + SQLInjection.class.getCanonicalName()); // Compliant
    statement.execute("SELECT " + SQLInjection.class.getTypeName()); // Compliant
    statement.execute("SELECT " + (SQLInjection.class.getName())); // Compliant
  }

  void classNameLocalAliases(Statement statement) throws SQLException {
    String className = getClass().getName();
    statement.execute("CREATE ALIAS IF NOT EXISTS FT_INIT FOR \"" + className + ".init\""); // Compliant

    String alias = className;
    statement.execute("SELECT " + alias); // Compliant
    statement.execute("SELECT " + alias + "." + alias); // Compliant

    String assignedOnce;
    assignedOnce = SQLInjection.class.getSimpleName();
    statement.execute("SELECT " + assignedOnce); // Compliant

    String query = "SELECT " + className;
    statement.execute(query); // Compliant

    statement.execute(String.format("SELECT %s", className)); // Compliant
    statement.execute("SELECT %s".formatted(SQLInjection.class.getTypeName())); // Compliant
    classNameParameterFalsePositive(statement, className);
  }

  void classNameDynamicOperands(Statement statement, String input) throws SQLException {
    statement.execute("SELECT " + SQLInjection.class.getName() + input); // Noncompliant
    statement.execute(String.format("SELECT %s %s", SQLInjection.class.getName(), input)); // Noncompliant

    String reassigned = getClass().getName();
    reassigned = input;
    statement.execute("SELECT " + reassigned); // Noncompliant

    statement.execute("SELECT " + input); // Noncompliant
  }

  void classNameFieldFalsePositive(Statement statement) throws SQLException {
    // Known FP: the field is initialized from Class#getName(), but local-variable backtracking does not resolve fields.
    statement.execute("SELECT " + classNameField); // Noncompliant
  }

  void classNameParameterFalsePositive(Statement statement, String className) throws SQLException {
    // Known FP: the caller passes Class#getName(), but local-variable backtracking does not resolve parameters.
    statement.execute("SELECT " + className); // Noncompliant
  }

  void quotedIdentifiers(Statement statement, String input, String table) throws SQLException {
    statement.execute("DROP TABLE IF EXISTS " + statement.enquoteIdentifier(input, true)); // Compliant
    statement.execute("DROP TABLE IF EXISTS " + (statement.enquoteIdentifier(input, false))); // Compliant

    String quotedName = statement.enquoteIdentifier(input, true);
    statement.execute("DROP TABLE IF EXISTS " + quotedName); // Compliant

    String schema = statement.enquoteIdentifier(input, false);
    statement.execute("VACUUM " + schema + "." + statement.enquoteIdentifier(table, false)); // Compliant

    String alias = quotedName;
    statement.execute("SELECT " + alias + "." + alias); // Compliant

    String assignedOnce;
    assignedOnce = statement.enquoteIdentifier(input, false);
    statement.execute("DROP TABLE IF EXISTS " + assignedOnce); // Compliant

    String query = "DROP TABLE IF EXISTS " + quotedName;
    statement.execute(query); // Compliant

    String appendedQuery = "DROP TABLE IF EXISTS ";
    appendedQuery += quotedName;
    statement.execute(appendedQuery); // Compliant
  }

  void quotedIdentifierSubtype(PreparedStatement statement, String input) throws SQLException {
    statement.execute("DROP TABLE IF EXISTS " + statement.enquoteIdentifier(input, true)); // Compliant
  }

  void unsafeQuotedIdentifiers(Statement statement, String input) throws SQLException {
    statement.execute("SELECT " + statement.enquoteIdentifier(input, true) + input); // Noncompliant
    //                ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    statement.execute("SELECT " + input + statement.enquoteIdentifier(input, false)); // Noncompliant
    //                ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^

    String reassigned = statement.enquoteIdentifier(input, true);
    reassigned = input;
    statement.execute("SELECT " + reassigned); // Noncompliant
    //                ^^^^^^^^^^^^^^^^^^^^^^

    statement.execute("SELECT " + enquoteIdentifier(input, true)); // Noncompliant
    //                ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  }

  void quotedIdentifierFormatting(Statement statement, String input) throws SQLException {
    String quotedName = statement.enquoteIdentifier(input, true);
    statement.execute(String.format("SELECT %s", quotedName)); // Noncompliant
    //                ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    statement.execute("SELECT %s".formatted(statement.enquoteIdentifier(input, false))); // Noncompliant
    //                ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    // Wrapping the quoted identifier in a string operation does not make it a trusted format operand
    statement.execute(String.format("SELECT %s", quotedName.trim())); // Noncompliant
    statement.execute(String.format("SELECT %s", quotedName.concat(".id"))); // Noncompliant
    statement.execute(String.format("SELECT %s", String.join(".", quotedName, quotedName))); // Noncompliant
    statement.execute(String.format("SELECT %s", String.format("%s", quotedName))); // Noncompliant
  }

  void quotedIdentifierStringOperations(Statement statement, String input) throws SQLException {
    String quoted = statement.enquoteIdentifier(input, true);
    // Replacing characters can remove the quotes or unescape the doubled quotes that make the identifier safe
    statement.execute("SELECT COUNT(*) FROM " + quoted.replace("\"", "")); // Noncompliant
    statement.execute("SELECT COUNT(*) FROM " + quoted.replace("\"\"", "\"")); // Noncompliant
    statement.execute("SELECT COUNT(*) FROM " + statement.enquoteIdentifier(input, true).replace("\"", "")); // Noncompliant
    statement.execute("SELECT COUNT(*) FROM " + quoted.trim().replace("\"", "")); // Noncompliant
    statement.execute("SELECT COUNT(*) FROM " + quoted.replace("\"", "").trim()); // Noncompliant
    String stripped = quoted.replace("\"", "");
    statement.execute("SELECT COUNT(*) FROM " + stripped); // Noncompliant
    StringBuilder builder = new StringBuilder(quoted);
    statement.execute("SELECT COUNT(*) FROM " + builder.toString().replace("\"", "")); // Noncompliant
    statement.execute("SELECT COUNT(*) FROM " + quotedHelper(statement, input).replace("\"", "")); // Noncompliant

    // Operations that keep the quotes are still safe
    statement.execute("SELECT COUNT(*) FROM " + quoted.trim()); // Compliant
    statement.execute("SELECT COUNT(*) FROM " + quoted.toUpperCase()); // Compliant
    statement.execute("SELECT COUNT(*) FROM " + quoted.concat(".id")); // Compliant
    statement.execute("SELECT COUNT(*) FROM " + String.join(".", quoted, quoted)); // Compliant
    statement.execute("SELECT COUNT(*) FROM TABLE".replace("TABLE", quoted)); // Compliant
    statement.execute("SELECT " + getClass().getName().replace(".", "_")); // Compliant
    statement.execute("SELECT COUNT(*) FROM " + builder.toString()); // Compliant
    statement.execute("SELECT COUNT(*) FROM " + quotedHelper(statement, input)); // Compliant
  }

  private static String quotedHelper(Statement statement, String input) throws SQLException {
    return statement.enquoteIdentifier(input, true);
  }

  String enquoteIdentifier(String input, boolean alwaysQuote) {
    return input;
  }
}


class Spring {

  private JdbcTemplate jdbcTemplate;
  private JdbcOperations jdbcOperations;
  private PreparedStatementCreatorFactory preparedStatementCreatorFactory;

  void test(String parameter) {
    java.lang.String sqlInjection = "select count(*) from t_actor where column =  " + parameter;
    jdbcTemplate.queryForObject(sqlInjection, Integer.class); // Noncompliant
    jdbcOperations.queryForObject(sqlInjection, Integer.class);  // Noncompliant

    new PreparedStatementCreatorFactory(sqlInjection);  // Noncompliant
    preparedStatementCreatorFactory.newPreparedStatementCreator(sqlInjection, new Object[] {});  // Noncompliant
  }
}


class Test {
  public void foo(String page, String projectUuid) {
    String from = "from ResourceDBO r, ProjectDBO p where p.id = r.entityId and r.type = :entityType and r.mimeType in :mimeTypes";
    if (projectUuid != null) {
      from += " and p.uuid = :projectUuid";
    }
    String sortField = "lastUpdateTime";
    boolean asc = false;
    if (page != null) {
      String countJql = "select count(*) " + from;
      Session session = null;
      session.createQuery(countJql); // Noncompliant

    }
  }
}

class SQLInjectionB {

  private String user;
  private JdbcTemplate tmpl = new JdbcTemplate();

  private void foo() {
    // field accessed with "this."
    tmpl.batchUpdate(this.user); // Compliant
    tmpl.queryForObject(this.user, String.class); // Compliant

    // field accessed without "this."
    tmpl.batchUpdate(user); // compliant
    tmpl.queryForObject(user, String.class); // compliant
  }
}

class SQLFormat {
  private final Statement stmt;

  public SQLFormat(Statement stmt) {
    this.stmt = stmt;
  }

  public void formatInline(String input) throws SQLException {
    this.stmt.execute(String.format("SELECT %s", input)); // Noncompliant
  }

  public void formatInlineConst() throws SQLException {
    // Allow strings built with `format` if the arguments are constants.
    this.stmt.execute(String.format("SELECT %s", "1"));
  }

  public void formatVar(String input) throws SQLException {
    String query = String.format("SELECT %s", input);
    this.stmt.execute(query); // Noncompliant
  }

  public void formatVarObject(Object input) throws SQLException {
    String query = String.format("SELECT %s", input);
    this.stmt.execute(query); // Noncompliant
  }

  public void formatVarConst() throws SQLException {
    String query = String.format("SELECT %s", "1");
    this.stmt.execute(query);
  }

  public void formatLocale(Locale locale, String input) throws SQLException {
    String query = String.format(locale, "SELECT %s", input);
    this.stmt.execute(query); // Noncompliant
  }

  public void formatLocaleConst(Locale locale) throws SQLException {
    String query = String.format(locale, "SELECT %s", "1");
    this.stmt.execute(query);
  }

  public void formatPrimitiveVar(int input) throws SQLException {
    String query = String.format("SELECT %s", input);
    this.stmt.execute(query);
  }

  public void formatPrimitiveConst() throws SQLException {
    String query = String.format("SELECT %s", 1);
    this.stmt.execute(query);
  }

  public void formatPrimitiveWrapperVar(Long input) throws SQLException {
    String query = String.format("SELECT %s", input);
    this.stmt.execute(query);
  }

  public void formatPrimitiveWrapperConst() throws SQLException {
    String query = String.format("SELECT %s", Long.valueOf(4));
    this.stmt.execute(query);
  }

  public void formatted(String input) throws SQLException {
    String query = "SELECT %s".formatted(input);
    this.stmt.execute(query); // Noncompliant
  }

  public void formattedConst() throws SQLException {
    String query = "SELECT %s".formatted("1");
    this.stmt.execute(query);
  }

  public void formattedInline(String input) throws SQLException {
    this.stmt.execute("SELECT %s".formatted(input)); // Noncompliant
  }

  public void formattedLocalTemplate(int id, String input) throws SQLException {
    String template = "SELECT * FROM t WHERE id = %d";
    this.stmt.execute(template.formatted(id)); // Compliant
    this.stmt.execute(String.format(template, id)); // Compliant
    String dynamicTemplate = "SELECT * FROM t WHERE id = " + input;
    this.stmt.execute(dynamicTemplate.formatted(id)); // Noncompliant
  }

  public void formattedInlineConst() throws SQLException {
    this.stmt.execute("SELECT %s".formatted("1"));
  }

  public void formattedInlineMultipleArgs(String a, String b) throws SQLException {
    this.stmt.execute("SELECT %s FROM %s".formatted(a, b)); // Noncompliant
  }

  public void formattedInlineObject(Object input) throws SQLException {
    this.stmt.execute("SELECT %s".formatted(input)); // Noncompliant
  }

  public void formattedInlinePrimitive(int input) throws SQLException {
    this.stmt.execute("SELECT %s".formatted(input));
  }

  public void formatInlineMultipleArgs(String a, String b) throws SQLException {
    this.stmt.execute(String.format("SELECT %s FROM %s", a, b)); // Noncompliant
  }

  public void formatInlineObject(Object input) throws SQLException {
    this.stmt.execute(String.format("SELECT %s", input)); // Noncompliant
  }

  public void formatInlineLocale(Locale locale, String input) throws SQLException {
    this.stmt.execute(String.format(locale, "SELECT %s", input)); // Noncompliant
  }

  public void formatDynamicTemplate(String template) throws SQLException {
    this.stmt.execute(String.format(template, "1")); // Noncompliant
  }

  public void formattedDynamicReceiver(String template) throws SQLException {
    this.stmt.execute(template.formatted("1")); // Noncompliant
  }

  public void formattedDynamicReceiverNoArgs(String template) throws SQLException {
    this.stmt.execute(template.formatted()); // Noncompliant
  }

  public void plusAssignment(String input) throws SQLException {
    String query = "SELECT";
    query += String.format("WHERE col = %c", input);
    this.stmt.execute(query); // Noncompliant
  }

  public void plusAssignmentConst() throws SQLException {
    String query = "SELECT";
    query += String.format("WHERE col = \"%c\"", "value");
    this.stmt.execute(query); // Compliant
  }

  public void plusAssignmentClassName(String input) throws SQLException {
    String query = "SELECT ";
    query += getClass().getName();
    this.stmt.execute(query); // Compliant

    String query2 = "SELECT ";
    query2 += "." + SQLInjection.class.getSimpleName();
    this.stmt.execute(query2); // Compliant

    String query3 = "SELECT ";
    query3 += SQLInjection.class.getName() + input;
    this.stmt.execute(query3); // Noncompliant
  }

  public void constantTernaryAndPrimitives(boolean asc, int offset, Integer limit, String input, EntityManager em) {
    em.createNativeQuery("SELECT * FROM entity ORDER BY x " + (asc ? "ASC" : "DESC")); // Compliant
    em.createNativeQuery("SELECT * FROM entity OFFSET " + offset + " LIMIT " + limit); // Compliant
    String query = "SELECT * FROM entity OFFSET " + offset;
    query += " LIMIT " + limit;
    em.createNativeQuery(query); // Compliant
    em.createNativeQuery("SELECT * FROM entity ORDER BY " + (asc ? "ASC" : input)); // Noncompliant
    em.createNativeQuery("SELECT * FROM entity ORDER BY " + (asc ? input : "DESC")); // Noncompliant
    em.createNativeQuery("SELECT * FROM entity ORDER BY " + (asc ? (offset > 0 ? "A" : "B") : "C")); // Compliant
  }

  private static final String PRODUCT_OPERAND = "p.product_id";
  private static final String IN_TEMPLATE = "SELECT * FROM t WHERE id IN (%s)";
  private JdbcTemplate fixedJdbc;
  private String fieldFragment;
  @Value("${query.hint:/*+ x */}")
  private String configuredHint;

  private String literalWhere(boolean a, boolean b) {
    StringBuilder sb = new StringBuilder();
    if (a) {
      sb.append(" AND account_id = :accountId");
    }
    if (b) {
      sb.append(" AND room_id = :roomId").append(" AND x = 1");
    }
    return sb.toString();
  }

  private StringBuilder literalBuilder(boolean a) {
    StringBuilder sb = new StringBuilder("");
    if (a) {
      sb.append(" AND x = :x");
    }
    return sb;
  }

  private static String literalStatic() {
    return " AND y = :y";
  }

  private String literalConcat(boolean a) {
    if (a) {
      return " AND a = :a" + " AND b = :b";
    }
    return "";
  }

  private String dynamicWhere(String param) {
    return " AND x = " + param;
  }

  private String dynamicBuilderWhere(String param) {
    StringBuilder sb = new StringBuilder();
    sb.append(" AND x = ").append(param);
    return sb.toString();
  }

  private String dynamicBuilderAliasWhere(String param) {
    StringBuilder sb = new StringBuilder();
    StringBuilder alias = sb;
    alias.append(param);
    return sb.toString();
  }

  private String escapedBuilderWhere(String param) {
    StringBuilder sb = new StringBuilder();
    consume(sb);
    return sb.toString();
  }

  private String builderFromParam(String param) {
    StringBuilder sb = new StringBuilder(param);
    return sb.toString();
  }

  private String mixedReturns(boolean a, String param) {
    if (a) {
      return " AND a = :a";
    }
    return " AND b = " + param;
  }

  private String fieldReturn() {
    return fieldFragment;
  }

  private String recursiveHelper(int n) {
    return " AND r = :r" + recursiveHelper(n - 1);
  }

  private String callingHelper() {
    return " AND c = :c" + literalConcat(true);
  }

  private String lambdaReturn() {
    Supplier<String> supplier = () -> {
      return fieldFragment;
    };
    return " AND l = :l";
  }

  private String anonymousClassReturn() {
    Supplier<String> supplier = new Supplier<>() {
      @Override
      public String get() {
        return fieldFragment;
      }
    };
    return " AND a = :a";
  }

  String nonPrivateHelper() {
    return " AND n = :n";
  }

  private void consume(StringBuilder sb) {
  }

  private final StringBuilder fieldBuilder = new StringBuilder("SELECT 1");

  private List<String> columns() {
    return null;
  }

  final String finalHelper() {
    return " AND f = :f";
  }

  private native String nativeHelper();

  private String throwingHelper() {
    throw new IllegalStateException();
  }

  private StringBuilder dynamicBuilderHelper(String param) {
    StringBuilder sb = new StringBuilder();
    sb.append(param);
    return sb;
  }

  private String nestedBuilderHelper(boolean a) {
    StringBuilder nested = literalBuilder(a);
    return nested.toString();
  }

  void fixedFragmentHelpers(boolean a, boolean b, String param, MapSqlParameterSource params) {
    fixedJdbc.query("SELECT count(*) FROM assignment" + literalWhere(a, b), (rs, i) -> 1); // Compliant
    String sql = "SELECT count(*) FROM assignment" + literalWhere(a, b);
    fixedJdbc.query(sql, (rs, i) -> 1); // Compliant
    StringBuilder where = literalBuilder(a);
    fixedJdbc.query("SELECT 1 FROM t" + where, (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t" + literalStatic(), (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t" + literalConcat(a), (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t WHERE x = %s".formatted(literalStatic()), (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t" + callingHelper(), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + lambdaReturn(), (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t" + anonymousClassReturn(), (rs, i) -> 1); // Compliant

    fixedJdbc.query("SELECT 1 FROM t" + dynamicWhere(param), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + dynamicBuilderWhere(param), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + dynamicBuilderAliasWhere(param), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + escapedBuilderWhere(param), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + builderFromParam(param), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + mixedReturns(a, param), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + fieldReturn(), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + recursiveHelper(3), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + nonPrivateHelper(), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + fieldFragment, (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + param, (rs, i) -> 1); // Noncompliant
  }

  void repeatedPlaceholders(List<String> ids, String param) {
    String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + placeholders + ")", (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + String.join(", ", Collections.nCopies(ids.size(), "(?)")) + ")", (rs, i) -> 1); // Compliant
    fixedJdbc.query(IN_TEMPLATE.formatted(placeholders), (rs, i) -> 1); // Compliant
    fixedJdbc.query(String.format(IN_TEMPLATE, placeholders), (rs, i) -> 1); // Compliant

    String badElement = String.join(",", Collections.nCopies(ids.size(), param));
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + badElement + ")", (rs, i) -> 1); // Noncompliant
    String badDelimiter = String.join(param, Collections.nCopies(ids.size(), "?"));
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + badDelimiter + ")", (rs, i) -> 1); // Noncompliant
    String plainJoin = String.join(",", ids);
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + plainJoin + ")", (rs, i) -> 1); // Noncompliant
    String reassigned = String.join(",", Collections.nCopies(ids.size(), "?"));
    reassigned = param;
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + reassigned + ")", (rs, i) -> 1); // Noncompliant
  }

  void mappedPlaceholders(List<String> rows, String param) {
    String values = rows.stream().map(r -> "(?, ?)").collect(Collectors.joining(", "));
    fixedJdbc.query("INSERT INTO t VALUES %s".formatted(values), (rs, i) -> 1); // Compliant
    fixedJdbc.query("INSERT INTO t VALUES " + rows.stream().map(r -> "(?)").collect(Collectors.joining(",")), (rs, i) -> 1); // Compliant

    String fromElement = rows.stream().map(r -> "(" + r + ")").collect(Collectors.joining(", "));
    fixedJdbc.query("INSERT INTO t VALUES " + fromElement, (rs, i) -> 1); // Noncompliant
    String badDelimiter = rows.stream().map(r -> "(?)").collect(Collectors.joining(param));
    fixedJdbc.query("INSERT INTO t VALUES " + badDelimiter, (rs, i) -> 1); // Noncompliant
    String blockLambda = rows.stream().map(r -> { return "(?)"; }).collect(Collectors.joining(","));
    fixedJdbc.query("INSERT INTO t VALUES " + blockLambda, (rs, i) -> 1); // Noncompliant
  }

  void loopsAndConstants(List<String> ids, List<String> columns) {
    StringBuilder literalLoop = new StringBuilder("SELECT 1 FROM t WHERE 1 = 0");
    for (String id : ids) {
      literalLoop.append(" OR code = ?");
    }
    fixedJdbc.query(literalLoop.toString(), (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t WHERE 1 = 0" + literalLoop.toString(), (rs, i) -> 1); // Compliant

    String concatenatedLoop = "SELECT 1 FROM t WHERE 1 = 0";
    for (String id : ids) {
      concatenatedLoop += " OR code = ?";
    }
    fixedJdbc.query(concatenatedLoop, (rs, i) -> 1); // Compliant

    String elementLoop = "SELECT 1 FROM t WHERE 1 = 0";
    for (String column : columns) {
      elementLoop += " OR " + column + " = ?";
    }
    fixedJdbc.query(elementLoop, (rs, i) -> 1); // Noncompliant

    fixedJdbc.query("SELECT 1 FROM t WHERE %1$s = ?".formatted(PRODUCT_OPERAND), (rs, i) -> 1); // Compliant
    String clause = "WHERE %1$s = ?".formatted(PRODUCT_OPERAND);
    fixedJdbc.query("SELECT 1 FROM t " + clause, (rs, i) -> 1); // Compliant
  }

  void dynamicBuilderInCaller(String param) {
    StringBuilder sb = new StringBuilder("SELECT 1 FROM t WHERE x = ");
    sb.append(param);
    fixedJdbc.query("SELECT 1 FROM t" + sb.toString(), (rs, i) -> 1); // Noncompliant
    StringBuilder passed = new StringBuilder("SELECT 1 FROM t");
    consume(passed);
    fixedJdbc.query("SELECT 1 FROM t" + passed.toString(), (rs, i) -> 1); // Noncompliant
    StringBuilder fixed = new StringBuilder("SELECT 1 FROM t");
    fixed.append(" WHERE x = 1");
    fixedJdbc.query("SELECT 1 FROM t" + fixed.toString(), (rs, i) -> 1); // Compliant
  }

  void builderEdgeCases(boolean a, String param) {
    StringBuilder self = new StringBuilder("SELECT 1");
    self.append(self.toString());
    fixedJdbc.query("x" + self.toString(), (rs, i) -> 1); // Noncompliant

    StringBuilder indirect = new StringBuilder("SELECT 1");
    String snapshot = indirect.toString();
    indirect.append(snapshot);
    fixedJdbc.query("x" + indirect.toString(), (rs, i) -> 1); // Noncompliant

    StringBuilder extended = literalBuilder(a);
    extended.append(param);
    fixedJdbc.query("SELECT 1 FROM t" + extended, (rs, i) -> 1); // Noncompliant

    StringBuilder original = literalBuilder(a);
    StringBuilder alias = original;
    alias.append(param);
    fixedJdbc.query("SELECT 1 FROM t" + original, (rs, i) -> 1); // Noncompliant

    StringBuilder escaping = literalBuilder(a);
    Supplier<StringBuilder> blockLeak = () -> {
      return escaping;
    };
    blockLeak.get().append(param);
    fixedJdbc.query("SELECT 1 FROM t" + escaping, (rs, i) -> 1); // Noncompliant

    StringBuilder escapingAnonymous = literalBuilder(a);
    Supplier<StringBuilder> anonymousLeak = new Supplier<>() {
      @Override
      public StringBuilder get() {
        return escapingAnonymous;
      }
    };
    anonymousLeak.get().append(param);
    fixedJdbc.query("SELECT 1 FROM t" + escapingAnonymous, (rs, i) -> 1); // Noncompliant

    StringBuilder returned = literalBuilder(a);
    fixedJdbc.query("SELECT 1 FROM t" + returned, (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t %s".formatted(returned), (rs, i) -> 1); // Compliant
  }

  void formatWithLocale(String param, Locale locale) {
    fixedJdbc.query(String.format(locale, "SELECT %s", "1"), (rs, i) -> 1); // Compliant
    fixedJdbc.query(String.format("SELECT '%s'", new Locale(param)), (rs, i) -> 1); // Noncompliant
  }

  void configuredValue() {
    fixedJdbc.query("SELECT " + configuredHint + " 1 FROM t", (rs, i) -> 1); // Noncompliant
  }

  void conservativeShapes(String param, List<String> rows, StringBuilder parameterBuilder) {
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + String.join(",", "a", "b") + ")", (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN (" + String.join(",", columns()) + ")", (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN " + rows.stream().collect(Collectors.toList()), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN " + rows.stream().filter(r -> true).collect(Collectors.joining(",")), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t WHERE id IN " + rows.stream().map(String::trim).collect(Collectors.joining(",")), (rs, i) -> 1); // Noncompliant

    String formatted = param.formatted("1");
    fixedJdbc.query("SELECT 1 FROM t WHERE " + formatted, (rs, i) -> 1); // Noncompliant

    StringBuilder inner = new StringBuilder("a");
    StringBuilder outer = new StringBuilder("b");
    outer.append(inner);
    fixedJdbc.query("SELECT 1 FROM t" + outer, (rs, i) -> 1); // Noncompliant

    StringBuilder fixed = new StringBuilder("a");
    fixedJdbc.query("SELECT 1 FROM t" + fixed.append("b").toString(), (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t" + new StringBuilder("a").toString(), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + fieldBuilder.toString(), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + parameterBuilder.toString(), (rs, i) -> 1); // Noncompliant

    StringBuilder late;
    late = new StringBuilder("a");
    fixedJdbc.query("SELECT 1 FROM t" + late, (rs, i) -> 1); // Noncompliant
    StringBuilder chained = new StringBuilder("a").append("b");
    fixedJdbc.query("SELECT 1 FROM t" + chained, (rs, i) -> 1); // Noncompliant
    StringBuilder fromDynamicHelper = dynamicBuilderHelper(param);
    fixedJdbc.query("SELECT 1 FROM t" + fromDynamicHelper, (rs, i) -> 1); // Noncompliant
    StringBuilder measured = new StringBuilder("a");
    int length = measured.length();
    fixedJdbc.query("SELECT 1 FROM t" + measured, (rs, i) -> 1); // Noncompliant

    fixedJdbc.query("SELECT 1 FROM t" + nestedBuilderHelper(true), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + finalHelper(), (rs, i) -> 1); // Compliant
    fixedJdbc.query("SELECT 1 FROM t" + nativeHelper(), (rs, i) -> 1); // Noncompliant
    fixedJdbc.query("SELECT 1 FROM t" + throwingHelper(), (rs, i) -> 1); // Noncompliant
  }
}

class SQLInjectionStaticFinalConstants {
  private static final String AUDIT_TABLE = "AUDIT_LOG";
  private static final String SCHEMA = "app";
  private static final String QUALIFIED_AUDIT_TABLE = SCHEMA + ".AUDIT_LOG";
  private static final String FROM_ENV = System.getenv("AUDIT_TABLE");
  private static String mutableTable = "AUDIT_LOG";

  void constantIdentifier(Connection connection) throws SQLException {
    connection.prepareStatement("DELETE FROM " + AUDIT_TABLE); // Compliant
  }

  void qualifiedConstantIdentifier(Connection connection) throws SQLException {
    connection.prepareStatement("DELETE FROM " + QUALIFIED_AUDIT_TABLE); // Compliant
    connection.prepareStatement("DELETE FROM " + SQLInjectionStaticFinalConstants.AUDIT_TABLE); // Compliant
  }

  void parameter(Connection connection, String tableName) throws SQLException {
    connection.prepareStatement("DELETE FROM " + tableName); // Noncompliant
  }

  void nonFinalField(Connection connection) throws SQLException {
    connection.prepareStatement("DELETE FROM " + mutableTable); // Noncompliant
  }

  void notACompileTimeConstant(Connection connection) throws SQLException {
    connection.prepareStatement("DELETE FROM " + FROM_ENV); // Noncompliant
  }
}

class SQLInjectionDerivedConstants {
  private static final String SCHEMA = "app";
  private static final String TABLE = SCHEMA + ".AUDIT";
  private static final String FORMATTED_QUERY = "SELECT * FROM %s".formatted(TABLE);
  private static final String COLUMNS = String.join(", ", "id", "name");
  private static final String JOINED_QUERY = "SELECT %s FROM t".formatted(COLUMNS);
  private static final String OPERAND = "x * %s".formatted("2");
  private static final String TEXT_BLOCK_QUERY = """
    UPDATE t SET v = %s
    """.formatted(OPERAND);
  private static final String REPLACED_QUERY = FORMATTED_QUERY.replace("*", "id");
  private static final String UPPER_QUERY = FORMATTED_QUERY.toUpperCase().trim();
  private static final String CONCAT_QUERY = SCHEMA.concat(".t");
  private static final String LOCALE_FORMAT_QUERY = String.format(java.util.Locale.ROOT, "SELECT %s", SCHEMA);
  private static final String LOCALE_QUERY = FORMATTED_QUERY.toUpperCase(java.util.Locale.ROOT).toLowerCase(java.util.Locale.ENGLISH);
  private static final String PRIMITIVE_ARG_QUERY = String.format("SELECT * FROM t LIMIT %d", 10);
  private static final String SELF_REFERENCE_QUERY = SQLInjectionDerivedConstants.SELF_REFERENCE_QUERY_B + "a";
  private static final String SELF_REFERENCE_QUERY_B = SQLInjectionDerivedConstants.SELF_REFERENCE_QUERY + "b";

  private static final String ENV = System.getenv("T");
  private static final String ENV_QUERY = "SELECT * FROM %s".formatted(ENV);
  private static final String TEMPLATE = "SELECT * FROM %s";
  private static String mutable = "T";
  private static final String MUTABLE_QUERY = "SELECT * FROM %s".formatted(mutable);
  private static final String METHOD_QUERY = "SELECT * FROM %s".formatted(System.getProperty("t"));
  private static final String NO_INITIALIZER;
  private final String instanceFinal = "t";
  private static final String INSTANCE_FINAL_QUERY = "SELECT * FROM %s".formatted(new SQLInjectionDerivedConstants().instanceFinal);

  static {
    NO_INITIALIZER = System.getenv("T");
  }

  void formatted(Statement st) throws SQLException {
    st.execute(FORMATTED_QUERY); // Compliant
    st.execute(JOINED_QUERY); // Compliant
    st.execute(TEXT_BLOCK_QUERY); // Compliant
    st.execute(REPLACED_QUERY); // Compliant
    st.execute(UPPER_QUERY); // Compliant
    st.execute(CONCAT_QUERY); // Compliant
    st.execute(LOCALE_QUERY); // Compliant
    st.execute(PRIMITIVE_ARG_QUERY); // Compliant
    st.execute("SELECT * FROM " + FORMATTED_QUERY); // Compliant
    st.execute(SQLInjectionDerivedConstants.FORMATTED_QUERY); // Compliant
  }

  void instanceOperations(Statement st, String table) throws SQLException {
    st.execute("SELECT * FROM " + REPLACED_QUERY); // Compliant
    st.execute("SELECT * FROM " + FORMATTED_QUERY.replace("*", "id").trim()); // Compliant
    st.execute("SELECT * FROM " + SCHEMA.toUpperCase()); // Compliant
    st.execute("SELECT * FROM " + LOCALE_FORMAT_QUERY); // Compliant
    st.execute("SELECT * FROM " + table.trim()); // Noncompliant
    st.execute("SELECT * FROM " + SCHEMA.replace("a", table)); // Noncompliant
    st.execute("SELECT * FROM " + table.concat(".t")); // Noncompliant
  }

  void cycle(Statement st) throws SQLException {
    st.execute(SELF_REFERENCE_QUERY); // Noncompliant
  }

  void notConstant(Statement st, String table) throws SQLException {
    st.execute(ENV_QUERY); // Noncompliant
    st.execute(MUTABLE_QUERY); // Noncompliant
    st.execute(METHOD_QUERY); // Noncompliant
    st.execute("SELECT * FROM " + NO_INITIALIZER); // Noncompliant
    st.execute(INSTANCE_FINAL_QUERY); // Noncompliant
    st.execute(TEMPLATE.formatted(table)); // Noncompliant
    st.execute("SELECT " + String.join(",", "a", table)); // Noncompliant
    st.execute("SELECT " + String.join(",", "a", "b")); // Compliant
  }
}

class SQLInjectionHexEncodedValues {
  void hexFormat(JdbcTemplate jdbcTemplate, byte[] digest, byte[] bytes) throws Exception {
    String tmpTable = "tmp_" + java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + tmpTable + " AS SELECT 1"); // Compliant
    String upper = "tmp_" + java.util.HexFormat.of().withUpperCase().formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + upper + " AS SELECT 1"); // Compliant
    String sliced = "tmp_" + (java.util.HexFormat.of().formatHex(digest, 0, 4));
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + sliced + " AS SELECT 1"); // Compliant
  }

  void digestUtils(JdbcTemplate jdbcTemplate, String reportId) {
    String tmpTable = "tmp_" + org.apache.commons.codec.digest.DigestUtils.sha256Hex(reportId);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + tmpTable + " AS SELECT 1"); // Compliant
    jdbcTemplate.execute("DROP TABLE " + org.apache.commons.codec.digest.DigestUtils.md5Hex(reportId)); // Compliant
  }

  void commonsCodecHex(Statement stmt, java.security.MessageDigest m, byte[] bytes) throws SQLException {
    final String tmpTable = "tmp_" + new String(org.apache.commons.codec.binary.Hex.encodeHex(m.digest()));
    stmt.executeUpdate(String.format("DROP TEMPORARY TABLE IF EXISTS %s", tmpTable)); // Compliant
    stmt.executeUpdate("DROP TABLE " + org.apache.commons.codec.binary.Hex.encodeHexString(bytes)); // Compliant
  }

  void hexFormatVariants(JdbcTemplate jdbcTemplate, byte[] digest) {
    String appended = "tmp_" + java.util.HexFormat.of().formatHex(new StringBuilder("Some_fixed_id"), digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + appended + " AS SELECT 1"); // Compliant

    String lower = "tmp_" + java.util.HexFormat.of().withLowerCase().formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + lower + " AS SELECT 1"); // Compliant

    java.util.HexFormat formatter = java.util.HexFormat.of();
    String fromLocal = "tmp_" + formatter.formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + fromLocal + " AS SELECT 1"); // Compliant

    String noDelimiter = "tmp_" + java.util.HexFormat.ofDelimiter("").formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + noDelimiter + " AS SELECT 1"); // Compliant

    StringBuilder builder = new StringBuilder("tmp_");
    java.util.HexFormat.of().formatHex(builder, digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + builder.toString() + " AS SELECT 1"); // Compliant

    String chained = new StringBuilder("tmp_").append(java.util.HexFormat.of().formatHex(digest)).toString();
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + chained + " AS SELECT 1"); // Compliant

    jdbcTemplate.execute(String.format("CREATE TEMPORARY TABLE %s AS SELECT 1", "tmp_" + java.util.HexFormat.of().formatHex(digest))); // Compliant
  }

  void hexFormatVariantsStillRaise(JdbcTemplate jdbcTemplate, byte[] digest, String reportId) {
    java.util.HexFormat prefixedFormatter = java.util.HexFormat.of().withPrefix("'");
    String fromPrefixedLocal = "tmp_" + prefixedFormatter.formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + fromPrefixedLocal + " AS SELECT 1"); // Noncompliant

    String lowerPrefixed = "tmp_" + java.util.HexFormat.of().withLowerCase().withPrefix("'").formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + lowerPrefixed + " AS SELECT 1"); // Noncompliant

    StringBuilder dynamicBuilder = new StringBuilder(reportId);
    java.util.HexFormat.of().formatHex(dynamicBuilder, digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + dynamicBuilder.toString() + " AS SELECT 1"); // Noncompliant

    String dynamicChain = new StringBuilder(reportId).append(java.util.HexFormat.of().formatHex(digest)).toString();
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + dynamicChain + " AS SELECT 1"); // Noncompliant

    jdbcTemplate.execute(String.format("CREATE TEMPORARY TABLE %s AS SELECT 1", reportId + java.util.HexFormat.of().formatHex(digest))); // Noncompliant

    StringBuilder chainedBuilder = new StringBuilder("Some_fixed_id");
    java.util.HexFormat.of().formatHex(chainedBuilder, digest).append(reportId);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + chainedBuilder.toString() + " AS SELECT 1"); // Noncompliant

    StringBuilder aliasedBuilder = new StringBuilder("Some_fixed_id");
    StringBuilder alias = java.util.HexFormat.of().formatHex(aliasedBuilder, digest);
    alias.append(reportId);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + aliasedBuilder.toString() + " AS SELECT 1"); // Noncompliant

    java.util.HexFormat plain = java.util.HexFormat.of();
    java.util.HexFormat delimited = java.util.HexFormat.ofDelimiter(";");
    String chosen = "tmp_" + (reportId.isEmpty() ? plain : delimited).formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + chosen + " AS SELECT 1"); // Noncompliant

    StringBuilder readByLibrary = new StringBuilder("Some_fixed_id");
    String.valueOf(java.util.HexFormat.of().formatHex(readByLibrary, digest));
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + readByLibrary.toString() + " AS SELECT 1"); // Noncompliant
  }

  void stillRaises(JdbcTemplate jdbcTemplate, Statement stmt, byte[] digest, String query, String reportId) throws SQLException {
    String base64 = "tmp_" + java.util.Base64.getEncoder().encodeToString(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + base64 + " AS SELECT 1"); // Noncompliant
    String appended = "tmp_" + java.util.HexFormat.of().formatHex(new StringBuilder(reportId), digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + appended + " AS SELECT 1"); // Noncompliant
    String delimited = "tmp_" + java.util.HexFormat.ofDelimiter(";").formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + delimited + " AS SELECT 1"); // Noncompliant
    String prefixed = "tmp_" + java.util.HexFormat.of().withPrefix("'").formatHex(digest);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + prefixed + " AS SELECT 1"); // Noncompliant
    String userDefined = "tmp_" + toHexString(reportId);
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + userDefined + " AS SELECT 1"); // Noncompliant
    String tmpTable = "tmp_" + org.apache.commons.codec.digest.DigestUtils.sha256Hex(reportId);
    stmt.execute(String.format("CREATE TEMPORARY TABLE %s AS %s", tmpTable, query)); // Noncompliant
    String chars = "tmp_" + org.apache.commons.codec.binary.Hex.encodeHex(digest).toString();
    jdbcTemplate.execute("CREATE TEMPORARY TABLE " + chars + " AS SELECT 1"); // Noncompliant
  }

  private static String toHexString(String value) {
    return value;
  }
}

class SQLInjectionLiteralLoops {
  private static final String[] QUARTZ_TABLES = {"QRTZ_FIRED_TRIGGERS", "QRTZ_SIMPLE_TRIGGERS"};
  private static final List<String> TABLE_LIST = List.of("A", "B");
  private static final String[] MUTABLE_SOURCE = {"A", System.getenv("B")};
  private static String[] nonFinalTables = {"A"};
  public static final String[] PUBLIC_TABLES = {"A", "B"};
  private static final String[] MUTATED_TABLES = {"A", "B"};
  private static final String[] PASSED_TABLES = {"A", "B"};
  private static final List<String> WRITE_THROUGH_LIST = java.util.Arrays.asList("A", "B");

  void staticFinalArray(Connection c) throws SQLException {
    for (String t : QUARTZ_TABLES) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
    for (String t : SQLInjectionLiteralLoops.QUARTZ_TABLES) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
  }

  private static final String[] PARENTHESIZED_TABLES = {"A", "B"};

  void staticFinalArrayIteratedInParentheses(Connection c) throws SQLException {
    for (String t : (PARENTHESIZED_TABLES)) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
  }

  void staticFinalList(Connection c) throws SQLException {
    for (String t : TABLE_LIST) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
  }

  void arrayInitializer(Connection c) throws SQLException {
    for (String t : new String[] {"A", "B"}) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
  }

  void factories(Connection c) throws SQLException {
    for (String t : List.of("A", "B")) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
    for (String t : java.util.Set.of("A", "B")) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
    for (String t : java.util.Arrays.asList("A", "B")) {
      c.prepareStatement("DELETE FROM " + t); // Compliant
    }
  }

  void formatted(Connection c) throws SQLException {
    for (String t : List.of("A", "B")) {
      c.prepareStatement(String.format("DELETE FROM %s", t)); // Compliant
    }
  }

  void sinkFromLocal(Connection c) throws SQLException {
    for (String t : List.of("A", "B")) {
      String query = "DELETE FROM " + t;
      c.prepareStatement(query); // Compliant
    }
  }

  void loopVariableReassignedInParentheses(Connection c, String other) throws SQLException {
    for (String t : List.of("A", "B")) {
      (t) = other;
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  void iterableIsParameter(Connection c, List<String> tables) throws SQLException {
    for (String t : tables) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  void notAllLiterals(Connection c, String extra) throws SQLException {
    for (String t : List.of("A", extra)) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
    for (String t : MUTABLE_SOURCE) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
    for (String t : nonFinalTables) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  void publicFieldIsNotTrusted(Connection c) throws SQLException {
    for (String t : PUBLIC_TABLES) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  void mutatedFieldIsNotTrusted(Connection c, String input) throws SQLException {
    MUTATED_TABLES[0] = input;
    for (String t : MUTATED_TABLES) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
    WRITE_THROUGH_LIST.set(0, input);
    for (String t : WRITE_THROUGH_LIST) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  void fieldPassedElsewhereIsNotTrusted(Connection c) throws SQLException {
    mutate(PASSED_TABLES);
    for (String t : PASSED_TABLES) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  private void mutate(String[] tables) {
    tables[0] = System.getenv("T");
  }

  void localCollection(Connection c) throws SQLException {
    List<String> tables = List.of("A", "B");
    for (String t : tables) {
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  void reassigned(Connection c, String other) throws SQLException {
    for (String t : List.of("A", "B")) {
      t = other;
      c.prepareStatement("DELETE FROM " + t); // Noncompliant
    }
  }

  void appendedLater(Connection c, String other) throws SQLException {
    for (String t : List.of("A", "B")) {
      String query = "DELETE FROM " + t;
      query += other;
      c.prepareStatement(query); // Noncompliant
    }
  }
}

class SQLInjectionPrivateParameters {
  private static final String[] TABLES = {"A", "B"};

  void loop(Connection c) throws SQLException {
    for (String t : TABLES) {
      purge(c, t);
    }
  }

  private void purge(Connection c, String table) throws SQLException {
    c.prepareStatement("DELETE FROM " + table); // Compliant
  }

  void literalCaller(Connection c) throws SQLException {
    single(c, "A");
    this.single(c, "B");
  }

  private void single(Connection c, String table) throws SQLException {
    c.prepareStatement("DELETE FROM " + table); // Compliant
    c.prepareStatement(String.format("DELETE FROM %s", table)); // Compliant
  }

  void chainStart(Connection c) throws SQLException {
    for (String t : TABLES) {
      first(c, t);
    }
  }

  private void first(Connection c, String table) throws SQLException {
    second(c, table);
  }

  private void second(Connection c, String table) throws SQLException {
    c.prepareStatement("DELETE FROM " + table); // Compliant
  }

  void mixedCallers(Connection c, String user) throws SQLException {
    for (String t : TABLES) {
      mixed(c, t);
    }
    mixed(c, user);
  }

  private void mixed(Connection c, String table) throws SQLException {
    c.prepareStatement("DELETE FROM " + table); // Noncompliant
  }

  void nonPrivateCallee(Connection c) throws SQLException {
    publicHelper(c, "A");
  }

  void publicHelper(Connection c, String table) throws SQLException {
    c.prepareStatement("DELETE FROM " + table); // Noncompliant
  }

  void methodReference(Connection c) throws SQLException {
    java.util.function.BiConsumer<Connection, String> consumer = (conn, name) -> {};
    consumer.accept(c, "A");
    referenced("A", c);
  }

  private void referenced(String table, Connection c) {
    try {
      c.prepareStatement("DELETE FROM " + table); // Noncompliant
    } catch (SQLException e) {
    }
  }

  private void referencedTarget() throws SQLException {
    java.util.function.BiConsumer<String, Connection> consumer = this::referenced;
  }

  void neverCalledCaller() {
  }

  private void neverCalled(Connection c, String table) throws SQLException {
    c.prepareStatement("DELETE FROM " + table); // Noncompliant
  }

  void reassignedParameterCaller(Connection c) throws SQLException {
    reassignedParameter(c, "A");
  }

  private void reassignedParameter(Connection c, String table) throws SQLException {
    table = table + System.getenv("X");
    c.prepareStatement("DELETE FROM " + table); // Noncompliant
  }

  void recursiveCaller(Connection c) throws SQLException {
    recursive(c, "A", 3);
  }

  private void recursive(Connection c, String table, int n) throws SQLException {
    c.prepareStatement("DELETE FROM " + table); // Noncompliant
    if (n > 0) {
      recursive(c, table + System.getenv("X"), n - 1);
    }
  }

  void varargsCaller(Connection c, String user) throws SQLException {
    varargs(c, "A", user);
  }

  private void varargs(Connection c, String... tables) throws SQLException {
    c.prepareStatement("DELETE FROM " + String.join(", ", tables)); // Noncompliant
  }
}

class SQLInjectionGeneratedPlaceholders {
  private static final String HQL = "select d from Document d where 1 = 1";

  private String buildSearchFilters(String search, String... columns) {
    String[] searchParams = search.trim().split("\\s+");
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < searchParams.length; i++) {
      String searchParam = ":search" + i;
      for (String column : columns) {
        sb.append(String.format(column + " LIKE %s", searchParam));
      }
    }
    return sb.toString();
  }

  void placeholderNames(EntityManager entityManager, String search) {
    entityManager.createQuery(HQL + " " + buildSearchFilters(search, "d.name") + " "); // Compliant
    entityManager.createQuery(HQL + " " + buildSearchFilters(search, "d.name", "d.title")); // Compliant
  }

  private String buildArrayFilters(String search, String[] columns) {
    StringBuilder sb = new StringBuilder();
    for (String column : columns) {
      sb.append(column).append(" LIKE :search");
    }
    return sb.toString();
  }

  void arrayParameter(EntityManager entityManager, String search) {
    entityManager.createQuery(HQL + buildArrayFilters(search, new String[] {"d.name"})); // Compliant
  }

  private String buildUnsafeFilters(String search, String... columns) {
    StringBuilder sb = new StringBuilder();
    for (String column : columns) {
      sb.append(String.format(column + " LIKE %s", ":search"));
    }
    return sb.toString();
  }

  private String buildWritingFilters(String search, String... columns) {
    columns[0] = search;
    StringBuilder sb = new StringBuilder();
    for (String column : columns) {
      sb.append(column);
    }
    return sb.toString();
  }

  void helperWritesToParameter(EntityManager entityManager, String search) {
    entityManager.createQuery(HQL + buildWritingFilters(search, "d.name")); // Noncompliant
  }

  void userContentInQuery(EntityManager entityManager, String search, String column) {
    entityManager.createQuery(HQL + buildUnsafeFilters(search, column)); // Noncompliant
    entityManager.createQuery(HQL + buildUnsafeFilters(search, "d.name", column)); // Noncompliant
  }

  private String buildSearchFiltersWithContent(String search, String... columns) {
    String[] searchParams = search.trim().split("\\s+");
    StringBuilder sb = new StringBuilder();
    for (String searchParam : searchParams) {
      for (String column : columns) {
        sb.append(String.format(column + " LIKE '%s'", searchParam));
      }
    }
    return sb.toString();
  }

  void userContentAppended(EntityManager entityManager, String search) {
    entityManager.createQuery(HQL + buildSearchFiltersWithContent(search, "d.name")); // Noncompliant
  }

  private String buildSearchFiltersPublic(String search, String... columns) {
    StringBuilder sb = new StringBuilder();
    for (String column : columns) {
      sb.append(column);
    }
    return sb.toString();
  }

  void mixedCallers(EntityManager entityManager, String search, String[] fromCaller) {
    entityManager.createQuery(HQL + buildSearchFiltersPublic(search, "d.name")); // Noncompliant
    entityManager.createQuery(HQL + buildSearchFiltersPublic(search, fromCaller)); // Noncompliant
  }

  private EntityManager em;

  void publicArrayParameter(String... columns) {
    for (String column : columns) {
      em.createQuery("select " + column); // Noncompliant
    }
  }

  void explicitArrayToVarargs(EntityManager entityManager, String search, String[] fromCaller) {
    entityManager.createQuery(HQL + buildSearchFiltersPublicArray(search, new String[] {"d.name", "d.title"})); // Compliant
    entityManager.createQuery(HQL + buildSearchFiltersUnsafeArray(search, new String[] {"d.name", search})); // Noncompliant
    entityManager.createQuery(HQL + buildSearchFiltersUnsafeArray(search, fromCaller)); // Noncompliant
  }

  private String buildSearchFiltersPublicArray(String search, String... columns) {
    StringBuilder sb = new StringBuilder();
    for (String column : columns) {
      sb.append(column);
    }
    return sb.toString();
  }

  private String buildSearchFiltersUnsafeArray(String search, String... columns) {
    StringBuilder sb = new StringBuilder();
    for (String column : columns) {
      sb.append(column);
    }
    return sb.toString();
  }

  void thisCall() {
    this.thisArrayHelper("a", "b");
  }

  private void thisArrayHelper(String... columns) {
    for (String column : columns) {
      em.createQuery("select " + column); // Compliant
    }
  }

  void referenceCall() {
    java.util.function.Consumer<String[]> consumer = this::referencedArrayHelper;
    referencedArrayHelper("a");
  }

  private void referencedArrayHelper(String... columns) {
    for (String column : columns) {
      em.createQuery("select " + column); // Noncompliant
    }
  }

  void arrayCall() {
    arrayHelper(new String[] {"a", "b"});
  }

  private void arrayHelper(String[] columns) {
    for (String column : columns) {
      em.createQuery("select " + column); // Compliant
    }
  }
}

class SQLInjectionCompactConstructor {
  private static EntityManager em;

  private record CompactConstructorRecord(String table) {
    private CompactConstructorRecord {
      em.createQuery("select " + table); // Noncompliant
    }

    CompactConstructorRecord() {
      this("a");
    }
  }
}

class SQLInjectionStringBuilders {
  private static final String TABLE = "db_user";
  private StringBuilder fieldBuilder = new StringBuilder("SELECT * FROM ");

  public void customerReproducer(String username, String password, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder();
    sb.append("SELECT * FROM db_user WHERE username = '");
    sb.append(username);
    sb.append("' AND PASSWORD = '");
    sb.append(password);
    sb.append("'");
    String sql = sb.toString();
    statement.executeQuery(sql); // Noncompliant
  }

  void directToString(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM t WHERE name = ");
    sb.append(name);
    statement.execute(sb.toString()); // Noncompliant
  }

  void stringBuffer(String name, Statement statement) throws SQLException {
    StringBuffer sb = new StringBuffer("SELECT * FROM t WHERE name = ");
    sb.append(name);
    statement.execute(sb.toString()); // Noncompliant
  }

  void chained(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM t WHERE name = ");
    statement.execute(sb.append(name).toString()); // Noncompliant
    statement.execute(new StringBuilder("SELECT * FROM t WHERE name = ").append(name).toString()); // Noncompliant
    statement.execute(new StringBuilder(name).toString()); // Noncompliant
  }

  void chainedAppends(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder();
    sb.append("SELECT * FROM t WHERE name = ").append(name).append(" LIMIT 1");
    statement.execute(sb.toString()); // Noncompliant
  }

  void insert(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder(" FROM t");
    sb.insert(0, name);
    statement.execute(sb.toString()); // Noncompliant
  }

  void concatenatedArgument(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM t WHERE name = ");
    sb.append("'" + name + "'");
    statement.execute(sb.toString()); // Noncompliant
  }

  void formattedArgument(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder();
    sb.append(String.format("SELECT * FROM t WHERE name = '%s'", name));
    statement.execute(sb.toString()); // Noncompliant
  }

  void inLoop(List<String> names, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM t WHERE name IN (");
    for (String name : names) {
      sb.append("'").append(name).append("',");
    }
    sb.append("'')");
    statement.execute(sb.toString()); // Noncompliant
  }

  void constants(Statement statement, int limit, long offset) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM ");
    sb.append(TABLE);
    sb.append(" WHERE a").append(',').append(" = 1 LIMIT ").append(limit).append(" OFFSET ").append(offset);
    sb.append(true);
    statement.execute(sb.toString()); // Compliant
    statement.execute(new StringBuilder("SELECT 1").append(" FROM t").toString()); // Compliant
  }

  void characterParameter(Statement statement, char separator) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM t WHERE a");
    sb.append(separator);
    statement.execute(sb.toString()); // Noncompliant
  }

  void classNames(Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT ");
    sb.append(SQLInjectionStringBuilders.class.getSimpleName());
    statement.execute(sb.toString()); // Compliant
  }

  void builderParameter(StringBuilder sb, String name, Statement statement) throws SQLException {
    sb.append(name);
    statement.execute(sb.toString()); // Compliant
  }

  void builderField(String name, Statement statement) throws SQLException {
    fieldBuilder.append(name);
    statement.execute(fieldBuilder.toString()); // Compliant
  }

  void builderFromHelper(String name, Statement statement) throws SQLException {
    StringBuilder sb = helper();
    sb.append(name);
    statement.execute(sb.toString()); // Noncompliant
    StringBuilder untouched = helper();
    statement.execute(untouched.toString()); // Compliant
  }

  private StringBuilder helper() {
    return new StringBuilder("SELECT * FROM t WHERE name = ");
  }

  void toStringBeforeAppend(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT 1");
    String sql = sb.toString();
    statement.execute(sql); // Noncompliant
    sb.append(name);
  }

  void appendedBuilders(String name, Statement statement) throws SQLException {
    StringBuilder where = new StringBuilder(" WHERE 1=1");
    where.append(" AND a = ?");
    StringBuilder sql = new StringBuilder("SELECT * FROM t");
    sql.append(where);
    statement.execute(sql.toString()); // Compliant

    StringBuilder dynamicWhere = new StringBuilder(" WHERE name = ");
    dynamicWhere.append(name);
    StringBuilder dynamicSql = new StringBuilder("SELECT * FROM t");
    dynamicSql.append(dynamicWhere);
    statement.execute(dynamicSql.toString()); // Noncompliant

    StringBuilder self = new StringBuilder("SELECT * FROM t");
    self.append(self);
    statement.execute(self.toString()); // Compliant
  }

  void chainedInitializer(String name, Statement statement) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM t WHERE name = ").append(name);
    statement.execute(sb.toString()); // Noncompliant
    StringBuilder fixed = new StringBuilder("SELECT * FROM t").append(" WHERE 1 = 1");
    statement.execute(fixed.toString()); // Compliant
    StringBuilder chainedReassignment;
    chainedReassignment = new StringBuilder("SELECT ").append(name);
    statement.execute(chainedReassignment.toString()); // Noncompliant
  }

  void toStringArguments(String name, Statement statement) throws SQLException {
    StringBuilder where = new StringBuilder(" WHERE 1=1");
    if (where.length() > 0) {
      where.insert(0, " ");
    }
    StringBuilder sql = new StringBuilder("SELECT * FROM t");
    sql.append(where.toString());
    statement.execute(sql.toString()); // Compliant
    StringBuilder dynamicSql = new StringBuilder("SELECT * FROM t");
    dynamicSql.append(new StringBuilder(" AND name = ").append(name).toString());
    statement.execute(dynamicSql.toString()); // Noncompliant
  }

  void reassignedBuilder(String name, Statement statement) throws SQLException {
    StringBuilder late;
    late = new StringBuilder(name);
    statement.execute(late.toString()); // Noncompliant

    StringBuilder replaced = new StringBuilder("SELECT 1");
    replaced = new StringBuilder("SELECT " + name);
    statement.execute(replaced.toString()); // Noncompliant

    StringBuilder fixedReplacement = new StringBuilder("SELECT 1");
    fixedReplacement = new StringBuilder("SELECT 2");
    statement.execute(fixedReplacement.toString()); // Compliant
  }

  void otherSinks(String name, Connection connection, EntityManager entityManager) throws SQLException {
    StringBuilder sb = new StringBuilder("SELECT * FROM t WHERE name = ");
    sb.append(name);
    connection.prepareStatement(sb.toString()); // Noncompliant
    entityManager.createNativeQuery(sb.toString()); // Noncompliant
  }

  void parenthesizedMutators(String name, Statement statement) throws SQLException {
    StringBuilder direct = new StringBuilder("SELECT * FROM t WHERE name = ");
    (direct).append(name);
    statement.execute(direct.toString()); // Noncompliant

    StringBuilder chained = new StringBuilder("SELECT * FROM t WHERE name = ");
    (chained.append("a")).append(name);
    statement.execute(chained.toString()); // Noncompliant
  }
}
