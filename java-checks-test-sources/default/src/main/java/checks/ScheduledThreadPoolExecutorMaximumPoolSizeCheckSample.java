package checks;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;

class ScheduledThreadPoolExecutorMaximumPoolSizeCheckSample {

  void directCall() {
    ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(5);
    executor.setMaximumPoolSize(10);

  }

  void afterOtherConfig() {
    ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(5);
    executor.setCorePoolSize(8);
    executor.setMaximumPoolSize(10);

  }

  void variableArgument() {
    int maxSize = 20;
    ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(5);
    executor.setMaximumPoolSize(maxSize);

  }

  ScheduledThreadPoolExecutor createPool() {
    return new ScheduledThreadPoolExecutor(5);
  }

  void methodReturnedInstance() {
    createPool().setMaximumPoolSize(10);

  }

  void onSubtype() {
    CustomScheduledExecutor custom = new CustomScheduledExecutor(5);
    custom.setMaximumPoolSize(10);

  }



  void setCorePoolSizeOnScheduled() {
    ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(5);
    executor.setCorePoolSize(10);
  }

  void setMaximumPoolSizeOnThreadPoolExecutor() {
    ThreadPoolExecutor executor = new ThreadPoolExecutor(5, 10, 60L,
      java.util.concurrent.TimeUnit.SECONDS,
      new java.util.concurrent.LinkedBlockingQueue<>());
    executor.setMaximumPoolSize(20);
  }

  void otherConfigOnScheduled() {
    ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(5);
    executor.setKeepAliveTime(60L, java.util.concurrent.TimeUnit.SECONDS);
    executor.allowCoreThreadTimeOut(true);
  }

  static class CustomScheduledExecutor extends ScheduledThreadPoolExecutor {
    CustomScheduledExecutor(int corePoolSize) {
      super(corePoolSize);
    }
  }
}
