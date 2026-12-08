package checks;

import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.text.FieldPosition;
import java.text.MessageFormat;
import java.util.Calendar;
import java.util.Formatter;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.Random;
import java.util.stream.IntStream;
import org.apache.logging.log4j.LogManager;

public class PrintfMisuseCheckSample {

  // used inside the tested file
  public static final String COMPILE_TIME_CONSTANT = "message";
  public static final String NON_COMPILE_TIME_CONSTANT = "" + new Random().nextInt();

  java.util.logging.Logger loggerField = java.util.logging.Logger.getAnonymousLogger("som.foo.resources.i18n.LogMessages");
  void foo(Calendar c) throws IOException {
    Object myObject = new Object();
    Object[] objs = new Object[]{14};
    double value = 1.0;
    Locale loc = Locale.US;
    // String format ===================================================================================================
    String.format("The value of my integer is %d", "Hello World");
    String.format("First {0} and then {1}", "foo", "bar");
    String.format("{1}", "foo", "bar");
    String.format("Duke's Birthday year is %tX", 12l);
    String.format("Display %3$d and then %d", 1, 2, 3);
    String.format("Display %2$d and then %2$d", 1, 2);
    String.format("Too many arguments %d and %d", 1, 2, 3);
    String.format("Not enough arguments %d and %d", 1);
    String.format("%1$d %2$d %9$-3.3s", 1, 2, "hello");
    String.format("%12$s", 1, 2, "hello");
    String.format("First Line\n %d", 1);
    String.format("First Line");
    String.format("First Line%%");
    String.format("First Line%n");
    String.format("%< is equals to %d", 2);
    String.format("Is myObject null ? %b", myObject);
    String.format("boolean are %b, %b, %b and %b", true, Boolean.TRUE, false, Boolean.FALSE);
    String.format("value is " + value);
    String.format((String) "");
    String.format(value + "value is ");
    String.format("value is " + NON_COMPILE_TIME_CONSTANT);
    String.format("value is " + COMPILE_TIME_CONSTANT);
    String.format("%s " + value, new Exception());
    String.format("string without arguments");
    String.format("%s", new Exception());
    String.format("%d %d", new Object[]{1,2});
    String.format("%d %d", new Object[]{1,2,3});
    String.format("%d %d", new Object[]{1});
    String.format("%d %d", objs);
    String.format("%d %d", new Object[42]);
    String.format("%d%d", IntStream.range(0, 2).mapToObj(Integer::valueOf).toArray());
    String.format("%d%d", IntStream.range(0, 2).mapToObj(Integer::valueOf).toArray(Object[]::new));
    String.format("Result %s %s",new Exception(),new Exception(),new Exception());
    String.format("Result %s %s",new Object[] {new Exception(),new Exception(),new Exception()});
    String.format("Result %s %s",new Exception(),new Exception());
    String.format("Result %s %s",new Object[] {new Exception(),new Exception()});
    String.format("Result %s %s",new Exception());
    String.format("Result %s %s",new Object[] {new Exception()});

    String.format("Too many arguments %d and %d and %d", 1, 2, 3, 4);
    String.format("normal %d%% ", 1);
    String.format("Duke's Birthday year is %t", 12l);
    String.format("Duke's Birthday year is %tH", 12l);
    String.format("Duke's Birthday year is %tH", Long.valueOf(12L));
    String.format("Duke's Birthday year is %tH", loc);
    String.format("%08d%n", 1);
    GregorianCalendar gc = (GregorianCalendar) GregorianCalendar.getInstance();
    String.format("Duke's Birthday year is %tH", gc);
    String.format("Duke's Birthday year is %t", loc);
    String.format("Accessed before %tF%n", java.time.LocalDate.now());
    System.out.printf("%1$ty_%1$tm_%1$td_%1$tH_%1$tM_%1$tS", java.time.LocalDateTime.now());

    String.format("%0$s", "tmp");
    String.format("Dude's Birthday: %1$tm %<te,%<tY", c);
    String.format("Dude's Birthday: %1$tm %1$te,%1$tY", c);
    String.format("log/protocol_%tY_%<tm_%<td_%<tH_%<tM_%<tS.zip", new java.util.Date());

    // String.formatted ================================================================================================
    "The value of my integer is %d".formatted("Hello World");
    "First {0} and then {1}".formatted("foo", "bar");
    "{1}".formatted("foo", "bar");
    "Duke's Birthday year is %tX".formatted(12l);
    "Display %3$d and then %d".formatted(1, 2, 3);
    "Display %2$d and then %2$d".formatted(1, 2);
    "Too many arguments %d and %d".formatted(1, 2, 3);
    "Not enough arguments %d and %d".formatted(1);
    "%1$d %2$d %9$-3.3s".formatted(1, 2, "hello");
    "%12$s".formatted(1, 2, "hello");
    "First Line\n %d".formatted(1);
    "First Line".formatted();


    // Print Writer / Stream / Formatter ===============================================================================
    PrintWriter pr = new PrintWriter("file");
    PrintStream ps = new PrintStream("file");
    Formatter formatter = new Formatter();

    pr.format("The value of my integer is %d", "Hello World");
    pr.printf("The value of my integer is %d", "Hello World");
    ps.format("The value of my integer is %d", "Hello World");
    ps.printf(loc, "The value of my integer is %d", "Hello World");
    formatter.format("The value of my integer is %d", "Hello World");
    pr.format("%s:\tintCompact %d\tintVal %d\tscale %d\tprecision %d%n","", 1, 1, 1, 1);
    pr.format("%s:\tintCompact %n%n%n%d\tintVal %d\tscale %d\tprecision %d%n","", 1, 1, 1, 1);
    pr.format("%TH", 1l);
    pr.format("%d", new Long(12));
    pr.format("%d", new java.math.BigInteger("12"));

    pr.format("string without arguments");
    pr.format(loc, "string without arguments");
    pr.printf("string without arguments");
    pr.printf(loc, "string without arguments");
    ps.format("string without arguments");
    ps.format(loc, "string without arguments");
    ps.printf("string without arguments");
    ps.printf(loc, "string without arguments");
    formatter.format("string without arguments");
    formatter.format(loc, "string without arguments");

    pr.format("value is " + value);
    pr.format(loc, "value is " + value);
    pr.printf("value is " + value);
    pr.printf(loc, "value is " + value);
    ps.format("value is " + value);
    ps.format(loc, "value is " + value);
    ps.printf("value is " + value);
    ps.printf(loc, "value is " + value);
    formatter.format("value is " + value);
    formatter.format(loc, "value is " + value);

    pr.format("value is "+"asd");
    String.format("value is %d", value);

    pr.format("value is "
      +"asd");
    pr.format("value is "+
      value);
    pr.format("value " + " is "+ value + ".");
    String.format(
      "value is " + " %d " +
      ".", value);
    String.format(
      "line1 %s " +
      "line2", "myValue");

    // MessageFormat ===================================================================================================
    MessageFormat messageFormat = new MessageFormat("{0}");
    messageFormat.format(new Object(), new StringBuffer(), new FieldPosition(0));
    messageFormat.format(new Object());
    messageFormat.format("");

    MessageFormat.format("{0,number,$'#',##}", value);
    MessageFormat.format("Result ''{0}''.", 14);
    MessageFormat.format("Result '{0}'", 14);
    MessageFormat.format("Result ' {0}", 14);
    MessageFormat.format("Result {{{0}}.", 14);
    MessageFormat.format("Result {0}!", myObject.toString());
    MessageFormat.format("Result {0}!", myObject.hashCode());
    MessageFormat.format("Result yeah!", 14);
    MessageFormat.format("Result {1}!", 14);
    MessageFormat.format("Result {0} and {1}!", 14);
    MessageFormat.format("Result {0} and {0}!", 14, 42);
    MessageFormat.format("Result {0, number, integer} and {1, number, integer}!", 14, 42);
    MessageFormat.format("Result {0} and {1}!", 14, 42, 128);
    MessageFormat.format("{0,number,#.#}{1}", new Object[] {0.07, "$"});
    MessageFormat.format("{0,number,#.#}{1}", new Object[] {0.07});
    MessageFormat.format("{0,number,#.#}{1}", objs);
    MessageFormat.format("{0,number,#.#}{1}", new Object[42]);
    MessageFormat.format("value=\"'{'{0}'}'{1}\"", new Object[] {"value 1", "value 2"});
    MessageFormat.format("value=\"{0}'{'{1}'}'\"", new Object[] {"value 1", "value 2"});
    MessageFormat.format("Result {0}", new Exception());
    MessageFormat.format("Result {0}", 1,  new Exception());
    MessageFormat.format("Result {0}", new Exception().toString());
    MessageFormat.format("Result {0} {1}", 1,  new Exception());
    MessageFormat.format("Result {0} {1}", new Exception(), 1);
    MessageFormat.format("Result {0} {1}", 1, 2,  new Exception());
    MessageFormat.format("Result {0} {1}", new Exception());

    // LOGGERS =========================================================================================================
    // java.util.logging.Logger ========================================================================================
    java.util.logging.Logger logger = java.util.logging.Logger.getLogger("");
    logger.log(java.util.logging.Level.SEVERE, "{0,number,$'#',##}", value);
    logger.log(java.util.logging.Level.SEVERE, "Result ''{0}''.", 14);
    logger.log(java.util.logging.Level.SEVERE, "Result '{0}'", 14);
    logger.log(java.util.logging.Level.SEVERE, "Result ' {0}", 14);
    logger.log(java.util.logging.Level.SEVERE, "Result {0}!", myObject.toString());
    logger.log(java.util.logging.Level.SEVERE, "Result {0}!", myObject.hashCode());
    logger.log(java.util.logging.Level.SEVERE, "Result yeah!", 14);
    logger.log(java.util.logging.Level.SEVERE, "Result yeah!", new Exception());
    logger.log(java.util.logging.Level.SEVERE, "message", new Object[] {new Exception()});
    logger.log(java.util.logging.Level.SEVERE, "message {0}", new Object[] {new Exception()});
    logger.log(java.util.logging.Level.SEVERE, "message {0}", new Object[] {1, new Exception()});
    logger.log(java.util.logging.Level.SEVERE, "message {0} {1}", new Object[] {1, new Exception()});
    logger.log(java.util.logging.Level.SEVERE, "message {0} {1}", new Object[] {1, 2, new Exception()});
    logger.log(java.util.logging.Level.SEVERE, "message {0} {1}", new Object[] {new Exception()});
    logger.log(java.util.logging.Level.SEVERE, "Result {0}", new Exception());
    logger.log(java.util.logging.Level.SEVERE, "Result {0}");
    logger.log(java.util.logging.Level.SEVERE, "Result {1}");
    logger.log(java.util.logging.Level.SEVERE, "Result {1}", new Integer[]{14});
    logger.log(java.util.logging.Level.SEVERE, "Result {0} and {1}!", 14);
    logger.log(java.util.logging.Level.SEVERE, "Result {0} and {1}!", new Integer[]{14, 18});
    logger.log(java.util.logging.Level.SEVERE, "Result {0} and {1}!", new Integer[]{14, 18, 12});
    logger.log(java.util.logging.Level.SEVERE, "{0,number,#.#}{1}", new Object[] {0.07, "$"});
    logger.log(java.util.logging.Level.SEVERE, "{0,number,#.#}{1}", new Object[] {0.07});

    logger.log(java.util.logging.Level.SEVERE, "{0,number,#.#}{1}", objs);
    logger.log(java.util.logging.Level.SEVERE, "{0,number,#.#}{1}", new Object[42]);
    logger.log(java.util.logging.Level.SEVERE, "value=\"'{'{0}'}'{1}\"", new Object[] {"value 1", "value 2"});
    logger.log(java.util.logging.Level.SEVERE, "value=\"{0}'{'{1}'}'\"", new Object[] {"value 1", "value 2"});
    logger.log(java.util.logging.Level.SEVERE, "Result {0}!", new Object[] {myObject.toString()});
    logger.log(java.util.logging.Level.SEVERE, "Result {0}!", new String[] {myObject.toString()});
    logger.log(java.util.logging.Level.SEVERE, "Result {0} {1}!", new Object[] {myObject.toString(), myObject});

    logger.log(java.util.logging.Level.SEVERE, "message " + value);
    logger.log(java.util.logging.Level.SEVERE, "message " + value, new Exception());
    logger.log(java.util.logging.Level.SEVERE, new Exception(), () -> "Result " + value);
    logger.log(java.util.logging.Level.SEVERE, "message {0} " + value, value);

    java.util.logging.Logger logger2 = java.util.logging.Logger.getLogger("som.foo", "som.foo.resources.i18n.LogMessages");
    logger2.log(java.util.logging.Level.WARNING, "som.foo.errorcode", 404);
    getLog().log(java.util.logging.Level.WARNING, "som.foo.errorcode", 404);

    java.util.logging.Logger logger3 = java.util.logging.Logger.getLogger("");
    logger3.log(java.util.logging.Level.WARNING, "som.foo.errorcode", 404);

    java.util.logging.Logger logger4 = getLog();
    logger4.log(java.util.logging.Level.WARNING, "som.foo.errorcode", 404);
    this.loggerField.log(java.util.logging.Level.WARNING, "som.foo.errorcode", 404);
    String param1 = "p1";
    String param2 = "p2";
    String param3 = "p3";
    java.util.logging.Level level = java.util.logging.Level.WARNING;
    logger4.log(level, () -> "message 01 " + param1);
    logger4.log(level, new Exception(), () -> "message 02 " + param1);
    logger4.log(level, "message ");
    logger4.log(level, "message ", new Exception());
    logger4.log(level, "message {0}", param1);
    logger4.log(level, "message {1}", param1);
    logger4.log(level, "message {0}", new Exception());
    logger4.log(level, "message {0}", new Object[] {param1});
    logger4.log(level, "message {1}", new Object[] {param1});
    logger4.log(level, "message {0}", new Object[] {param1, new Exception()});
    logger4.log(level, "message {0} {1}", new Object[] {param1, param2});
    logger4.log(level, "message {0} {1}", new Object[] {param1, param2, param3});
    logger4.log(level, "message " + param1);
    logger4.log(level, "message " + "...");
    logger4.log(level, "message " + param1, new Exception());

    logger4.log(level, "Can't load library \"{0}\"!", "foo");
    logger4.log(level, "Can''t load library \"{0}\"!", "foo");
    logger4.log(level, "Can't load library \"\"!", new Throwable());
    logger4.log(level, "Can't load library \"\"!");

    // slf4jLog ========================================================================================================
    // slf4jLog is a facade, various logging frameworks can be used under it. It implies that we will only report issues when
    // there are obvious mistakes, not when it depends on the underlying framework (even if it works correctly with the common one).
    org.slf4j.Logger slf4jLog = org.slf4j.LoggerFactory.getLogger("");
    org.slf4j.Marker marker = org.slf4j.MarkerFactory.getMarker("");

    slf4jLog.debug(marker, "message {}");
    slf4jLog.debug(marker, "message ", 1);
    slf4jLog.debug(marker, "message {}", 1);
    slf4jLog.debug(marker, "message {} - {}", 1, 2);
    slf4jLog.debug(marker, "message {}", 1, 2);
    slf4jLog.debug(marker, "message {} {} {}", 1, 2, 3);
    slf4jLog.debug(marker, "message {} {}", 1, 2, 3);
    slf4jLog.debug(marker, "message {} {}", new Object[]{1, 2, 3});
    slf4jLog.debug(marker, "message {} {} {}", new Object[]{1, 2, 3});
    slf4jLog.debug(marker, "message {} {} {}", new Object[]{1, 2});
    slf4jLog.debug(marker, "message ", new Exception());
    slf4jLog.debug(marker, "message {}", new Exception());
    slf4jLog.debug(marker, "message {}", new Exception().toString());

    slf4jLog.debug("message {}");
    slf4jLog.debug("message ", 1);
    slf4jLog.debug("message {}", 1);
    slf4jLog.debug("message {} - {}", 1, 2);
    slf4jLog.debug("message {}", 1, 2);
    slf4jLog.debug("message {} {} {}", 1, 2, 3);
    slf4jLog.debug("message {} {}", 1, 2, 3);
    slf4jLog.debug("message {} {}", new Object[]{1, 2, 3});
    slf4jLog.debug("message {} {} {}", new Object[]{1, 2, 3});
    slf4jLog.debug("message ", new Exception());
    slf4jLog.debug("message {}", new Exception());
    slf4jLog.debug("message {}", new Exception().toString());

    slf4jLog.error("message {}");
    slf4jLog.error("message {}", new Exception());
    slf4jLog.error("message {}", new Exception().toString());
    slf4jLog.error("message {}", 1, new Exception());
    slf4jLog.error("message ", 1);
    slf4jLog.error("message {}", 1);
    slf4jLog.error("message {}", 1, 2);
    slf4jLog.error("message ", new Exception());
    slf4jLog.error("message {} {}", 1);
    slf4jLog.error("message {} {}", 1, new Exception());
    slf4jLog.error("message {} {}", 1, new Exception().toString());
    slf4jLog.error("message {} {}", 1, 2, 3);
    slf4jLog.error("message {} {}", 1, 2, new Exception().toString());
    slf4jLog.error("message {} {}", 1, new Exception());
    slf4jLog.error("message {} {}", 1, 2, new Exception());
    slf4jLog.error("message {} {} {}", 1, new Exception());
    slf4jLog.error("message {} {} {}", 1, 2, new Exception());
    slf4jLog.error("message {} {} {}", 1, 2, 3, new Exception());
    slf4jLog.error("message {} {} {}", 1, 2, new Exception(), 3);
    slf4jLog.error("message {} {} {}", 1, 2, 3, 4, new Exception());

    slf4jLog.info("message {}", new Object[] {new Exception()});
    slf4jLog.info("message {}", new Object[] {1, new Exception()});
    slf4jLog.info("message {}", new Object[] {new Exception(), 1});
    slf4jLog.info("message {} {}", new Object[] {1, new Exception()});
    slf4jLog.info("message {} {}", new Object[] {1, 2, new Exception()});
    slf4jLog.info("message {} {}", new Object[] {1, 2, 3, new Exception()});

    try {
    } catch (Exception e) {
      org.slf4j.LoggerFactory.getLogger(PrintfMisuseCheckSample.class).error("there is an error", e);
    }

    slf4jLog.info("message {} - {}", 1, 2);
    slf4jLog.info("message {}", 1, 2);
    slf4jLog.info("message {} {} {}", 1, 2, 3);
    slf4jLog.info("message ", new Exception());
    slf4jLog.info("message {}", new Exception());

    slf4jLog.trace("message {} {}", 1, 2, 3);
    slf4jLog.trace("message {} {}", new Object[]{1, 2, 3});
    slf4jLog.trace("message {} {} {}", new Object[]{1, 2, 3});
    slf4jLog.trace("message ", new Exception());
    slf4jLog.trace("message {}", new Exception());

    slf4jLog.warn("message {}");
    slf4jLog.warn("message ", 1);
    slf4jLog.warn("message {}", 1);
    slf4jLog.warn("message");
    slf4jLog.warn("message ", new Exception());
    slf4jLog.warn("message {}", new Exception());

    slf4jLog.error("message: " + value);
    slf4jLog.error("message: {}" + value, value);
    slf4jLog.error("message:" + value, new Exception());
    // the last argument will be treated as a Throwable
    slf4jLog.error("message: {}", value, new Exception());

    // log4j ===========================================================================================================
    org.apache.logging.log4j.Logger log4j = org.apache.logging.log4j.LogManager.getLogger();
    org.apache.logging.log4j.Logger formatterLogger = LogManager.getFormatterLogger();

    log4j.log(org.apache.logging.log4j.Level.DEBUG, "message");
    log4j.log(org.apache.logging.log4j.Level.DEBUG, "message", 1);
    log4j.log(org.apache.logging.log4j.Level.DEBUG, "message {}");
    log4j.log(org.apache.logging.log4j.Level.DEBUG, "message {}", new Exception());
    log4j.log(org.apache.logging.log4j.Level.DEBUG, "message {}", 1);
    log4j.log(org.apache.logging.log4j.Level.DEBUG, "message {} {}", 1);
    log4j.log(org.apache.logging.log4j.Level.DEBUG, "message {}", 1, "hello");
    formatterLogger.log(org.apache.logging.log4j.Level.DEBUG, "message %d", 1);
    formatterLogger.log(org.apache.logging.log4j.Level.DEBUG, "message %d", 1, "hello");

    log4j.debug("message");
    log4j.debug("message", 1);
    log4j.error("message", 1);
    log4j.fatal("message", 1);
    log4j.info("message", 1);
    log4j.trace("message", 1);
    log4j.warn("message", 1);
    log4j.warn("message {}", 1, 2);
    log4j.fatal("message {} {}", 1);
    log4j.info("message {} {}", 1);
    log4j.trace("message {} {}", 1);
    log4j.warn("message {} {}", 1);
    log4j.warn("message {} {} {}", 1, 2);

    log4j.debug("value is " + value);

    log4j.debug(() -> "hello");
    log4j.debug("message {}", 1);
    log4j.debug("message %s", 1); // false-negative, the rule assumes it's a "FormatterLogger"
    log4j.debug("message {}", () -> 1);
    formatterLogger.debug("message %s message %d", "hello", 42);
    formatterLogger.debug("message %s message", "hello", 42);
    formatterLogger.debug("message %s {} message", "hello", 42);
    formatterLogger.debug("message %s {} %s message", "hello", 42);
    formatterLogger.printf(org.apache.logging.log4j.Level.DEBUG, "message %s {} %s message", "hello", 42);
    formatterLogger.debug("message %s {} {} message", "hello", 42); // false-negative, the rule doesn't know it's a "FormatterLogger"
    formatterLogger.printf(org.apache.logging.log4j.Level.DEBUG, "message %s {} {} message", "hello", 42);

    log4j.printf(org.apache.logging.log4j.Level.DEBUG, "message");
    log4j.printf(org.apache.logging.log4j.Level.DEBUG, "message %s %d", "hello", 42);
    log4j.printf(org.apache.logging.log4j.Level.DEBUG, "message %s", "hello", 42);
    formatterLogger.printf(org.apache.logging.log4j.Level.DEBUG, "message %s", "hello", 42);

    log4j.error("message {}");
    log4j.error("message {}", new Exception());
    log4j.error("message ", 1);
    log4j.error("message {}", 1);
    log4j.error("message {}", 1, 2);
    log4j.error("message ", new Exception());
    log4j.error("message {}", new Exception());
    log4j.error("message {}", new Exception().toString());
    log4j.error("message {} {}", 1);
    log4j.error("message {} {}", 1, new Exception());
    log4j.error("message {} {}", 1, new Exception().toString());
    log4j.error("message {} {}", 1, 2, 3);
    log4j.error("message {} {}", 1, 2, new Exception().toString());
    log4j.error("message {} {}", 1, 2, new Exception());
    log4j.error("message {} {} {}", 1, 2, new Exception());
    log4j.error("message {} {} {}", 1, 2, 3, new Exception());
    log4j.error("message ", () -> 1);
    log4j.error("message {}", () -> 1);
    log4j.error("message {} {}", () -> 1);
    log4j.error(() -> "message " + param1);
    log4j.error(() -> "message " + param1, new Exception());

    log4j.error("message {}", new Object[] {new Exception()});
    log4j.error("message {}", new Object[] {1, new Exception()});
    log4j.error("message {}", new Object[] {new Exception(), 1});
    log4j.error("message {} {}", new Object[] {1, new Exception()});
    log4j.error("message {} {}", new Object[] {1, 2, new Exception()});
    log4j.error("message {} {}", new Object[] {1, 2, 3, new Exception()});

    log4j.debug(() -> "hello");
    log4j.debug("message {}", 1);
    log4j.debug("message {}", () -> 1);
    log4j.debug("message %s message %d", "hello", "world");
    log4j.debug("message %s message %d %s", "hello", 42);

    log4j.printf(org.apache.logging.log4j.Level.DEBUG, "message %s %d", "hello", 42);

    log4j.error("message: " + value);
    log4j.error("message: {}" + value, value);
    log4j.error("message:" + value, new Exception());
    log4j.error("message: {}", value, new Exception());
  }

  private java.util.logging.Logger getLog() {
    return null;
  }
}

class sonarjava3044 {
  void foo(org.slf4j.Logger log, org.slf4j.Marker marker) {
    log.warn(marker, "message");
    log.error(marker, "message");
    log.info(marker, "message");
    log.debug(marker, "message");
    log.debug("message");
  }
}

class SonarJava5098 {
  void foo() {
    String.format("\\newpage %n");
    String.format("\\\newpage %n");
    String.format("\newpage %n");
    String.format("aaa\\naaa\\\\naaa\\\\\na%naaa\\\\\\n");
    String.format("aaa\\naaa\\\\naaa\\\\na%naaa\\\\\\n");
  }
}
