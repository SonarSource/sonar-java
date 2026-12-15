import java.net.URL;
import java.util.Locale;

class DeprecatedSinceLaterRelease {
  URL url() throws Exception {
    return new URL("http://localhost");
  }

  Locale locale(String language) {
    return new Locale(language);
  }

  Integer boxed() {
    return new Integer(1);
  }
}
