package checks;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

class MoreThanOneLoggerCheckSample {

  private static final Logger LOG = LoggerFactory.getLogger(MoreThanOneLoggerCheckSample.class);

  private static final Logger LOGGER = LoggerFactory.getLogger(MoreThanOneLoggerCheckSample.class);


  void log() {
    LOG.info("one");
    LOGGER.info("two");
  }
}

class SingleLogger {

  private static final Logger LOG = LoggerFactory.getLogger(SingleLogger.class);

  void log() {
    LOG.info("one");
  }
}

class NoLogger {

  private static final String NAME = "no logger here";

  private final Object delegate = new Object();
}

class ThreeLoggers {

  private static final Logger FIRST = LoggerFactory.getLogger(ThreeLoggers.class);

  private static final Logger SECOND = LoggerFactory.getLogger(ThreeLoggers.class);

  private static final Logger THIRD = LoggerFactory.getLogger(ThreeLoggers.class);


}

class MixedFacades {

  private static final Logger SLF4J = LoggerFactory.getLogger(MixedFacades.class);

  private static final org.apache.logging.log4j.Logger LOG4J2 = LogManager.getLogger(MixedFacades.class);

}

class JulLoggers {

  private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger("first");

  private static final java.util.logging.Logger OTHER = java.util.logging.Logger.getLogger("first");

}

class CommonsLoggingLoggers {

  private static final Log LOG = LogFactory.getLog(CommonsLoggingLoggers.class);

  private static final Log OTHER = LogFactory.getLog(CommonsLoggingLoggers.class);

}

class NonStaticNextToStatic {

  private static final Logger LOG = LoggerFactory.getLogger(NonStaticNextToStatic.class);

  private final Logger instanceLogger = LoggerFactory.getLogger(NonStaticNextToStatic.class);

}

class LoggerWithMarker {

  private static final Logger LOG = LoggerFactory.getLogger(LoggerWithMarker.class);
  private static final Marker AUDIT = MarkerFactory.getMarker("AUDIT");

  void log() {
    LOG.info(AUDIT, "audited");
  }
}

class OuterWithNestedClasses {

  private static final Logger LOG = LoggerFactory.getLogger(OuterWithNestedClasses.class);

  static class Nested {
    private static final Logger NESTED_LOG = LoggerFactory.getLogger(Nested.class);
  }

  class Inner {
    private final Logger innerLog = LoggerFactory.getLogger(Inner.class);
  }
}

class NestedClassWithTwoLoggers {

  private static final Logger LOG = LoggerFactory.getLogger(NestedClassWithTwoLoggers.class);

  static class Nested {
    private static final Logger FIRST = LoggerFactory.getLogger(Nested.class);

    private static final Logger SECOND = LoggerFactory.getLogger(Nested.class);

  }
}

class AnonymousClassLogger {

  private static final Logger LOG = LoggerFactory.getLogger(AnonymousClassLogger.class);

  Runnable task() {
    return new Runnable() {
      private final Logger anonymousLog = LoggerFactory.getLogger(Runnable.class);

      @Override
      public void run() {
        anonymousLog.info("run");
      }
    };
  }
}

class LocalLoggerVariables {

  private static final Logger LOG = LoggerFactory.getLogger(LocalLoggerVariables.class);

  void log() {
    Logger local = LoggerFactory.getLogger(Object.class);
    Logger otherLocal = LoggerFactory.getLogger(String.class);
    local.info("one");
    otherLocal.info("two");
    LOG.info("three");
  }
}

enum EnumWithTwoLoggers {
  INSTANCE;

  private static final Logger LOG = LoggerFactory.getLogger(EnumWithTwoLoggers.class);

  private static final Logger OTHER = LoggerFactory.getLogger(EnumWithTwoLoggers.class);

}

record RecordWithTwoLoggers(String name) {

  private static final Logger LOG = LoggerFactory.getLogger(RecordWithTwoLoggers.class);

  private static final Logger OTHER = LoggerFactory.getLogger(RecordWithTwoLoggers.class);

}

interface InterfaceWithTwoLoggers {

  Logger LOG = LoggerFactory.getLogger(InterfaceWithTwoLoggers.class);

  Logger OTHER = LoggerFactory.getLogger(InterfaceWithTwoLoggers.class);

}

class ConfigurableLoggerProperty {

  private static final Logger LOG = LoggerFactory.getLogger(ConfigurableLoggerProperty.class);

  private Logger contextLogger;


  Logger getContextLogger() {
    return contextLogger;
  }

  void setContextLogger(Logger logger) {
    contextLogger = logger;
  }

  void start() {
    if (contextLogger == null) {
      contextLogger = LoggerFactory.getLogger(ConfigurableLoggerProperty.class.getName() + ".context");
    }
    LOG.info("started");
  }
}

class DerivedChildLogger {

  private static final Logger LOG = LoggerFactory.getLogger(DerivedChildLogger.class);
  private static final Logger LOG_CONFIG = LoggerFactory.getLogger(LOG.getName() + ".config");

  void log() {
    LOG.info("one");
    LOG_CONFIG.debug("configuration detail");
  }
}

class AliasedLogger {

  private static final Logger LOG = LoggerFactory.getLogger(AliasedLogger.class);

  private static final Logger OTHER = LOG;

}

class SameCategoryLogger {

  private static final Logger LOG = LoggerFactory.getLogger(SameCategoryLogger.class);

  private static final Logger OTHER = LoggerFactory.getLogger(LOG.getName());

}

class FinalLoggersAssignedInStaticBlock {

  private static final Logger FIRST;

  private static final Logger SECOND;


  static {
    FIRST = LoggerFactory.getLogger(FinalLoggersAssignedInStaticBlock.class);
    SECOND = LoggerFactory.getLogger("other");
  }
}

@interface AnnotationTypeWithTwoLoggers {

  Logger LOG = LoggerFactory.getLogger(AnnotationTypeWithTwoLoggers.class);

  Logger OTHER = LoggerFactory.getLogger(AnnotationTypeWithTwoLoggers.class);

}

class MultipleLoggerFieldsInOneDeclaration {

  private static final Logger FIRST = LoggerFactory.getLogger(MultipleLoggerFieldsInOneDeclaration.class), SECOND = LoggerFactory.getLogger(MultipleLoggerFieldsInOneDeclaration.class);

}
