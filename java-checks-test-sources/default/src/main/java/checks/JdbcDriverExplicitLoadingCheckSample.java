package checks;

class JdbcDriverExplicitLoadingCheckSample {
  private static final String DRIVER = "com.mysql.jdbc.Driver";

  void doStuff() throws ClassNotFoundException {
    Class.forName("org.h2.Driver");

    Class.forName("com.mysql.jdbc.Driver");
    Class.forName("oracle.jdbc.driver.OracleDriver");
    Class.forName("com.ibm.db2.jdbc.app.DB2Driver");
    Class.forName("com.ibm.db2.jdbc.net.DB2Driver");
    Class.forName("com.ibm.db2.jcc.DB2Driver");
    Class.forName("com.sybase.jdbc.SybDriver");
    Class.forName("com.sybase.jdbc2.jdbc.SybDriver");
    Class.forName("com.teradata.jdbc.TeraDriver");
    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
    Class.forName("org.postgresql.Driver");
    Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
    Class.forName("org.hsqldb.jdbc.JDBCDriver");
    Class.forName("org.h2.Driver");
    Class.forName("org.firebirdsql.jdbc.FBDriver");
    Class.forName("net.sourceforge.jtds.jdbc.Driver");
    Class.forName(DRIVER);

    Class.forName("java.lang.String");
    Class.forName(javax.print.ServiceUIFactory.DIALOG_UI);
  }
}
