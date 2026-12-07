package replay;

import java.util.function.Supplier;

class NamedPackageOverload {
  static class Token<T> {
    static Token<?> get(java.lang.reflect.Type type) {
      return new Token<>();
    }

    static <U> Token<U> get(Class<U> type) {
      return new Token<>();
    }
  }

  static class Factory {
    <T> Supplier<T> get(Token<T> token) {
      return () -> null;
    }
  }

  void lambdas(Factory factory, Class<?> type) {
    var supplier = factory.get(Token.get(type));
    Runnable run = () -> supplier.get();
  }
}
