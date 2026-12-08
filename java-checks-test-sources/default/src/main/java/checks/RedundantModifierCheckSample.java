package checks;

interface RedundantModifierInterface {
  void method1();
  public void method2();

  abstract void method3();
  int field1 = 1;
  public int field2 = 1;
  static int field3 = 1;
  final int field4 = 1;


  static interface InnerInterface {}

  public interface InnerInterface2 {}

  static final class InnerClass {}
  public final class InnerClass2 {}
}

public @interface RedundantModifierCheckSample {
  String method1();
  public String method2();

  public static class InnerClass {}
}

@interface RedundantModifierAnnotation {
  String method1();
  public String method2();

  public static interface InnerInterface {}
}

final class RedundantModifierClassFinal {
  static {

  }
  private RedundantModifierClassFinal() {

  }
  void method1() {}
  final void method2() {}
  final int field = 1;
  final class InnerClass {}
}

class RedundantModifierNonFinalClass {
  final void method2() {}
  public static interface InnerInterface {}
  public static final class NestedClass {}
}
enum RedundantModifierFoo {
  RedundantModifierFoo("");

  private RedundantModifierFoo(String s) {}
}
enum RedundantModifierFoo2 {
  RedundantModifierFoo2("");

  RedundantModifierFoo2(String s) {}
  public static interface InnerInterface {}
  public static final class NestedClass {}
}

final record RedundantModifierRecord() {
  void foo() { }
}

record RedundantModifierRecord2() {
  final void foo() { }
}
