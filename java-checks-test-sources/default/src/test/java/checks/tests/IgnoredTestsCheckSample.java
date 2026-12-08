package checks.tests;

import org.junit.Ignore;
import org.junit.Assume;
import org.junit.jupiter.api.Disabled;

abstract class IgnoredTestsCheckSample {
  @org.junit.Ignore

  void foo() {}


  @Ignore

  void bar() {}


  @Disabled

  void disabledJunit5() {}


  void qix() {}

  @org.junit.Ignore("withComment")
  void foo2() {}

  @Ignore("withComment")
  void foo2WithoutFQN() {}

  @Disabled("withComment")
  void disabledJunit5WithComment() {}

  void assume1() {
    Assume.assumeTrue(false);


    Assume.assumeTrue(true);
  }
  void assume2() {
    Assume.assumeFalse(true);
    Assume.assumeFalse(false);
  }
  void assume3(boolean something) {
    if(something) {
      Assume.assumeFalse(true);
    }
  }

  void assume4() {
    System.out.println("foo");
    Assume.assumeFalse(true);
  }
  void assume5(boolean something) {
    Assume.assumeFalse(something);
  }

  void assume6() {
    Assume.assumeFalse(Boolean.TRUE);
  }

  public IgnoredTestsCheckSample() {
    Assume.assumeTrue(false);
  }

  abstract void assume7();

  void assume8(boolean var) {
    Assume.assumeFalse(var);
  }

}
