package checks.serialization;

import java.io.Serial;
import java.io.Serializable;

class SerialVersionUidCheckSampleA implements Cloneable {}
class SerialVersionUidCheckSampleB implements Serializable {
  private static final long serialVersionUID = 1L;
}
class SerialVersionUidCheckSampleC implements Serializable {}

class SerialVersionUidCheckSampleD extends SerialVersionUidCheckSampleC {}
class SerialVersionUidCheckSampleE implements Serializable {
  private final long serialVersionUID = 1L;
}
class SerialVersionUidCheckSampleF implements Serializable {
  private static long serialVersionUID = 1L;

}
class SerialVersionUidCheckSampleG implements Serializable {
  private static int serialVersionUID = 1;
}
class SerialVersionUidCheckSampleH implements Serializable {
  void serialVersionUID() {}
  private static final long serialVersionUID = 1L;
}
abstract class SerialVersionUidCheckSampleI implements Serializable {}
class MyThrowable extends Throwable {}
class MyJPanel extends javax.swing.JPanel {}
class MyAwtButton extends java.awt.Button {
  class InnerClass implements Serializable {}
}

class SerialVersionUidCheckSampleOuter {
  class SerialVersionUidCheckSampleInner implements Serializable {}
}

@SuppressWarnings("serial")
class SerialVersionUidCheckSampleJ implements Serializable {}

enum SerialVersionUidCheckSampleMyEnum {
  FOO {
    void fun() {}
  },
  BAR;
  void fun(){}
}

record RecordWithoutSerializationField(Object unused) implements Serializable {
}

record RecordWithSerializationField(Object unused) implements Serializable {
  static final long serialVersionUID = 2L;
}

record RecordWithSerializationFieldAndAnnotation(Object unused) implements Serializable {
  @Serial
  static final long serialVersionUID = 2L;
}
