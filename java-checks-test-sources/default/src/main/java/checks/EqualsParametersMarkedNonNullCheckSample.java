package checks;

import javax.annotation.Nonnull;

public class EqualsParametersMarkedNonNullCheckSample {

  static class A {
    public boolean equals(@Nonnull Object obj) {

      // fix@qf1 {{Remove "@Nonnull"}}

      return true;
    }
  }

  static class B {
    public boolean equals(Object obj) {
      return true;
    }
  }

  static class C {
    public boolean equal() {
      return true;
    }

    public boolean equals(Object a, Object b) {
      return true;
    }
  }

  static class D {
    public boolean equals(C c) {
      return false;
    }
  }

  static class E {
    public boolean equals(@Nonnull C c) {
      return false;
    }
  }

  @org.eclipse.jdt.annotation.NonNullByDefault
  static class G {
    public boolean equals(Object object) {
      return false;
    }
  }

  static class J {
    public boolean equals(@org.jspecify.annotations.NonNull Object object) {
      return false;
    }
  }

}
