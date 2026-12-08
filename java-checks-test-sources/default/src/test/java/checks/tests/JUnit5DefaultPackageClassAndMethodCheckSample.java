package checks.tests;

import java.util.Locale;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JUnit5DefaultPackageClassAndMethodCheckSample {

  // fix@qf1 {{Remove all redundant visibility modifiers}}








  @BeforeAll
  public static void beforeAll() {}


  @AfterAll
  protected static void afterAll() {}


  @BeforeEach
  public void beforeEach() {}


  @AfterEach
  public void afterEach() {}


  @Test
  public void testPublic() {}


  @Test
  public static void testPublicStatic() {}


  @Test
  protected void testProtected() {}


  @Test
  private void testPrivate() {}

  @Test
  static void testStatic() {}

  @Test
  int testReturnValue() { return 0; }

  @Test
  void testDefault() {}

  public void notATest() {}

  void noTestHereEither() {}

  @org.junit.Test
  public void testWithJUnit4Annotation() {}

  @Test
  static final void staticFinalTestMethod() {}

  public static class WithoutTest {

  }

  protected static class PublicWithOneTest {
    @Test
    void test() {}
  }

  public static class WithClassAndMethodModifiers {

    // fix@qf3 {{Remove this 'public' modifier.}}

    @Test
    public void test() {}
  }

  private static class PrivateWithOneTest {
    @Test
    void test() {}
  }

  static class WithOneTest {
    @Test
    void test() {}
  }

  public static class PublicClassWithPackagePrivateTests {
    @Test
    void test() {}

    @BeforeEach
    void setup() {}
  }

  public abstract class AbstractTest {

    @BeforeAll
    public void beforeAll() {}

    @BeforeEach
    public void beforeEach() {}

    @Test
    protected void test_inherited() {
      assertEquals(42, 21 * 2);
    }

    protected abstract void test_abstract();

    @Test
    public void test_to_override() {
      assertEquals(12, 23 - 11);
    }
  }

  interface InterfaceTest {
    void test_to_implement();

    @Test
    default void default_test() {
      assertEquals(49, 7 * 7);
    }
  }


  class ChildTest extends AbstractTest implements InterfaceTest {

    @BeforeAll
    @Override
    public void beforeAll() {}

    @BeforeEach
    @Override
    public void beforeEach() {}

    @Test
    @Override
    public void test_to_implement() {
      assertEquals("aaa", "AAA".toLowerCase(Locale.ROOT));
    }

    @Test
    @Override
    protected void test_abstract() {
      assertTrue("   ".trim().isEmpty());
    }

    @Override
    @Test
    public void test_to_override() {
      super.test_to_override();
      assertEquals(23, 12 + 11);
    }
  }

  Object anonymousClassWithTest = new Object() {
    @Test
    public void test() {}
  };
}
