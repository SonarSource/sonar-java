public class ArgumentCasts {
  interface Definition {
    String name();
  }

  interface RoutineDefinition extends Definition {
    String overload();
  }

  int compare(Definition o1, Definition o2) {
    if (o1 instanceof RoutineDefinition r1 && o2 instanceof RoutineDefinition r2) {
      return compare0(r1, r2);
    }
    return compare0(o1, o2);
  }

  private int compare0(Definition o1, Definition o2) {
    return o1.name().compareTo(o2.name());
  }

  private int compare0(RoutineDefinition r1, RoutineDefinition r2) {
    int result = compare0((Definition) r1, (Definition) r2);
    return result != 0 ? result : r1.overload().compareTo(r2.overload());
  }

  int single(RoutineDefinition r1, Definition o2) {
    return compare0((Definition) r1, o2);
  }

  void others(int count) {
    pick((long) count, (String) null);
    pick(1, (Object) count);
  }

  private void pick(long size, String label) {
  }

  private void pick(int size, Object label) {
  }
}
