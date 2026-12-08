package checks;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RunnableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class VirtualThreadNotSynchronizedCheckSample {

  void smoketest() {
    Thread.startVirtualThread(() -> {

      synchronized(this) {

        System.out.println();
      }
    });
  }

  void runnableToCheckForSynchronized() {
    Thread.startVirtualThread(() -> synchronizedMethod());
    Thread.ofVirtual().start(() -> synchronizedMethod());
    Thread.ofVirtual().unstarted(() -> synchronizedMethod());

    Thread.Builder builderToCheck = Thread.ofVirtual(); // Secondary
    builderToCheck.start(() -> synchronizedMethod());

    Executors.newVirtualThreadPerTaskExecutor().execute(() -> synchronizedMethod());

    ExecutorService executorToCheck = Executors.newVirtualThreadPerTaskExecutor();
    executorToCheck.execute(() -> synchronizedMethod());
    executorToCheck.submit(() -> synchronizedMethod());
    executorToCheck.submit(() -> synchronizedMethodForCallable());
    executorToCheck.submit(() -> synchronizedMethod(), 42);
  }

  void runnableNotToCheckForSynchronized(){
    Thread.ofPlatform().start(() -> synchronizedMethod());
    Thread.ofPlatform().unstarted(() -> synchronizedMethod());

    Thread.Builder builderNotToCheck = Thread.ofPlatform();
    builderNotToCheck.start(() -> synchronizedMethod());

    Executors.newSingleThreadExecutor().execute(() -> synchronizedMethod());
    ExecutorService executorNotToCheck = Executors.newCachedThreadPool();
    executorNotToCheck.execute(() -> synchronizedMethod());
    executorNotToCheck.submit(() -> synchronizedMethod());
    executorNotToCheck.submit(() -> synchronizedMethodForCallable());
    executorNotToCheck.submit(() -> synchronizedMethod(), 42);
  }

  void runnableToCheckForSynchronized(Thread.Builder.OfVirtual builderToCheck) {
    builderToCheck.start(() -> synchronizedMethod());
  }

  void runnableNotToCheckForSynchronized(Thread.Builder.OfPlatform builderNotToCheck) {
    builderNotToCheck.start(() -> synchronizedMethod());
  }

  void runnableNotToCheckForSynchronized(Thread.Builder builderNotToCheck) {
    builderNotToCheck.start(() -> synchronizedMethod());
  }

  private synchronized void synchronizedMethod() {}
  private synchronized int synchronizedMethodForCallable() { return 42; }

  private void nonSynchronizedMethod() {}

  private void methodWithSynchronizedBlock() {
    synchronized (this) {}

  }

  private void methodInvokingSynchronizedBlockL2() {
    // recursive calls must not break analysis
    methodInvokingSynchronizedBlockL4();
    // actual call of a method with synchronized block
    methodWithSynchronizedBlock();
  }

  private void methodInvokingSynchronizedBlockL3() {
    methodInvokingSynchronizedBlockL2();
  }

  private void methodInvokingSynchronizedBlockL4() {
    methodInvokingSynchronizedBlockL3();
  }

  void testPropagationOfSynchronizedAttribute(boolean condition) {
    Thread.startVirtualThread(() -> {
      synchronizedMethod();
    });

    Thread.startVirtualThread(() -> {
      nonSynchronizedMethod();
    });

    Thread.startVirtualThread(() -> {

      methodWithSynchronizedBlock();
    });

    Thread.startVirtualThread(() -> {
      if (condition) {
        System.out.println();
        synchronized (this) {
          System.out.println();
        }
      }
    });

    Thread.startVirtualThread(() -> {
      if (condition) {
        System.out.println();
        methodWithSynchronizedBlock();
      }
    });

    Thread.startVirtualThread(() -> {
      if (condition) {
        System.out.println();
        nonSynchronizedMethod();
      }
    });

    Thread.startVirtualThread(() -> {

      methodInvokingSynchronizedBlockL4();
    });
  }

  void increaseCoverageNoVariableTree() {
    builderNotToCheck.start(() -> synchronizedMethod());
    executorNotToCheck.execute(() -> synchronizedMethod());
  }

  private ExecutorService executorNotToCheck;
  private Thread.Builder builderNotToCheck;

  void increaseCoverageVariableWithoutInitializer() {
    Thread.Builder builderToCheck;
    builderToCheck = Thread.ofVirtual();
    builderToCheck.start(() -> synchronizedMethod());
  }

  void increaseCoverageSynchronizedAttributeAlreadyFound() {
    Thread.startVirtualThread(() -> {
      synchronized(this) {}
      synchronized(this) {}
      synchronizedMethod();
    });
  }

  void increaseCoverageMethodHasNoBlock(Fooable fooable) {
    Thread.startVirtualThread(() -> {
      fooable.foo();
    });
  }

  interface Fooable {
    void foo();
  }

  public static abstract class DefaultThreadPoolExecutor extends ThreadPoolExecutor {
    protected DefaultThreadPoolExecutor() {
      super(2,4,20,TimeUnit.SECONDS, null);
    }
    void submit(RunnableFuture<Void> runnableFuture) {
      execute( runnableFuture );
    }
  }

}
