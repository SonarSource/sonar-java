package checks;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.slf4j.LoggerFactory;

class LoggedRethrownExceptionsCheckSample {
  static final org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(LoggedRethrownExceptionsCheckSample.class);
  Object contextInfo;
  boolean flag;
  int foo;

  public void foo() throws Exception {
    Logger logger = java.util.logging.Logger.getAnonymousLogger("");
    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "", e);
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "", e);
      throw new MySQLException(contextInfo);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "MyError: " + e);
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, e.getMessage());
      throw new MySQLException(contextInfo, e);
    }


    try {
      doSomething();
    } catch (SQLException e) {
      e.getMessage();
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.logp(Level.ALL, "foo", "bar", e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.logrb(Level.ALL, "foo", "bar", "", e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.config(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.info(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.throwing("foo", "bar", e);
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.severe(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.warning(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      slf4jLogger.debug(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      slf4jLogger.error(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      slf4jLogger.info(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      slf4jLogger.trace(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      slf4jLogger.warn(e.getMessage());
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "MyError: " + e);
      handleException(e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "", logger);
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      anotherMethod(Level.ALL, "", e);
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      if (flag) {
        logger.log(Level.ALL, "", e);
      }
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      foo++;
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      throw new MySQLException(contextInfo, e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "", e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "", e);
      throw e;
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "MyError: " + e);
      throw e;
    }

    try {
      doSomething();
    } catch (SQLException e) {
      slf4jLogger.error(e.getMessage());
      throw e;
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "", e);
      throw new SQLException("operation context", e);
    }

    try {
      doSomething();
    } catch (SQLException e) {
      logger.log(Level.ALL, "", e);
      throw new RuntimeException("operation failed", e);
    }

    Exception e1 = new Exception();
    logger.log(Level.ALL, "", logger);
    throw new MySQLException(contextInfo, e1);
  }

  private static void doSomething() throws SQLException { }
  private void anotherMethod(Level all, String string, SQLException e) { }
  private void handleException(Exception e) { }

  private static class MySQLException extends SQLException {
    public MySQLException(Object o, Exception e) { }
    public MySQLException(Object o) { }
  }
}
