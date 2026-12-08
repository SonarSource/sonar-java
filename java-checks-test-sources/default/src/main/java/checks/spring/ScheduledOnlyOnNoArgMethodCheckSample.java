package checks.spring;

import org.springframework.scheduling.annotation.Scheduled;

public class ScheduledOnlyOnNoArgMethodCheckSample {
  @Scheduled(fixedDelay = 5000)
  public void noArg() {
  }

  @Scheduled(fixedDelay = 5000)

  public void oneArg(int i) {

  }

  @Scheduled(fixedDelay = 5000)

  public static void oneArgStatic(int i) {

  }

  @Scheduled(cron = "*/5 * * * * MON-FRI")

  public void oneArgCron(int i) {

  }

  @Deprecated
  @Scheduled(fixedDelay = 5000)

  public int twoArgAndReturnType(int i, int j) {

    return 0;
  }

  @Scheduled(fixedDelay = 5000)

  @Scheduled(fixedDelay = 20000)

  public void repeated(int i) {

  }

  public int noAnnotation() {
    return -1;
  }

  public int noAnnotationWithArgs(Integer a, Double b) {
    return -1;
  }
}
