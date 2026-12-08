package checks;

class SynchronizedOverrideCheckSample {
  public synchronized void f1(){}

  public void f2(){}
  public synchronized void f3(){}
}

class SynchronizedOverrideCheckSample_B extends SynchronizedOverrideCheckSample {
  @Override
  public void f1(){}


  @Override
  public void f2(){}

  public void f3(){}
}

class SynchronizedOverrideCheckSample_C extends SynchronizedOverrideCheckSample_B {
  @Override
  public void f1(){}
}

class SynchronizedOverrideCheckSample_D extends java.lang.Throwable {
  @Override
  public Throwable getCause() { return null; }
}

