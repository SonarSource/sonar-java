package checks;

import java.util.Arrays;

public class MissingOverridesInRecordWithArrayComponentCheckSample {
  record IrrelevantRecord(int value) {

  }

  record Compliant(Object[] objects) {
    @Override
    public boolean equals(Object o) {
      return false;
    }

    @Override
    public int hashCode() {
      return 42;
    }

    @Override
    public String toString() {
      return "Nothing to see here";
    }
  }

  record MissingEverything(

    Object[] objects) {

    static Object defaultValue = null;
    void doNothing(){}
  }

  record MissingHashCodeAndToString(Object[] objects) {
    @Override
    public boolean equals(Object o) {
      return false;
    }
  }

  record MissingEqualsAndToString(Object[] objects) {
    @Override
    public int hashCode() {
      return 42;
    }
  }

  record MissingEqualsAndHashCode(Object[] objects) {
    @Override
    public String toString() {
      return "Nothing to see here";
    }
  }

  record MissingEquals(Object[] objects) {
    @Override
    public int hashCode() {
      return 42;
    }

    @Override
    public String toString() {
      return "Nothing to see here";
    }
  }

  record MissingHashCode(Object[] objects) {
    @Override
    public boolean equals(Object o) {
      return false;
    }

    @Override
    public String toString() {
      return "Nothing to see here";
    }
  }

  record MissingToString(Object[] objects) {
    @Override
    public boolean equals(Object o) {
      return false;
    }

    @Override
    public int hashCode() {
      return 42;
    }
  }

  record multipleArrays(

    Object a,
    int[] b,

    Object c,
    java.util.Collection<Object[]> d, // not an array
    int... e) {}

}
