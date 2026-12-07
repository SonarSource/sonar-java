import java.util.ArrayList;

class CastShapes {
  abstract static class Adapter<T> {}

  abstract static class Base<T, A> extends Adapter<T> {}

  static final class Record<T> extends Base<T, Object[]> {
    Record(Class<? super T> raw) {}
  }

  <T> Adapter<T> diamondOperand(Class<? super T> raw) {
    return (Adapter<T>) new Record<>(raw);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  <T> Adapter<T> rawOperand(Class<? super T> raw) {
    return (Adapter<T>) new Record(raw);
  }

  static class Node implements Cloneable {
    @Override
    public Node clone() {
      return new Node();
    }
  }

  static class Nodes<T extends Node> extends ArrayList<T> {
    @SuppressWarnings("unchecked")
    Nodes<T> copy() {
      Nodes<T> result = new Nodes<>();
      for (T node : this) {
        result.add((T) node.clone());
      }
      return result;
    }
  }
}
