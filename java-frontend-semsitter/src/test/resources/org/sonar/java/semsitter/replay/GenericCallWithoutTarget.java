import java.util.Collections;
import java.util.List;

class GenericCallWithoutTarget {

  interface Holder<T> {
  }

  static <T> Holder<T> holder(int index) {
    return null;
  }

  static <T> List<T> empty() {
    return null;
  }

  void casts() {
    Object a = (Holder) holder(0);
    Object b = (List) empty();
    Object c = (List) Collections.emptyList();
    Object d = (List) Collections.<String>emptyList();
  }
}
