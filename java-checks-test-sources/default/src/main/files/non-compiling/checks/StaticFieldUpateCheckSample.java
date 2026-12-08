package checks;

class StaticFieldUpateCheckSample {
  public static int staticValue = 0;
  private int value;
  private static int[] staticArray;

  public void nonCompliantAssignments() {
    staticValue = value + 1;

  }
  public void compliantCode() {
    MyUnknownClass.staticField = value;
  }
}
