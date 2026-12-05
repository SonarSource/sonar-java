class CastToSuperWildcard<T> {
  final Class<? super T> raw;
  final Class<? extends Number> number;

  CastToSuperWildcard(Object type, Class<Integer> integer) {
    this.raw = (Class<? super T>) fromObject(type);
    this.number = (Class<? extends Number>) integer;
  }

  static Class<?> fromObject(Object o) {
    return o.getClass();
  }
}
