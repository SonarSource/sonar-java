package checks.tests;

import java.util.function.Consumer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class JunitNestedAnnotationCheckSample {

  @Test
  void a_test_in_a_non_inner_class() {
  }

  class InnerClassWithoutTest {
    void not_a_test() {
    }
  }

  class NotAnnotatedInnerClassWithOneTest {

    @ParameterizedTest
    @ValueSource(strings = { "a", "b", "c" })
    void test(String value) {
    }
  }

  class NotAnnotatedInnerClassWithTwoTests {
    int field;
    @Test
    void test1() {
    }
    @Test
    void test2() {
    }
  }

  @Nested
  class AnnotatedInnerClassWithOneTest {
    @Test
    void test() {
    }
  }

  // By default Maven Surefire Plugin does not execute static nested classes, but it's not a JUnit 5 problem,
  // it's a maven configuration problem that is not in the scope of this rule.
  static class NotAnnotatedStaticNestedClassWithTests {
    @Test
    void test() {
    }
  }

  @Nested
  static class AnnotatedStaticNestedClassWithTests {
    @Test
    void test() {
    }
  }

  class OutOfScope {
    void foo() {
      new Object() {
        @Test
        public String test() {
          return "";
        }
      };
      class A {
        @Test
        void test() {
        }
      }
      Consumer<String> c = value -> {
        class B {
          @Test
          void test() {
          }
        }
      };
    }
  }

  abstract class AbstractInner {
    protected abstract String abstractMethod();

    @Test
    void test() {
    }
  }

}
