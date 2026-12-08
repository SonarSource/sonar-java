package checks;

class CallToDeprecatedCodeFlaggedForRemovalCheckSample {

  @Deprecated
  String a;

  @Deprecated(forRemoval = true)
  String b;

  @Deprecated(forRemoval = true)
  void foo() {}

  @Deprecated(forRemoval = false)
  void bar() {}

  @Deprecated
  void qix() {}

  void test() {
    foo();
    bar();
    qix();

    new DeprecatedForRemoval();
    new DeprecatedDefault();

    String s =  a
      + b;
  }

  @Deprecated(forRemoval = true)
  static class DeprecatedForRemoval { }

  @Deprecated
  static class DeprecatedDefault { }

  static class Extending extends CallToDeprecatedCodeFlaggedForRemovalCheckSample {
    @Override
    void foo() {}

    @Override
    void bar() {}
  }

  interface WithDeprecatedMethod {
    @Deprecated(forRemoval = true)
    void interfaceMethod();

    @Deprecated(forRemoval = true)
    default void interfaceDefault() {}
  }

  static abstract class WithAbstractMethod {
    @Deprecated(forRemoval = true)
    public abstract void forOverriding();

    @Deprecated(forRemoval = true)
    public void bad() {}

    public void good() {}
  }

  class Implementing extends WithAbstractMethod implements WithDeprecatedMethod {
    // Abstract, so overriding is unavoidable.
    @Override
    public void interfaceMethod() {}

    @Override
    public void interfaceDefault() {}

    // Abstract, so overriding is unavoidable.
    @Override
    public void forOverriding() {}

    @Override
    public void bad() {}

    @Override
    public void good() {}
  }
}
