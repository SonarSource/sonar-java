package checks.tests;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

class JUnit5SilentlyIgnoreClassAndMethodCheckSample {

  @BeforeAll
  void beforeAll() {}

  @Test
  private void testPrivate() {}


  @Test
  void testDefault() {}

  @Test
  protected void testProtected() {}

  @Test
  public void testPublic() {}

  private void notATest() {}

  @org.junit.Test
  private void testWithJUnit4Annotation() {}

  @Test
  final void finalTestMethod() {}

  @Nested
  private class PrivateWithoutTest {

  }

  @Nested
  private class PrivateWithOneTest {

    @Test
    void test() {}
  }

  @Nested
  private class PrivateWithPrivateMethod {

    @Test
    private void test() {}

  }

  @Nested
  public class PublicWithOneTest {
    @Test
    void test() {}
  }

  @Nested
  class DefaultWithOneTest {
    @Test
    void test() {}
  }

  @Test
  static void staticTest() {}


  @Test
  int testReturningValue() { return 0; }


  @TestFactory
  Collection<DynamicTest> testFactory() {
    return Collections.emptyList();
  }

  @Nested
  static class AnnotatedStaticNestedClassWithTests {
    @Test
    void test() {
    }
  }

  @Nested
  class Quickfixes {

    @BeforeAll
    private static void beforeAll() {}

    // fix@qf1 {{Remove "private" modifier}}


    @AfterAll
    private static void afterAll() {}

    // fix@qf2 {{Remove "private" modifier}}


    @BeforeEach
    static void beforeEach() {}

    // fix@qf3 {{Remove "static" modifier}}


    @AfterEach
    static void afterEach() {}

    // fix@qf4 {{Remove "static" modifier}}


    @Test
    private void testPrivate() {}

    // fix@qf5 {{Remove "private" modifier}}


    @Test
    static void staticTest() {}

    // fix@qf6 {{Remove "static" modifier}}


    @Nested
    private class PrivateWithOneTest {

      // fix@qf7 {{Remove "private" modifier}}

      @Test
      void test() {}
    }

    @Test
    List<String> quickFixes() { return Collections.emptyList(); }

    // fix@qf8 {{Replace with void}}


    
    @Test
    Object bar(boolean b, Object o) {

      // fix@qf9 {{Replace with void}}



      if (b) {
        return Collections.emptyList();
      }
      return o;
    }
  }
}
