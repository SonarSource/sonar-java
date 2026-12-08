package checks.tests;

import org.junit.Test;

class BadTestClassNameCheckSample {
  @Test
  void foo() {}
}

abstract class AbstractBadTestClassNameCheckSample {
  @Test
  void foo() {}
}

class BadTestClassName_Check {
  @Test
  void foo() {}
}

class BadTestClassNameCheckSampleTest {
  @org.testng.annotations.Test
  void foo() {}
}

class BadTestClassNameCheckSampleSomeTests {
  @Test
  void foo() {}
}

class Bad_Test_Class_Name_Check_Some_Tests {
  @Test
  void foo() {}
}

class BadTestClassNameCheckSample2 {
  void foo() {}

  BadTestClassNameCheckSample a = new BadTestClassNameCheckSample() {};
}
class TestBadTestClassNameCheckSample {
  @Test
  void foo() {
  }
}
class BadTestClassNameCheckSampleTestCase {
  @Test
  void foo() {
  }
}
class ITBadTestClassNameCheckSample {
  @Test
  void foo() {
  }
}
class BadTestClassNameCheckSampleIT {
  @Test
  void foo() {
  }
}
class BadTestClassNameCheckSampleITCase {
  @Test
  void foo() {
  }
}

class JUnit5Noncompliant1 {
  @org.junit.jupiter.api.Test
  void foo() {}
}

class JUnit5Noncompliant2 {
  @org.junit.jupiter.api.RepeatedTest(2)
  void foo() {}
}

class JunitNestedTest {
  @org.junit.jupiter.api.Nested
  class Positive {
    @org.junit.jupiter.api.Test
    void foo() {}
  }
}

class JunitNested {
  @org.junit.jupiter.api.Nested
  class Negative {
    @org.junit.jupiter.api.Test
    void foo() {}
  }
}
