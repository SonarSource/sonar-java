package checks.tests;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AssertThrowsInsteadOfTryCatchFailCheckSample {
  @Test
  void tests() {
    try {
      raise();
      fail();

    } catch (Exception _) {
      // test passed
    }
    // fix@qf1 {{Use assertThrows() instead of try/catch and fail() in the try block.}}




    try {
      dontRaise();
    } catch (Exception _) {
      fail();

    }

    try {
      raise();
      org.junit.Assert.fail("expected exception");

    } catch (Exception _) {
      // test passed
    }

    try {
      raise();
      junit.framework.Assert.fail("expected exception");

    } catch (Exception _) {
      // test passed
    }

    try {
      raise();
      org.fest.assertions.Fail.fail("expected exception");

    } catch (Exception _) {
      // test passed
    }

    try {
      raise();
      org.assertj.core.api.Fail.fail("expected exception");

    } catch (Exception _) {
      // test passed
    }
    // fix@qf2 {{Use assertThrows() instead of try/catch and fail() in the try block.}}




    try {
      raise();
      org.assertj.core.api.Assertions.fail("expected exception");

    } catch (Exception _) {
      // test passed
    }

    try {
      raise();
      org.assertj.core.api.Assertions.failBecauseExceptionWasNotThrown(IllegalStateException.class);

    } catch (Exception _) {
      // test passed
    }

    try {
      raise();
      org.assertj.core.api.AssertionsForClassTypes.fail("expected exception");

    } catch (Exception _) {
      // test passed
    }

    try {
      raise();
      org.assertj.core.api.AssertionsForInterfaceTypes.fail("expected exception");

    } catch (Exception _) {
      // test passed
    }


    try {
      raise();
      fail(() -> "expected exception");

    } catch (Exception _) {
      // test passed
    }

    try {
      raise();
      fail(() -> "expected exception");

    } finally {}

    // Try with resources : no catch no finally
    try (java.io.StringReader _ = new java.io.StringReader("data")) {
      fail("failed");

    }
    // fix@qf3 {{Use assertThrows() instead of try/catch and fail() in the try block.}}







    // assertJ fail without argument, available since assertJ 3.26.0
    try {
      org.assertj.core.api.Fail.fail();

    } catch (Exception e) {
      // test pass
    }

    // assertJ fail in the catch block
    try {
      // test pass
    } catch (Exception e) {
      org.assertj.core.api.Fail.fail("failed");

    }

    assertThrows(IllegalStateException.class, AssertThrowsInsteadOfTryCatchFailCheckSample::raise);
    assertDoesNotThrow(AssertThrowsInsteadOfTryCatchFailCheckSample::dontRaise);
    nonAnnotatedFunctionFN();
  }

  private void nonAnnotatedFunctionFN() {
    org.assertj.core.api.AssertionsForInterfaceTypes.fail("expected exception"); // FN
  }

  @org.junit.Test
  public void junit4AnnotationDontRaise() {
    try {
      fail("expected exception"); // TN - junit5 fail in junit4 test
    } catch (Exception _) {
      // test passed
    }
    try {
      org.junit.Assert.fail("expected exception"); // TN - junit4 fail in junit4 test
    } catch (Exception _) {
      // test passed
    }
  }

  private static void raise() {
    throw new IllegalStateException();
  }

  private static void dontRaise() {
    // do nothing
  }
}
