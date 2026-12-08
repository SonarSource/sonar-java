package checks;


import java.util.function.Consumer;

class StaticFieldUpateCheckSample {
  public static int staticValue = 0;
  private static final int CONST = staticValue++;
  private int value;
  private static int[] staticArray;

  public void nonCompliantAssignments() {
    staticValue = value + 1;

    staticValue += value;
    staticValue >>= value;
    staticValue++;
    ++staticValue;
    StaticFieldUpateCheckSample.staticValue++;
    this.staticValue--;
    StaticFieldUpateCheckSample myA = new StaticFieldUpateCheckSample();
    myA.staticValue = 1;
    myA.staticArray[0] = 1;
    myA.toString();
    (staticValue)++;
    (StaticFieldUpateCheckSample.staticValue)++;
    (staticValue) = value + 1;
    ((staticValue))++;

    class InnerClass {
      InnerClass() {
        staticValue++;
      }
    }
  }

  private class InnerClassWithNonCompliantAssignment {
    void foo() {
      staticValue++;
    }
  }

  public synchronized void synchronizedMethod() {
    staticValue++;
  }

  public static void compliantStaticMethod() {
    staticValue++;
  }

  public void compliantCode() {
    value++;

    StaticFieldUpateCheckSample myA = new StaticFieldUpateCheckSample();
    myA.value = value++;

    int variable;
    variable = staticValue;

    synchronized (new Object()) {
      staticValue++;
      staticValue = value + 1;
    }
  }
}

class StaticFieldUpateCheckSampleB {
  private static int value;

  private static Comparable<Object> myComparator;

  static {
    myComparator = new Comparable<Object>() {

      @Override
      public int compareTo(Object o) {
        value = 0;
        return 0;
      }
    };
  }

  private synchronized Comparable<Object> foo1() {
    return new Comparable<Object>() {
      @Override
      public int compareTo(Object o) {
        value = 0; // FN: "value" may not be assigned inside a static method
        return 0;
      }
    };
  }

  private static synchronized Consumer<Object> foo2() {
    return s -> {
      value = 0; // FN: we are not guaranteed to be inside a static method; the rule check if any parent is synchronized.
    };
  }

  private void foo() {
    synchronized (new Object()) {
      Comparable<Object> cmp = new Comparable<Object>() {

        @Override
        public int compareTo(Object o) {
          value = 0;
          return 0;
        }
      };
    }

  }
}
