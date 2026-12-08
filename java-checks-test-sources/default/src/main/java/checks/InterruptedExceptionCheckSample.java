package checks;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.function.LongSupplier;

enum Level {
  WARN;
}
interface Log {
  void log(Level level, String s, Throwable e);
}

public class InterruptedExceptionCheckSample {
  static final Log LOGGER = null;

  public void run1 () {
    try {
      while (true) {
        if (LOGGER != null) throw new IOException("");
        throw new InterruptedException("");

      }
    }catch (java.io.IOException e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
    }catch (InterruptedException e) {

      LOGGER.log(Level.WARN, "Interrupted!", e);
    }
  }

  public void runUnknownSymbol () {
    try {
      while (true) {
        if (LOGGER != null) throw new IOException("");
        throw new InterruptedException("");
      }
    }catch (java.io.IOException e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
    }catch (InterruptedException e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
    }
  }

  public void catchUnionType () {
    try {
      while (true) {
        if (LOGGER != null) throw new IOException("");
        throw new InterruptedException("");
      }
    } catch (InterruptedException | java.io.IOException e) {

      LOGGER.log(Level.WARN, "Interrupted!", e);
    }
  }

  public void runInterrupted() {
    try {
      throw  new InterruptedException();
    } catch (InterruptedException e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
      // clean up state...
      Thread.currentThread().interrupt();
    }
    try {
      while (true) {
        throw  new InterruptedException();
        // do stuff
      }
    } catch (InterruptedException e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
      // clean up state...
      new Interruptable().interrupt();
    }
  }

  public Object getNextTask(BlockingQueue<Object> queue) {
    boolean interrupted = false;
    try {
      while (true) {
        try {
          return queue.take();
        } catch (InterruptedException e) {
          interrupted = true;
          // fall through and retry
        }
      }
    } finally {
      if (interrupted)
        Thread.currentThread().interrupt();
    }
  }

}

class Interruptable {
  static final Log LOGGER = null;

  void interrupt() {

  }

  private static void waitForNextExecution(Set<Runnable> running, LongSupplier waitTimeoutMillis) {
    try {
      Thread.sleep(waitTimeoutMillis.getAsLong());
    } catch (InterruptedException e) {
      cancelAllSubTasksAndInterrupt(running);
    }
  }

  private static void cancelAllSubTasksAndInterrupt(Set<Runnable> subTasks) {
    for (Runnable task : subTasks) {
      System.out.println("--- waitForNextExecution: Service interrupted. Cancel execution of task {}.");
    }
    Thread.currentThread().interrupt();
  }

  private static void waitForNextExecution1(Set<Runnable> running, LongSupplier waitTimeoutMillis) {
    try {
      Thread.sleep(waitTimeoutMillis.getAsLong());
    } catch (InterruptedException e) {
      cancelAllSubTasksAndInterrupt1(running);
    }
  }

  private static void cancelAllSubTasksAndInterrupt1(Set<Runnable> subTasks) {
    cancelAllSubTasksAndInterrupt2(subTasks);
  }

  private static void cancelAllSubTasksAndInterrupt2(Set<Runnable> subTasks) {
    cancelAllSubTasksAndInterrupt3(subTasks);
  }

  private static void cancelAllSubTasksAndInterrupt3(Set<Runnable> subTasks) {
    cancelAllSubTasksAndInterrupt4(subTasks);
    if (LOGGER != null )throw new RuntimeException();
  }

  private static void cancelAllSubTasksAndInterrupt4(Set<Runnable> subTasks) {
    for (Runnable task : subTasks) {
      System.out.println("--- waitForNextExecution: Service interrupted. Cancel execution of task {}.");
    }
    Thread.currentThread().interrupt();
  }

