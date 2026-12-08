package checks;
class DoubleCheckedLockingCheckSample {
  private Helper helper = null;

  public Helper classicCase() {
    if (helper == null)

      synchronized (this) {

        if (helper == null)

          helper = new Helper();
      }
    return helper;
  }

  public Helper classicCaseNegated() {
    if (!(helper != null))

      synchronized (this) {

        if (helper == null)

          helper = new Helper();
      }
    return helper;
  }

  public Helper classicCaseInnerNegated() {
    if (helper == null)

      synchronized (this) {

        if (!(helper != null))

          helper = new Helper();
      }
    return helper;
  }

  public Helper classicCaseRepeatedNegations() {
    if (((!!(helper == null))))

      synchronized (this) {

        if (!(!(!(helper != null))))

          helper = new Helper();
      }
    return helper;
  }

  public Helper fieldIsNotActuallyInitializedHere() {
    if (helper == null)
      synchronized (this) {
        if (helper == null) {
          System.out.println("haha!"); // Nelson
        }
      }
    return helper;
  }

  public Helper memberSelectCondition() {
    if (this.helper == null)

      synchronized (this) {

        if (helper == null)

          this.helper = new Helper();
      }
    return helper;
  }

  public Helper memberSelectCondition2() {
    if (helper == null)

      synchronized (this) {

        if (this.helper == null)

          this.helper = new Helper();
      }
    return helper;
  }

  public Helper memberSelectCondition3() {
    if (this.helper == null)

      synchronized (this) {

        if (this.helper == null)

          this.helper = new Helper();
      }
    return helper;
  }

  public Helper invertedConditions() {
    if (null == this.helper)

      synchronized (this) {

        if (null == helper)

          this.helper = new Helper();
      }
    return helper;
  }

  public Helper intializationViaMemberSelect2() {
    if (helper == null)

      synchronized (this) {

        if (helper == null)

          this.helper = new Helper();
      }
    return helper;
  }

  private AbstractHelper abstractHelper;
  private HelperInterface helperInterface;

  public HelperInterface interfaceHelper() {
    if (helperInterface == null)

      synchronized (this) {

        if (helperInterface == null)

          this.helperInterface = new Helper();
      }
    return helperInterface;
  }

  public AbstractHelper abstractHelper() {
    if (abstractHelper == null)

      synchronized (this) {

        if (abstractHelper == null)

          this.abstractHelper = new Helper();
      }
    return abstractHelper;
  }

  static class Helper extends AbstractHelper implements HelperInterface {  int field; }
  abstract static class AbstractHelper { int field; }
  interface HelperInterface { }
}

// after java 5 volatile keyword will guarantee correct read/write ordering with memory barriers
class DoubleCheckedLockingCheckSampleVolatile {
  private volatile Helper helper = null;

  public Helper classicCase() {
    if (helper == null)
      synchronized (this) {
        if (helper == null)
          helper = new Helper();
      }
    return helper;
  }

  static class Helper { }
}

class DoubleCheckedLockingCheckSampleNestedIfs {
  private Helper helper = null;
  private boolean sunIsUp, sunIsDown;

  public Helper unrelatedNestedIfs() {
    if (null == helper) {

      if (sunIsUp) {
        doSomething();
      }
      synchronized (this) {

        if (sunIsDown) {
          doSomethingElse();
          if (null == helper)

            helper = new Helper();
        }
      }
    }
    return helper;
  }

  static class Helper {
    int field;
  }

  void doSomething() { }
  void doSomethingElse() { }
}

class DoubleCheckedLockingCheckSampleCompliant {

  private Helper helper = null;
  private int primitiveField = 0;
  private Integer field;
  private boolean sunIsUp;

  public void notTheSameTest() {
    if (sunIsUp) {
      synchronized (this) {
        if (helper == null)
          helper = new Helper();
      }
    }
  }

  public void notTheField() {
    Helper helper = null;
    if (helper == null) {
      synchronized (this) {
        if (helper == null) {
          helper = new Helper();
        }
      }
    }
  }

  public void notTheField2() {
    Helper helper = null;
    if (null == null) {
      synchronized (this) {
        if (helper == helper) {
          helper = new Helper();
        }
      }
    }
  }


  public void otherField() {
    if (helper == null) {
      synchronized (this) {
        if (field == null) {
          field = 42;
        }
      }
    }
  }

  public void otherField2() {
    if (helper == null) {
      synchronized (this) {
        if (helper == null) {
          primitiveField = 42;
        }
      }
    }
  }

  public Helper synchronizedWithTwoIfs() {
    synchronized (this) {
      if (helper == null)
        if (helper == null)
          helper = new Helper();
    }
    return helper;
  }

  public void notAVariable() {
    if (MyClass.class == null) {
      synchronized (this) {
        if (MyClass.class == null) {

        }
      }
    }
  }

  public synchronized Helper synchronizedClassicCase() {
    if (helper == null)
      synchronized (this) {
        if (helper == null)
          helper = new Helper();
      }
    return helper;
  }

  public Helper negatedNullEqualityOuter() {
    if (!(helper == null))
      synchronized (this) {
        if (helper == null)
          helper = new Helper();
      }
    return helper;
  }

  public Helper doubleNegatedNotEqualInner() {
    if (helper == null)
      synchronized (this) {
        if (!!(helper != null))
          helper = new Helper();
      }
    return helper;
  }

  static class Helper { }
}

class DoubleCheckedLockingCheckSampleStringResource {
  final String field = "";
}
