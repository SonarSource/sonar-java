package checks;

import static java.lang.Boolean.TRUE;

class CallGetClassCheck_A {

  private static class B {}

  void foo() {
    CallGetClassCheck_A a1 = new CallGetClassCheck_A();
    new CallGetClassCheck_B().getClass();
    a1.getClass();
    new CallGetClassCheck_A().bar().getClass();
    Class clazz = CallGetClassCheck_A.class;
    getClass();

    new CallGetClassCheck_C().getClass();
    CallGetClassCheck_A a2 = new CallGetClassCheck_C();

    a2.getClass();

    CallGetClassCheck_A a3 = new CallGetClassCheck_A();
    a3.foo();
    a3.getClass();

    CallGetClassCheck_D d = new CallGetClassCheck_D();
    d.getClass(null);

    new CallGetClassCheck_E() {
    }.getClass();
    CallGetClassCheck_E e = new CallGetClassCheck_E() {
    };
    e.getClass();

    new CallGetClassCheck_I() {
      @Override
      public void foo() {
      }
    }.getClass();
    CallGetClassCheck_I i = new CallGetClassCheck_I() {
      @Override
      public void foo() {
      }
    };
    i.getClass();

    new CallGetClassCheck_F().getClass();
    CallGetClassCheck_F<CallGetClassCheck_A> f1 = new CallGetClassCheck_F<CallGetClassCheck_A>();
    f1.getClass();

    this.getClass();

    B b = new CallGetClassCheck_A().bar();
    b.getClass();

    Class arrayObject = new Object[0].getClass();
    Class arrayLong = new Long[0].getClass();
    Class arrayObject2 = Object[].class;
  }

  B bar() {
    return new B();
  }

  void pom(CallGetClassCheck_A a) {
    a.getClass();
  }
}

class CallGetClassCheck_B {
}

class CallGetClassCheck_C extends CallGetClassCheck_A {

  void foo() {
    super.getClass();
  }
}

class CallGetClassCheck_D {
  String getClass(Object obj) {
    return "";
  }
}

abstract class CallGetClassCheck_E {
}

class CallGetClassCheck_F<T> {
  T foo() {
    TRUE.getClass();
    return null;
  }
}

interface CallGetClassCheck_I {
  void foo();
}
