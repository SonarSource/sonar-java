package checks.spring;

import javax.annotation.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;

@Configuration
public class AsyncMethodsOnConfigurationClassCheckSample {

  @Async

  // fix@qf1 {{Remove "@Async"}}

  public void asyncMethod() {
  }

  public void method() {
  }

  @Nullable
  @Async
  public void someMethod() {
  }

}

class NotAConfigurationClass {

  @Async
  public void asyncMethod() {
  }

}
