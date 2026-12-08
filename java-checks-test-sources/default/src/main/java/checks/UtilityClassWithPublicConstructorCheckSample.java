package checks;

import java.io.Serializable;
import javax.annotation.CheckForNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import static lombok.AccessLevel.PRIVATE;

class UtilityClassWithPublicConstructorCheckSample {

  @CheckForNull
  class Coverage {
    public static void foo() {
    }
  }

  @NoArgsConstructor(access = AccessLevel.PRIVATE, force = true)
  class LombokClassNoArgsPrivate {
    public static void foo() {
    }
  }

  @NoArgsConstructor(access = AccessLevel.PUBLIC)
  class LombokClassNoArgsPublic {
    public static void foo() {
    }
  }

  @NoArgsConstructor(access = AccessLevel.NONE)
  class LombokClassNoArgsNone {
    public static void foo() {
    }
  }

  @lombok.NoArgsConstructor(access = AccessLevel.PUBLIC)
  class LombokClassFullyQualifiedNoArgsPublic {
    public static void foo() {
    }
  }

  @NoArgsConstructor(force = true)
  class LombokClassNoArgs {
    public static void foo() {
    }
  }

  @AllArgsConstructor(access = PRIVATE)
  class LombokClassAllArgsPrivate {
    public static void foo() {
    }
  }

  @lombok.AllArgsConstructor(access = PRIVATE)
  class LombokClassFullyQualifiedAllArgsPrivate {
    public static void foo() {
    }
  }

  @RequiredArgsConstructor(access = PRIVATE)
  class LombokClassRequiresPrivate {
    public static void foo() {
    }
  }

  class Foo1 {
  }

  class Foo2 {
    public void foo() {
    }
  }

  class Foo3 {

    public static void foo() {
    }
  }

  class Foo4 {
    public static void foo() {
    }

    public void bar() {
    }
  }

  class Foo5 {
    public Foo5() {
    }

    public static void foo() {
    }
  }

  class Foo6 {
    private Foo6() {
    }

    public static void foo() {
    }

    int foo;

    static int bar;
  }

  class Foo7 {

    public <T> Foo7(T foo) {
    }

    public static <T> void foo(T foo) {
    }

  }

  class Foo8 extends Bar {

    public static void f() {
    }

  }

  class Foo9 {

    public int foo;

    public static void foo() {
    }

  }

  class Foo10 {

    public static int foo;

    ;

  }

  class Foo11 {

    protected Foo11() {
    }

    public static int a;

  }

  class Foo12 {
    static class plop {
      int a;
    }
  }

  class Foo13 {

    private Foo13() {
    }

    ;
  }

  class Foo14 {

    static {
    }
  }

  class Foo15 {
    public Object o = new Object() {
      public static void foo() {
      }
    };
  }

  class Foo16 implements Serializable {
    private static final long serialVersionUID = 1L;
  }

  class Foo17 {
    public Foo17() {
      // do something
    }
  }

  class Main {
    public static void main(String[] args) throws Exception {
      System.out.println("Hello world!");
    }
  }

  class NotMain {
    static void main(String[] args) throws Exception {
      System.out.println("Hello world!");
    }

    static void main2(String[] args) {
      System.out.println("Hello world!");
    }
  }

  public class MySingleton {
    private void MySingleton2() {
      // use getInstance()
    }

    private static class InitializationOnDemandHolderMySingleton {
      static final checks.MySingleton INSTANCE = new checks.MySingleton();
    }
    static class InitializationOnDemandHolderMySingleton2 {
      static final checks.MySingleton INSTANCE = new checks.MySingleton();
    }
    private class InitializationOnDemandHolderMySingleton3 {
      static final checks.MySingleton INSTANCE = new checks.MySingleton();
    }

    public static checks.MySingleton getInstance() {
      return InitializationOnDemandHolderMySingleton.INSTANCE;
    }
  }

  static class CustomLombokLikeAnnotation {
    // Custom Lombok-like annotation.
    @interface NoArgsConstructor {
      AccessLevel access() default AccessLevel.PUBLIC;
    }

    // This one is tricky - the annotation is not the real one, so it is noncompliant.
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    class CustomPrivate {
      public static void foo() {
      }
    }

    @NoArgsConstructor(access = AccessLevel.PUBLIC)
    class CustomPublic {
      public static void foo() {
      }
    }
  }

  // fix@qf1 {{Add an empty private constructor as the first member of the class.}}

  // fix@qf2 {{Add an empty private constructor as the last member of the class.}}

  // fix@qf3 {{Add an empty private constructor before the first method in the class.}}

  public class StringUtils {
    public static String HELLO = "Hello world!";

    public static String concatenate(String s1, String s2) {
      return s1 + s2;
    }
  }

  // fix@qf4 {{Add an empty private constructor as the first member of the class.}}

  // fix@qf5 {{Add an empty private constructor as the last member of the class.}}

  // fix@qf6 {{Add an empty private constructor before the first method in the class.}}

  public class StringUtilsWithBadOffsets {
public static String HELLO = "Hello world!";

 public static String concatenate(String s1, String s2) {
      return s1 + s2;
    }
  }
}
