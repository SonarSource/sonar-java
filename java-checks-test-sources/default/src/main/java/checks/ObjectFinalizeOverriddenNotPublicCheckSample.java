package checks;

class ObjectFinalizeOverriddenNotPublicCheckSample_Noncompliant {
  @Override
  public void finalize() throws Throwable {

  }
}

class ObjectFinalizeOverriddenNotPublicCheckSample_Compliant_1 {

  @Override
  protected void finalize() throws Throwable {
  }

  public void foo() {
  }

}

abstract class ClassWithFinalize {
  public abstract void finalize(String arg) throws Throwable;
}

class ObjectFinalizeOverriddenNotPublicCheckSample_Extends_ClassWithFinalize extends ClassWithFinalize {

  @Override
  public void finalize(String arg) throws Throwable {
  }

  @Override
  public void finalize() throws Throwable {
  }

}