  public void catchGenericException() throws InterruptedException {
    try {
      throwsInterruptedException();

    } catch (Exception e) {

      LOGGER.log(Level.WARN, "Interrupted!", e);
    }

    try {
      throwsInterruptedException();

      throwsException();
    } catch (Exception e) {

      LOGGER.log(Level.WARN, "Interrupted!", e);
    }

    try {
      throwsInterruptedException();
    } catch (Throwable e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
    }

    try {
      throwsInterruptedException();
    } catch (Exception e) {
      Thread.currentThread().interrupt();
    }

    try {
      throwsInterruptedException();
    } catch (IllegalArgumentException e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
    }

    try {
      throwsException();
    } catch (Exception e) {
      LOGGER.log(Level.WARN, "Interrupted!", e);
    }
  }

  public void catchMultiplesException() throws InterruptedException {
    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (Exception e) {
      LOGGER.log(Level.WARN, "Something else!", e);
    }

    try {
      throwsInterruptedException();
    } catch (Exception e) {
      Thread.currentThread().interrupt();
    } catch (Throwable e) {
      LOGGER.log(Level.WARN, "Something else!", e);
    }

    try {
      throwsInterruptedException();
    } catch (Exception e) {
      LOGGER.log(Level.WARN, "Something else!", e);
    } catch (Throwable e) {
      Thread.currentThread().interrupt();
    }
  }

