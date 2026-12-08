package checks;

import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.junit.jupiter.api.Test;

// missing @SpringBootTest annotation
class NonSpringBootTests {

  @Test
  void notASanityTestEmptyMethod() {
  }
}

class EmptyMethodsCheckSample {
  class A {

    public A() {
    }


    public A(int c) {
    }


    private void f() {
    }



    private void g() {
      /* hmm */
    }


    private void h() {
      throw new UnsupportedOperationException();
    }


    private int i() {
      return 0;
    }


    private void j() {
      ;
    }
  }

  class AwithGenerics {

    private <T> AwithGenerics() {
    }


    private <T> void f() {
    }
  }

  abstract class Abstract {

    private void f() {
      abstract class B {

        private void g() {
        }
      }

      class C {

        private void g() {
        }
      }
    }

    IFoo bar = new IFoo() {

      public void f() {
      }
    };
  }

  enum AEnum {
    ;


    public void f() {
    }

    public void g() {
      // Intentionally empty.
    }
  }

  class ANestedEnum {
    enum B {
      ;


      public void f() {
      }
    }
  }

  public interface IFoo {

    static IFoo FOO = new IFoo() {

      public void foo() {
      }


      public void bar() {
        System.out.println();
      }
    };

  }

  enum Foo {

    FOO {

      public void foo() {
      }


      public int bar() {
        return 0;
      }
    };


    public void foo() {
    }

  }

  class Constructors {
    class C {

      public C() {
      }
    }

    class D {

      public D() {
        // usefull comment
      }
    }

    class E {

      E() {
      }
    }

    class F {

      public F(int i) {
      }
    }
  }

  record MyRecord() {

    void foo() {
    }
  }

  class QuickFixes {

    public QuickFixes() {}

    // fix@qf0 {{Insert placeholder comment}}



    private void emptyMethod() {
    }

    // fix@qf1 {{Insert placeholder comment}}




    private void emptyMethod2() {
    }

    // fix@qf2 {{Insert placeholder comment}}

  }

  private class ExceptionalCompliantCases {
    @org.aspectj.lang.annotation.Pointcut()
    void foo() {

    }

    @Pointcut()
    void bar() {}

    @Before("")
    void stillTriggerOnOtherAnnotations() {}
  }
}
