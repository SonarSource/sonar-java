import static java.util.Objects.requireNonNull;

class ShadowedStaticImport {
  <T> T requireNonNull(Class<?> type) {
    return null;
  }

  void use(Object value) {
  }

  void m() {
    String direct = requireNonNull(String.class);
    use(requireNonNull(Integer.class));
  }
}
