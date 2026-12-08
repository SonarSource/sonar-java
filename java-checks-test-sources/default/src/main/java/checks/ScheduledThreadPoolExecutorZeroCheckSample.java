package checks;

import java.util.concurrent.ScheduledThreadPoolExecutor;

class ScheduledThreadPoolExecutorZeroCheckSample {
  private static final int POOL_SIZE = 42;
  public void foo() {
    ScheduledThreadPoolExecutor stpe1 = new ScheduledThreadPoolExecutor(0);

    ScheduledThreadPoolExecutor stpe2 = new ScheduledThreadPoolExecutor(POOL_SIZE);
    stpe2.setCorePoolSize(0);

    stpe2.setCorePoolSize(12);
  }
}