  public void throwNewInterruptedExceptionFromCatch() throws InterruptedException {
    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      throw new InterruptedException();
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      throw new CustomizedInterruptedException();
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      throw new RuntimeException();
    }
  }

  public void catchSubtypeOfInterruptedException() throws InterruptedException {
    try {
      throwsInterruptedException();
    } catch (CustomizedInterruptedException e) {
      throw new InterruptedException();
    }

    try {
      throwsInterruptedException();
    } catch (CustomizedInterruptedException e) {
      throw new CustomizedInterruptedException();
    }

    try {
      throwsInterruptedException();
    } catch (CustomizedInterruptedException e) {
      throw new RuntimeException();
    }
  }

  public void throwNewInterruptedExceptionFromFunction() throws InterruptedException {

    try {
      throwsInterruptedException();
    } catch (CustomizedInterruptedException e) {
      interruptByThrowingInterruptedExceptionL4();
    }

    try {
      throwsInterruptedException();
    } catch (CustomizedInterruptedException e) {
      interruptByThrowingInterruptedExceptionL3();
    }

    try {
      throwsInterruptedException();
    } catch (CustomizedInterruptedException e) {
      interruptByThrowingInterruptedExceptionL2();
    }

    try {
      throwsInterruptedException();
    } catch (CustomizedInterruptedException e) {
      interruptByThrowingInterruptedExceptionL1();
    }
  }

  public void throwNewCustomizedInterruptedExceptionFromFunction() throws InterruptedException {
    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      interruptByThrowingCustomizedInterruptedExceptionL4();
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      interruptByThrowingCustomizedInterruptedExceptionL3();
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      interruptByThrowingCustomizedInterruptedExceptionL2();
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      interruptByThrowingCustomizedInterruptedExceptionL1();
    }
  }

  public void rethrowSameException() throws InterruptedException {
    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      doSomething();
      throw e;
    }

    RuntimeException re = new RuntimeException();
    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      doSomething();
      throw re;
    }

    InterruptedException ie = new InterruptedException();
    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      throw ie;
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      doSomething();
      throw getRuntimeException();
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      throw getInterruptedException();
    }
  }

  public void cutControlFlow() throws InterruptedException {
    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {

      Object instance = new Object() {
        void foo() {
          Thread.currentThread().interrupt();
        }

        void bar() throws InterruptedException {
          throw new InterruptedException();
        }
      };
    }

    try {
      throwsInterruptedException();
    } catch (InterruptedException e) {
      Runnable foo = () -> Thread.currentThread().interrupt();
      Action bar = () -> {
        throw new InterruptedException();
      };
    }
  }

  public void throwExceptionInTryDirectly() throws InterruptedException {
    try {
      throw new RuntimeException();
    } catch (Exception e) {
    }

    try {
      throw new InterruptedException();
    } catch (Exception e) {
    }

    try {
      InterruptedException ie = new InterruptedException();
      throw ie;
    } catch (Exception e) {
    }

    try {
      throw getInterruptedException();
    } catch (Exception e) {
    }
  }

  void falsePositivesSonarjava4406() {
    try {
      try {
        throwsInterruptedException();
      } catch (InterruptedException ie) {
      }
    } catch (Exception e) {
    }

    try {
      try {
        throwsInterruptedException();
      } catch (InterruptedException ie) {
        Thread.currentThread().interrupt();
      }
    } catch (Exception e) {
    }

    try {
      try {
        throwsInterruptedException();
      } catch (InterruptedException ie) {
        throw new InterruptedException();
      }
    } catch (Exception e) {
    }

    try {
      try {
        throwsInterruptedException();
      } catch (InterruptedException ie) {
        throw new InterruptedException();
      }
    } catch (InterruptedException e) {
    }

    try {
      try {
        throwsInterruptedException();
      } catch (RuntimeException ie) {
      }
    } catch (Exception e) {
    }

  }

  public void throwInterruptedExceptionFromResourceList() throws InterruptedException {
    try {
      try(AutoCloseable autocloseable = getAutoCloseableThrowsInterruptedException()) {
        doSomething();
      } catch (IOException ie) {
        doSomething();
      }
    } catch (Exception e) {
    }
  }

  public void throwInterruptedExceptionWithinThrowStatement() throws InterruptedException {
    try {
      throw getRuntimeExceptionThrowsInterruptedException();
    } catch (Exception e) {
    }
  }


  public void catchUnionType1() throws IOException, InterruptedException {
    try {
      getRuntimeExceptionThrowsInterruptedException();
      getRuntimeExceptionThrowsIOException();
    } catch (InterruptedException | IOException e) {
      doSomething();
      throw e;
    }
  }

  private AutoCloseable getAutoCloseableThrowsInterruptedException() throws InterruptedException {
    throw getInterruptedException();
  }

  private RuntimeException getRuntimeExceptionThrowsInterruptedException() throws InterruptedException {
    throw getInterruptedException();
  }
  private RuntimeException getRuntimeExceptionThrowsIOException() throws IOException {
    throw new IOException();
  }

  @FunctionalInterface
  public interface Action {
    void action() throws InterruptedException;
  }

  private static RuntimeException getRuntimeException() {
    return new RuntimeException();
  }

  private static InterruptedException getInterruptedException() {
    return new InterruptedException();
  }

  private static void doSomething() {
  }

  private static void interruptByThrowingInterruptedExceptionL1() throws InterruptedException {
    interruptByThrowingInterruptedExceptionL2();
  }

  private static void interruptByThrowingInterruptedExceptionL2() throws InterruptedException {
    interruptByThrowingInterruptedExceptionL3();
  }

  private static void interruptByThrowingInterruptedExceptionL3() throws InterruptedException {
    interruptByThrowingInterruptedExceptionL4();
  }

  private static void interruptByThrowingInterruptedExceptionL4() throws InterruptedException {
    throw new InterruptedException();
  }

  private static void interruptByThrowingCustomizedInterruptedExceptionL1() throws InterruptedException {
    interruptByThrowingCustomizedInterruptedExceptionL2();
  }

  private static void interruptByThrowingCustomizedInterruptedExceptionL2() throws InterruptedException {
    interruptByThrowingCustomizedInterruptedExceptionL3();
  }

  private static void interruptByThrowingCustomizedInterruptedExceptionL3() throws InterruptedException {
    interruptByThrowingCustomizedInterruptedExceptionL4();
  }

  private static void interruptByThrowingCustomizedInterruptedExceptionL4() throws InterruptedException {
    throw new CustomizedInterruptedException();
  }

  public static void throwsException() throws Exception {
    throw new Exception();
  }

  public static void throwsInterruptedException() throws InterruptedException {
    throw new InterruptedException();
  }

  private static class CustomizedInterruptedException extends InterruptedException {
  }

}
