package checks.tests;

import java.time.Duration;
import java.util.ArrayList;
import junit.framework.AssertionFailedError;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.hamcrest.core.Is.is;
import static org.junit.jupiter.api.Assertions.*;

public class AssertionInTryCatchCheckSample {

  @Test
  public void test_non_compliant1() {
    // Test secondary issue location
    try {
      throwAssertionError(); // This test will pass even if we comment this line!
      org.junit.Assert.fail("Expected an AssertionError!");

    } catch (AssertionError e) {}

  }

  @Test
  public void test_non_compliant2() {
    try {
      throwAssertionError(); // This test will pass even if we comment this line!
      fail("Expected an AssertionError!");

    } catch (IllegalStateException e) {

    } catch (AssertionError e) {}

  }

  @Test
  public void test_non_compliant3() {
    // Test other type of error catching AssertionError
    try {
      fail("Expected an AssertionError!", new IllegalArgumentException());
    } catch (AssertionFailedError e) {} // AssertionFailedError is a subtype of AssertionError and thrown by JUnit 5
  }

  @Test
  public void test_non_compliant4() {
    try {
      fail();
    } catch (Error error) {}
  }

  @Test
  public void test_non_compliant5() {
    try {
      org.assertj.core.api.Assertions.fail("");
    } catch (Error error) {}
  }

  @Test
  public void test_non_compliant6() {
    try {
      org.assertj.core.api.Assertions.failBecauseExceptionWasNotThrown(IllegalArgumentException.class);
    } catch (Error error) {}
  }

  @Test
  public void test_non_compliant7() {
    try {
      fail();
    } catch (Throwable error) {}
  }

  @Test
  public void test_non_compliant8() {
    try {
      fail("Expected an AssertionError!");
    } catch (AssertionError|OutOfMemoryError error) {}
  }

  @Test
  public void test_non_compliant9() {
    //Test JUnit 4
    try {
      org.junit.Assert.assertArrayEquals(new String[1], new String[1]);
      org.junit.Assert.assertEquals(0,0);
      org.junit.Assert.assertNotEquals(0, 0);
      org.junit.Assert.assertNotSame(0 ,0);
      org.junit.Assert.assertSame(0 ,0);
      org.junit.Assert.assertNull(null);
      org.junit.Assert.assertNotNull(null);
      org.junit.Assert.assertFalse(false);
      org.junit.Assert.assertTrue(false);
      org.junit.Assert.assertThat(false, is(false));
      org.junit.Assert.fail("Expected an AssertionError!");
    } catch (AssertionError e) {}
  }

  @Test
  public void test_non_compliant10() {
    //Test JUnit 5
    try {
      Executable executable = new Executable() {
        @Override
        public void execute() throws Throwable {
        }
      };

      assertArrayEquals(new String[1], new String[1]);
      assertEquals(0,0);
      assertNotEquals(0, 0);
      assertNotSame(0 ,0);
      assertSame(0 ,0);
      assertNull(null);
      assertNotNull(null);
      assertFalse(false);
      assertTrue(false);
      assertIterableEquals(new ArrayList<>(), new ArrayList<>());
      assertLinesMatch(new ArrayList<>(), new ArrayList<>());
      assertAll(executable);
      assertTimeout(Duration.ZERO, executable);
      assertTimeoutPreemptively(Duration.ZERO, executable);
      assertThrows(AssertionError.class, () -> throwAssertionError());
      fail("Expected an AssertionError!");
    } catch (AssertionError e) {}
  }

  @Test
  public void test_non_compliant11() {
    try {
      fail("Expected an AssertionError!");
    } catch (AssertionError error) {
      Object e = "somethingElse";
      Assert.assertThat(e.toString(), is("Assertion error"));
    }
  }

  @Test
  public void test_non_compliant12() {
    try {
      fail("Expected an AssertionError!");
    } catch (AssertionError error) {
      System.out.println("An unrelated message");
    }
  }

  @Test
  public void test_non_compliant13() {
    try {
      if (something()) {
        throwAssertionError();
      } else {
        fail("Expected an AssertionError!");
      }
    } catch (AssertionError error) {}
  }

  @Test
  public void test_compliant() {
    assertThrows(AssertionError.class, () -> throwAssertionError());

    //JUnit 4
    try {
      org.junit.Assert.fail("Expected an AssertionError!");
      org.junit.Assert.assertEquals(0,0);
    } catch (AssertionError e) {
      Assert.assertThat(e.getMessage(), is("Assertion error"));
    }

    //JUnit 5
    try {
      fail("Expected an IllegalStateException!");
      assertEquals(0,0);
    } catch (IllegalStateException e) {
    }

    try {
      throwAssertionError();
    } catch (AssertionError e) {
    }

    try {
      fail("Expected an AssertionError!");
    } catch (AssertionError e) {
      Assert.assertThat(e.getMessage(), is("Assertion error"));
    }

    try {
      org.junit.Assert.fail("Expected an AssertionError!");
    } catch (AssertionError e) {
      System.out.println(e.getMessage());
    }

    try {
      Runnable r = Assertions::fail;
      class Nested {
        Void f = fail();
        void f() {
          fail();
        }
      }
    } catch (AssertionError e) {
    }

  }

  private boolean something() {
    return false;
  }

  private void throwAssertionError() {
    throw new AssertionError("Assertion error");
  }

}
