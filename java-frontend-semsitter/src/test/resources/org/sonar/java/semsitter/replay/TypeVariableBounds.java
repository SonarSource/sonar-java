import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

public class TypeVariableBounds {
  abstract static class Node {
    @Override
    public boolean equals(Object o) {
      return this == o;
    }

    @Override
    public int hashCode() {
      return System.identityHashCode(this);
    }
  }

  static class Element extends Node {}

  static void collect(List<Element> roots, List<Element> elements) {
    HashSet<Element> seen = new HashSet<>();
    for (Element root : roots) {
      Stream.of(root)
        .filter(seen::add)
        .forEach(elements::add);
    }
  }

  static <E extends Element> int indexInList(Element search, List<E> elements) {
    for (int i = 0; i < elements.size(); i++) {
      if (elements.get(i) == search) {
        return i;
      }
    }
    return -1;
  }

  static <T extends Node> Stream<T> stream(Element root, Stream<T> candidates, boolean web) {
    if (web) {
      candidates = candidates.filter(node -> node != root);
    }
    return candidates;
  }
}
