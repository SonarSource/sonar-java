import static java.util.Objects.toString;
import static java.lang.Integer.toString;

class StaticImportOverloads {
  String exact(int number) {
    // The later import takes the primitive exactly, the earlier one only by boxing.
    return toString(number);
  }

  String onlyObject(Object value) {
    // Only the earlier import takes an arbitrary object.
    return toString(value);
  }
}
