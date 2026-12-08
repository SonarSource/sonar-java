package checks;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.security.PrivilegedActionException;

public class RawExceptionCheckSample {


  public String wrapsDirectDerivedCheckedExceptionCause1() {
    try {
      return readPrivilegedValue();
    } catch (PrivilegedActionException e) {
      throw new RuntimeException("Failed to read", e.getCause());
    }
  }

  public void throwsThrowable() throws Throwable {

    throw new Throwable();
  }

  public void methodThrowingThrowable() throws Throwable {
    throwingExceptionMethod1();
  }

  private void throwingExceptionMethod1() throws Throwable {

  }

  private void throwingExceptionMethod2() throws java.lang.Throwable {

  }

  public void throwsError() {
    throw new Error();

  }

  public void throwsException() throws Exception {
    throw new Exception();
  }

  public void throwsRuntimeException() {
    throw new RuntimeException();
  }

  public String wrapsSpecificCheckedException() {
    try {
      return readFromBlockingSource();
    } catch (IOException | InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  public String wrapsSpecificCheckedExceptionWithMessage() {
    try {
      return readFromBlockingSource();
    } catch (IOException e) {
      throw new RuntimeException("Failed to read", e);
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  public String wrapsDirectDerivedCheckedExceptionCause() {
    try {
      return readPrivilegedValue();
    } catch (PrivilegedActionException e) {
      throw new RuntimeException("Failed to read", e.getCause());
    }
  }

  public String wrapsLocalDerivedCheckedExceptionCause() {
    try {
      return invokeReflectively();
    } catch (InvocationTargetException e) {
      Throwable target = e.getTargetException();
      throw new Error("Failed to invoke", target);
    }
  }

  public String wrapsUncheckedException() {
    try {
      return readFromBlockingSource();
    } catch (IllegalStateException e) {
      throw new RuntimeException(e);
    } catch (IOException | InterruptedException e) {
      return "";
    }
  }

  public String wrapsCheckedExceptionWithoutCause() {
    try {
      return readFromBlockingSource();
    } catch (IOException e) {
      throw new RuntimeException("Failed to read");
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  private String readFromBlockingSource() throws IOException, InterruptedException {
    return "";
  }

  private String readPrivilegedValue() throws PrivilegedActionException {
    return "";
  }

  private String invokeReflectively() throws InvocationTargetException {
    return "";
  }

  public void throwsCustom() throws MyOtherException {
    throw new MyException();
  }

  class MyException extends RuntimeException {
  }

  class MyOtherException extends Exception {
  }

  public void throwsValue() {
    throw create();
  }

  public RuntimeException create() {
    return new RuntimeException();
  }

  public void exception() {
    try {
      throwsException();
    } catch (Exception e) {
      if (e instanceof RuntimeException) {
        throw (RuntimeException) e;
      }
    }
  }

  public RawExceptionCheckSample() throws
     Throwable,
     Error,
     Exception {
     throw new
         Throwable();

     }

  @Deprecated
  public void throwsException2() throws Exception {
  }

  private class Nested {
    Nested() throws Exception {
      throwsException();
    }
  }

  void forcedException() throws Exception {
    new Nested();
  }
}
class SubClass extends RawExceptionCheckSample {

  public SubClass() throws Error,
    Throwable,
    Exception {
    super();
  }

  @Override
  public void throwsException() throws Exception {
    super.throwsException();
  }

  @Override
  @Deprecated
  public void throwsException2() throws Exception {
  }

  public static void main(String[] args) throws Exception { //should not raise issue SONARJAVA-671
  }

  void main() throws Exception {
  }
}
