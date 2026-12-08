package checks.naming;

class BooleanMethodNameCheckSample {
  boolean foo() { return true; }
  boolean getFoo() { return true; }
  boolean isFoo() { return true; }
  boolean hasFoo() { return true; }

  boolean getBooleanBecauseIWantTo() { return true; }

  int bar() { return 0; }
}

class BooleanMethodNameCheckSampleB extends BooleanMethodNameCheckSample implements BooleanMethodNameCheckSampleI {
  @Override
  boolean foo() { return false; }
  public boolean getOk() { return false; }
}

interface BooleanMethodNameCheckSampleI {
  boolean getOk();
}
