package checks;

import java.io.IOException;
import java.io.ObjectStreamException;
import java.io.Serializable;
import java.util.Map;
import java.util.HashMap;

class Utilities {
  private static String magicWord = "magic";
  private static String string = magicWord; // coverage
  private String otherWord = "other";

  public Utilities() {
  }

  private void registerPrimitives(final boolean type) {
    register(Boolean.TYPE, new Toto());
  }

  private Unknown unknown() {
    return new Unknown("", "");
  }
  
}

class UtilitiesExtension extends Utilities {
  public UtilitiesExtension() {
  }
  private void method() {
    publicMethod();
  }
}

class SerializableExclusions implements Serializable {
  private Object writeReplace() throws ObjectStreamException { }
}

class LifecycleAnnotations {
  private static int counter = 0;

  @javax.annotation.PostConstruct
  private void initPostConstruct() {
    System.out.println("PostConstruct");
  }

  @jakarta.annotation.PreDestroy
  private void cleanupPreDestroy() {
    System.out.println("PreDestroy");
  }

  @javax.ejb.PostActivate
  private void activatePostActivate() {
    System.out.println("PostActivate");
  }

  @jakarta.ejb.PrePassivate
  private void passivatePrePassivate() {
    System.out.println("PrePassivate");
  }

  @io.quarkus.runtime.Startup
  private void startupMethod() {
    System.out.println("Startup");
  }

  private void regularMethod() {
    counter++;
  }
}
