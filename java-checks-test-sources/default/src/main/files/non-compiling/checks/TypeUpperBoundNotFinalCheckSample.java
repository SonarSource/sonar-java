package checks;


public class TypeUpperBoundNotFinalCheckSample {
  public static class FinalBound<T extends FinalClass> { }

  public static class UnknownBound<T extends Unknown> { }

  public static class OverridingClass extends Unknown {
    @Override
    public Set<String> overriddenWithArgument(Collection<? extends FinalClass> v) {
      return new HashSet<>();
    };
    public <T extends FinalClass> Set<T> overriddenWithTypeParam() {return new HashSet<>();}
  }

  final static class FinalClass<T> { }
}
