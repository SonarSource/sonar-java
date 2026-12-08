package checks;

class RawTypeCheckSample {
  class KnownParent {
    public void method(Comparable arg1, String arg2) {}
  }

  class ChildWithKnownHierarchy extends KnownParent {
    @Override
    public int compare(Comparable first, Comparable second) {
      checkNotNull(first);
      if (first == second) {
        return 0;
      }

      return second.compareTo(first);
    }

    public void checkNotNull(Comparable left) {

    }

    public void method(Comparable arg1, Unknown arg2) {
    }
  }

  class ChildWithUnknownHierarchy extends UnkownParent {
    public void checkNotNull(Comparable left) {
    }
    private void privateCheckNotNull(Comparable left) {
    }
    public static void staticCheckNotNull(Comparable left) {
    }
  }
}
