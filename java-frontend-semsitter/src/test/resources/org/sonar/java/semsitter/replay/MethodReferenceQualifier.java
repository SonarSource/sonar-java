import java.net.MalformedURLException;
import java.net.URL;

interface MethodReferenceQualifier {
  interface Converter<T, E extends Exception> {
    T apply(String value) throws E;
  }

  Converter<URL, MalformedURLException> URL = URL::new;
}
