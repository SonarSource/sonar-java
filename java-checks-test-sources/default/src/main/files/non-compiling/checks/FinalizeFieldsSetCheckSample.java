package checks;

class FinalizeFieldsSetCheckSample {
  Integer myInteger;

  private boolean myMethod() {

    class MyInnerClass {
      public void finalize() {
        myInteger = null;
        new D().myInteger = null;
        D d = new D();
        d.myInteger = null;
        unknownVariable = null;
      }
    }

    return false;
  }

  public void finalize(boolean param) {
  }
}
