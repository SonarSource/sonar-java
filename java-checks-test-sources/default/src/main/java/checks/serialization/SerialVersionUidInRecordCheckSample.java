package checks.serialization;

import java.io.Serial;
import java.io.Serializable;

public class SerialVersionUidInRecordCheckSample {
  record Person(String name, int age) implements Serializable {
    @Serial private static final long serialVersionUID = 0L;
  }

  record FieldWithValueFromConstant(String name, int age) implements Serializable {
    static final long DEFAULT_VALUE = 0L;
    @Serial private static final long serialVersionUID = DEFAULT_VALUE;
  }

  record FieldWithValueFromIntegerLiteral(String name, int age) implements Serializable {
    @Serial private static final long serialVersionUID = 0;
  }

  record FieldWithValueFromIntegerConstant(String name, int age) implements Serializable {
    private static final int DEFAULT_VALUE = 0;
    @Serial private static final long serialVersionUID = DEFAULT_VALUE;
  }

  record FieldWithValueFromStaticVariable(String name, int age) implements Serializable {
    static long DEFAULT_VALUE = 0L;
    @Serial private static final long serialVersionUID = DEFAULT_VALUE;
  }

  record NotSerializable(String name, int age) {
    @Serial private static final long serialVersionUID = 0L;
  }

  record NoExplicitField(String name, int age) implements Serializable {
    void print() {
      System.out.println("{name:" + name + ", age:" + age + "}");
    }
  }

  record FieldSetToAcceptableValue(String name, int age) implements Serializable {
    @Serial private static final long serialVersionUID = 42L;
  }

  record FieldSetToAcceptableValueThroughConstant(String name, int age) implements Serializable {
    static final long DEFAULT_VALUE = 42L;
    @Serial private static final long serialVersionUID = DEFAULT_VALUE;
  }

  record FieldSetToAcceptableValueThroughIntegerConstant(String name, int age) implements Serializable {
    static final int DEFAULT_VALUE = 42;
    @Serial private static final long serialVersionUID = DEFAULT_VALUE;
  }

  record NonFinal(String name, int age) implements Serializable {
    @Serial private static long serialVersionUID = 0L;
  }

  record UnexpectedFieldName(String name, int age) implements Serializable {
    @Serial private static final long somethingElseUID = 0L;
  }

  record UnexpectedFieldType(String name, int age) implements Serializable {
    @Serial private static final int serialVersionUID = 0;
  }

  record FieldWithValueFromStaticMethod(String name, int age) implements Serializable {
    @Serial private static final long serialVersionUID = getConstantValue();

    private static long getConstantValue() {
      return 0L;
    }
  }
}
