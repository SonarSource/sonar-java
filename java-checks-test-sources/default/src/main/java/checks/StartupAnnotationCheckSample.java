package checks;

import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

@ApplicationScoped
public class StartupAnnotationCheckSample {

  @Startup

  static void staticMethod() {

  }

  @Startup

  void withParameters(String config) {

  }

  @Startup

  @Produces
  String producer() {

    return "config";
  }

  @Startup

  static void staticWithParams(String arg) {

  }

  @Startup

  @Produces
  static String staticProducer() {

    return "value";
  }

  @Startup

  @Produces
  Integer producerWithParams(String input) {

    return 42;
  }

  @Startup

  @Produces
  static Double allViolations(String arg1, int arg2) {

    return 3.14;
  }

  @Startup
  void initialize() {
  }

  @Inject
  DatabaseService db;

  @Startup
  void onStart() {
    db.connect();
  }

  static void staticHelper() {
  }

  void setupWithParams(String config, int port) {
  }

  @Produces
  String createConfig() {
    return "config";
  }

  @Startup
  private void privateInit() {
  }

  static class DatabaseService {
    void connect() {
    }
  }
}
