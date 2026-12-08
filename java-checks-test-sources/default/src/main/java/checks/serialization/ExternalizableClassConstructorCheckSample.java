package checks.serialization;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

class S2060_A implements Externalizable {

  public S2060_A(String color, int weight) {}
  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class S2060_B implements Externalizable {
  public S2060_B() {}
  public S2060_B(String color, int weight) {}
  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class S2060_C implements Externalizable {
  void foo() {
    Externalizable e = new Externalizable() {
      @Override public void writeExternal(ObjectOutput out) throws IOException { }
      @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
    };
  }

  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

interface S2060_I extends Externalizable {}

class S2060_D implements S2060_I {
  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class S2060_E implements S2060_I {

  public S2060_E(String color, int weight) {}
  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class S2060_F  {
  public S2060_F(String color, int weight) {}
}

class CtorVisibility_A implements Externalizable {
  public CtorVisibility_A() {}
  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class CtorVisibility_B implements Externalizable {
  protected CtorVisibility_B() {}

  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class CtorVisibility_C implements Externalizable {
  CtorVisibility_C() {}

  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class CtorVisibility_D implements Externalizable {
  private CtorVisibility_D() {}

  @Override public void writeExternal(ObjectOutput out) throws IOException { }
  @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
}

class OuterClass {

  private static class CtorVisibility_E implements Externalizable {
    @Override public void writeExternal(ObjectOutput out) throws IOException { }
    @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
  }

  public static class CtorVisibilita_F implements Externalizable {
    @Override public void writeExternal(ObjectOutput out) throws IOException { }
    @Override public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException { }
  }
}
