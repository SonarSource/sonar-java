package scopes;

import static java.util.AbstractMap.SimpleEntry;
import static java.util.Arrays.sort;
import static java.util.Collections.sort;
import static java.util.Map.entry;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Comparator;
import java.util.List;
import scopes.UnusedImportScopes;

class UnusedImportScopes {

  @Target(ElementType.TYPE_PARAMETER)
  @interface Marked {
  }

  interface Holder<@Marked T> {
    T get();
  }

  UnusedImportScopes self() {
    return new UnusedImportScopes();
  }

  void order(List<String> list, Comparator<String> comparator) {
    sort(list, comparator);
  }

  Object pairs() {
    return new SimpleEntry<>(1, 2);
  }

  Object more() {
    return new SimpleImmutableEntry<>(1, 2);
  }
}
