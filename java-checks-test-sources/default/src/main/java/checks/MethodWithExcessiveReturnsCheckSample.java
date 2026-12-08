package checks;

import java.util.Objects;

class MethodWithExcessiveReturnsCheckSample {
  boolean foo1() {
   if (false) return true;
   return false;
  }

  boolean foo2() {

    if (false) return true;

    if (false) return false;

    if (false) return true;

    return false;

  }

  void foo3() {
    if (false) return;
    if (false) return;

    new MethodWithExcessiveReturnsCheckSample() {
      public void f() {

        if (false) return;

        if (false) return;

        if (false) return;

        if (false) return;

        return;

      }

      public void g() {
        if (false) return;
        if (false) return;
        return;
      }
    };

    if (false) return;
    return;
  }

  int intMember;
  String stringMember;

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null) {
      return false;
    }
    if (getClass() != obj.getClass()) {
      return false;
    }
    MethodWithExcessiveReturnsCheckSample other = (MethodWithExcessiveReturnsCheckSample) obj;
    return intMember == other.intMember && Objects.equals(stringMember, other.stringMember);
  }

  public boolean equals(MethodWithExcessiveReturnsCheckSample obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null) {
      return false;
    }
    if (getClass() != obj.getClass()) {
      return false;
    }
    return intMember == obj.intMember && Objects.equals(stringMember, obj.stringMember);
  }

  interface I {
    default void method() {
      if (false) return;
      if (false) return;
      if (false) return;
      if (false) return;
      return;
    }
  }
}
