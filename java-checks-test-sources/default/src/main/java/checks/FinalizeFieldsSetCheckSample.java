package checks;

class FinalizeFieldsSetCheckSample {
  class A {
    private String myString;
    private Integer myInteger;
    private A myObject;

    @Override
    protected void finalize() {
      myString = null;

      myInteger = null;
      myObject = null;

      String otherString;
      otherString = null;
      myString = "";
      myInteger = 42;
      myObject = new A();

      this.myString = null;
      this.myInteger = null;
      this.myObject = null;
    }

    void finalize(Long value) {
      value = null;
    }
  }

  class B {
    protected String myString;

    protected void finalize() {
      myString = null;
    }
  }

  class C extends B {
    private Integer myInteger;
    private String[] myArrayOfStrings = new String[3];

    @Override
    protected void finalize() {
      myString = null;
      myInteger = null;

      myArrayOfStrings[0] = null;
      myArrayOfStrings = null;

      class MyInnerClass {
        private Object myObject;

        public void finalize() {
          myString = null;
          myObject = null;
          myInteger = null;
          myArrayOfStrings = null;
        }
      }
    }
  }

  class D {
    Integer myInteger;

    private boolean myMethod() {

      class MyInnerClass {
        public void finalize() {
          myInteger = null;
          new D().myInteger = null;
          D d = new D();
          d.myInteger = null;
        }
      }

      return false;
    }

    public void finalize(boolean param) {
    }
  }

  class E extends D {
    @Override
    public void finalize(boolean param) {
    }
  }
}
