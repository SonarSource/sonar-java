package checks.tests;

class JUnit45MethodAnnotationCheckSample_JUnit4 {
  @org.junit.Test void test() { }

  public void setUp() { }

  public void tearDown() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit4_compliant {
  protected Object step() { return null; } // unrelated
  protected Object teaDown() { return null; } // typo from tearDown, but could be unrelated
  public void setUp(boolean b) { }
  public void tearDown(String s) { }
  @org.junit.Test void test() { }
  @org.junit.Before public void setUp() { }
  @org.junit.After public void tearDown() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit4_compliant2 {
  @org.junit.Test void test() { }
  @org.junit.BeforeClass public static void setUp() { }
  @org.junit.AfterClass public static void tearDown() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit4_compliant_private_setup {
  @org.junit.Test void test() { }
  private void setUp() { }
  private void tearDown() { }
}

abstract class AbstractJUnit45MethodAnnotationCheckSample_JUnit4 {
  @org.junit.Before public void setUp() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit4_compliant3 extends AbstractJUnit45MethodAnnotationCheckSample_JUnit4 {
  @org.junit.Test void test() { }

  @Override
  public void setUp() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit5 {
  @org.junit.jupiter.api.Test void test() { }

  public void setUp() { }
  public void tearDown() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit5_compliant {
  @org.junit.jupiter.api.Test void test() { }
  @org.junit.jupiter.api.BeforeEach public void setUp() { }
  @org.junit.jupiter.api.AfterEach public void tearDown() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit5_compliant2 {
  @org.junit.jupiter.api.Test void test() { }
  @org.junit.jupiter.api.BeforeAll public static void setUp() { }
  @org.junit.jupiter.api.AfterAll public static void tearDown() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit4_5_mixed {
  @org.junit.Test void junit4() { }
  @org.junit.jupiter.api.Test void junit5() { }

  // use JUnit 4 annotations
  @org.junit.Before public void setUp() { }
  @org.junit.After public void tearDown() { }

  @org.junit.Before public void before() { }
  @org.junit.After public void after() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit4_5_mixed2 {
  @org.junit.Test void junit4() { }
  @org.junit.jupiter.api.Test void junit5() { }

  // use JUnit 4 annotations
  @org.junit.BeforeClass public static void setUp() { }
  @org.junit.AfterClass public static void tearDown() { }
}

class JUnit45MethodAnnotationCheckSample_JUnit3 extends junit.framework.TestCase {

  public void setUp() {  }
  public void tearDown() {  }
}

class JUnit45MethodAnnotationCheckSample_mixed_JUnit34 extends junit.framework.TestCase {
  public void setUp() {  }
  public void tearDown() {  }

  @org.junit.Test void junit4() { }
}

class JUnit4_5_mixed_but_compliant {
  @org.junit.Test void junit4() { }
  @org.junit.jupiter.api.Test void junit5() { }

  @org.junit.BeforeClass
  @org.junit.jupiter.api.BeforeAll
  public static void setUp() { }

  @org.junit.AfterClass
  @org.junit.jupiter.api.AfterAll
  public static void tearDown() { }
}
