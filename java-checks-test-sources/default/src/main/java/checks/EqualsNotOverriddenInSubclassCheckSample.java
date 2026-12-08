package checks;

class EqualsNotOverriddenInSubclassCheckSample {

  static final String CONST = "constant";
  static String staticMember = "static member";
  String s1;

  class A {
    void foo() {
      Object o = new A() {
        int inner;
      };
    }

    public boolean equals(Object obj) {
      return true;
    }
  }

  class B extends A {

    String s2;
  }

  abstract class C {
    boolean equals;

    public abstract boolean equals(Object obj);
  }

  class D extends C {
    int i;

    @Override
    public boolean equals(Object obj) {
      return false;
    }
  }

  class E {
    public boolean equals() {
      return true;
    }
  }

  class F extends E {
    String s;

    public boolean equals(int i) {
      return true;
    }
  }

  class G {
    public boolean equals(Object obj) {
      return true;
    }
  }

  class H extends G {
    String s;

    @Override
    public boolean equals(Object obj) {
      return false;
    }
  }

  class J {
    String s;
  }

  class M {
    @Override
    public final boolean equals(Object obj) {
      return false;
    }
  }

  class N extends M {
    int i;
  }

  class O extends A {
    @Override
    public final boolean equals(Object obj) {
      return false;
    }
  }

  class P extends O {
    String s;
  }

  class Q extends A {
    private String name;
    @Override
    public final boolean equals(Object o) { return false; }
  }

  abstract class AbstractEquals {
    @Override
    abstract public boolean equals(Object obj);
  }

  abstract class BAbstractEquals extends AbstractEquals {
    String field = "";
  }

  class CAbstractEquals extends BAbstractEquals {
    private String field = "";

    @Override
    public boolean equals(Object obj) {
      return false;
    }
  }

  abstract class AbstractClass {
    @Override
    public boolean equals(Object obj) {
      return true;
    }
  }

  abstract class BAbstractClass extends AbstractClass {
    private String field = "";
  }

  class CAbstractClass extends BAbstractClass {
    private String field2 = "";
  }

  abstract class BAbstractClass2 extends AbstractClass {
    @Override
    public boolean equals(Object obj) {
      return true;
    }
  }

  abstract class CAbstractClass2 extends BAbstractClass2 {
    private String field2 = "";
  }

  class ReflectionEqualsParentLang3 {
    String name;

    @Override
    public boolean equals(Object obj) {
      if (obj instanceof ReflectionEqualsParentLang3 that) {
        // second call exercises the early-return path once reflectionEquals was already found
        org.apache.commons.lang3.builder.EqualsBuilder.reflectionEquals(this, that);
        return org.apache.commons.lang3.builder.EqualsBuilder.reflectionEquals(this, that);
      }
      return false;
    }
  }

  class ReflectionEqualsChildLang3 extends ReflectionEqualsParentLang3 {
    String name2;
  }

  class ChildOfExternalParent extends EqualsNotOverriddenExternalParent {
    String name2;
  }

  class ReflectionEqualsParentLang {
    String name;

    @Override
    public boolean equals(Object obj) {
      if (obj instanceof ReflectionEqualsParentLang that) {
        return org.apache.commons.lang.builder.EqualsBuilder.reflectionEquals(this, that);
      }
      return false;
    }
  }

  class ReflectionEqualsChildLang extends ReflectionEqualsParentLang {
    String name2;
  }

  class AppendEqualsParent {
    String name;

    @Override
    public boolean equals(Object obj) {
      if (!(obj instanceof AppendEqualsParent that)) {
        return false;
      }
      return new org.apache.commons.lang3.builder.EqualsBuilder()
        .append(name, that.name)
        .isEquals();
    }
  }

  class AppendEqualsChild extends AppendEqualsParent {
    String name2;
  }

}


