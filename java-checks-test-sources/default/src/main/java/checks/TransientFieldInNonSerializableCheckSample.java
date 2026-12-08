package checks;

import java.io.Serializable;

class TransientFieldInNonSerializableCheckSample {

  class A implements Serializable {
    transient String x;
    String y;
  }

  class B {
    transient String x;

    String y;
    void myMethod() {}
  }

}
