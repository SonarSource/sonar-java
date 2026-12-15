import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

class CapturedGenericCall {
  static class Token<T> {
    static Token<?> get(Class<?> type) {
      return new Token<>();
    }
  }

  static class Factory {
    <T> Supplier<T> get(Token<T> token) {
      return () -> null;
    }
  }

  CapturedGenericCall(String value) {}

  void wildcardArgument(Factory factory, Class<?> type) {
    var supplier = factory.get(Token.get(type));
    Runnable run = () -> supplier.get();
  }

  List<CapturedGenericCall> constructorReference() {
    return Stream.of("a", "b").map(CapturedGenericCall::new).collect(Collectors.toList());
  }
}
