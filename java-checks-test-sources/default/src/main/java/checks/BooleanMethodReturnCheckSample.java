package checks;

import java.util.stream.Stream;
import javax.annotation.CheckForNull;
import javax.annotation.Nullable;

class BooleanMethodReturnCheckSampleA {

  public @org.jspecify.annotations.Nullable Boolean myTest() {
    return null;
  }

  public Boolean myMethod() {
    return null;
  }

  public Boolean myOtherMethod() {
    return Boolean.TRUE;
  }

  BooleanMethodReturnCheckSampleA() {
    // constructor (with null return type) are not covered by the rule
    return;
  }

  @Nullable
  public Boolean foo() {
    return null;
  }

  @org.jetbrains.annotations.Nullable
  public Boolean bar() {
    return null;
  }

  @org.jspecify.annotations.Nullable
  public Boolean baz() {
    return null;
  }
}

class BooleanMethodReturnCheckSampleB {
  private class Boolean {
  }

  public Boolean myMethod() {
    return null;
  }

  public java.lang.Boolean myOtherMethod() {
    class BooleanMethodReturnCheckSampleC {
      private java.lang.Boolean myInnerMethod() {
        return null;
      }
      private BooleanMethodReturnCheckSampleC foo() {
        return null;
      }
    }
    return null;

  }

  @CheckForNull
  public java.lang.Boolean myMethod2() {
    return null;
  }
}

class BooleanMethodReturnCheckSampleD {
  public Boolean foo() {
    class BooleanMethodReturnCheckSampleE {
      void bar() {
        return;
      }
    }
    Stream.of("A").forEach(a -> {
      return;
    });
    return true;
  }
}
