package checks.tests;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OneExpectedCheckedExceptionCheckSample {

  private final Class<IOException> myException = IOException.class;
  private final Executable exec = () -> throwIOException2(throwIOException(1));

  @Test
  public void testG() {
    // Do you expect g() or f() throwing the exception?
    assertThrows(IOException.class, () -> throwIOException2(throwIOException(1)) );
    assertThrows(IOException.class, () -> throwIOException2(throwIOException(1)), "Message");
    assertThrows(IOException.class, () -> throwIOException2(throwIOException(1)), () -> "message");
    assertThrows(IOException.class, () -> {
        if (throwIOException2(1) ==
          throwIOException(1)) {}
      } );
    assertThrows(IOException.class, () ->

      new ThrowingIOException(

        throwIOException(1)

      ) );
    org.junit.Assert.assertThrows(IOException.class, () -> throwIOException2(throwIOException(1)) );
    org.junit.Assert.assertThrows("Message", IOException.class, () -> throwIOException2(throwIOException(1)) );
    assertThrows(Exception.class, () -> throwException(throwIOException(1)) );
    assertThrows(Exception.class, () -> throwIOAndOtherException(throwIOException(1)) );

    assertThrows(Exception.class, () -> throwIOAndOtherException(1) );
    assertThrows(IOException.class, () -> throwIOException(1));
    assertThrows(IOException.class, () -> new ThrowingNothing(throwIOException(1)));
    assertThrows(IOException.class, () -> throwNothing(throwIOException2(1)));
    assertThrows(IOException.class, () -> throwIOException(throwException(1)));
    assertThrows(IllegalStateException.class, () -> {throwRuntimeException();throwRuntimeException();});

    assertThrows(myException, () -> throwIOException2(throwIOException(1)));
    assertThrows(this.myException, () -> throwIOException2(throwIOException(1)));
    assertThrows(IOException.class, exec);
    assertThrows(IOException.class, exec);
    assertEquals(IOException.class, (Executable)(() -> throwIOException2(throwIOException(1))) );
  }

  @Test
  public void testGTryCatchIdiom() {
    try {

      throwIOException2(

        throwIOException(1)

      );
      Assert.fail("Expected an IOException to be thrown");
    } catch (IOException e) {
      // Test exception message...
    }

    try {
      throwIOException2(throwIOException(1));
      Assert.fail("Expected an IOException to be thrown");
    } catch (IllegalStateException e) { // IllegalStateException is a RuntimeException
    } catch (IOException e) {
    }

    try {
      throwIOException2(1);
      throwExecutionException(1);
      Assert.fail("Expected an IOException to be thrown");
    } catch (IOException e) {
    } catch (ExecutionException e) {
    }

    try {
      throwIOException(throwException(1));
      org.junit.jupiter.api.Assertions.fail();
    } catch (Exception e) {
      // Test exception message...
    }

    try {
      throwIOException(throwException(1));
      org.assertj.core.api.Assertions.fail("Exception expected");
    } catch (Exception e) {
      // Test exception message...
    }

    try {
      throwIOException(throwException(1));
      org.assertj.core.api.Assertions.failBecauseExceptionWasNotThrown(Exception.class);
    } catch (Exception e) {
      // Test exception message...
    }

    try {
      throwNothing(throwIOException2(1));
      Assert.fail("Expected an IOException to be thrown");
    } catch (IOException e) {
      // Test exception message...
    }

    try {
      throwRuntimeException();
      throwRuntimeException();
      Assert.fail("Expected an IOException to be thrown");
    } catch (IllegalStateException e) { // IllegalStateException is a RuntimeException
    }

    try {
      throwError();
      throwError();
      Assert.fail("Expected an IOException to be thrown");
    } catch (Error e) { // Error not checked
    }

    try {
      throwIOException2(throwIOException(1));
    } catch (IOException e) {
    }

    try {
      throwIOException2(throwIOException(1));
      boolean fail = true;
    } catch (IOException e) {
    }

    try {
      throwIOException2(throwIOException(1));
      boolean fail;
      fail = true;
    } catch (IOException e) {
    }

    try {
      // Empty
    } catch (IllegalStateException e) {
    }

    try {
      throwIOException(1);
      class Nested {
        void f() throws IOException {
          throwIOException2(1);
        }
      }
      assertNull((Executable)(() -> throwIOException2(throwIOException(1))));
      Assert.fail("Expected an IOException to be thrown");
    } catch (IOException e) {
    }
  }

  @Test
  public void test_AssertJ() {

    Throwable thrown = org.assertj.core.api.Assertions
      .catchThrowableOfType(

      () -> throwIOException2(

        throwIOException(1)),

      IOException.class);
    org.assertj.core.api.Assertions.assertThat(thrown).hasMessage("error");

    org.assertj.core.api.Assertions
      .assertThatThrownBy(() -> throwIOException2(throwIOException(1)))
      .as("description")
      .isInstanceOf(IOException.class);

    org.assertj.core.api.Assertions
      .assertThatThrownBy(() -> throwIOException2(throwIOException(1)))
      .isInstanceOf(IllegalStateException.class);

    org.assertj.core.api.Assertions
      .assertThatThrownBy(() -> throwIOException2(throwIOException(1)))
      .isExactlyInstanceOf(IOException.class);

    org.assertj.core.api.Assertions
      .assertThatThrownBy(() -> throwIOException2(throwIOException(1)))
      .isOfAnyClassIn(IndexOutOfBoundsException.class, IOException.class);

    org.assertj.core.api.Assertions
      .assertThatThrownBy(() -> throwIOException2(throwIOException(1)))
      .isInstanceOfAny(IOException.class);

    org.assertj.core.api.Assertions
      .assertThatThrownBy(() -> throwIOException2(throwIOException(1)))
      .isInstanceOfAny();

    assertThatExceptionOfType(IOException.class)
      .isThrownBy(() -> throwIOException2(throwIOException(1)));

    org.assertj.core.api.Assertions
      .assertThatCode(() -> throwIOException2(throwIOException(1)))
      .isInstanceOf(IOException.class);

    thrown = org.assertj.core.api.Assertions
      .catchThrowable(() -> throwIOException2(throwIOException(1))); // false-negative, it's complex to find the expected exception type
    org.assertj.core.api.Assertions.assertThat(thrown).isInstanceOf(IOException.class);
  }

  int throwIOException(int x) throws IOException {
    return x;
  }

  int throwIOException2(int x) throws IOException {
    return x;
  }

  int throwExecutionException(int x) throws ExecutionException {
    return x;
  }

  int throwIOAndOtherException(int x) throws IOException, ExecutionException {
    return x;
  }

  int throwNothing(int x) {
    return x;
  }

  int throwException(int x) throws Exception {
    return x;
  }

  void throwRuntimeException() throws IllegalStateException {
  }

  void throwError() throws Error { // Error are unchecked
    throw new Error();
  }

  class ThrowingIOException {
    ThrowingIOException(int i) throws IOException {

    }
  }

  class ThrowingNothing {
    ThrowingNothing(int i) {

    }
  }
}
