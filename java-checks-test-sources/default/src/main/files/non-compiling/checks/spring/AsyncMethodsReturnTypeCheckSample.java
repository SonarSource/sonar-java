package checks.spring;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import org.springframework.scheduling.annotation.Async;

public class AsyncMethodsReturnTypeCheckSample {

  @Async
  public CompletableFuture<Data> unknownTypeArg() {
    return CompletableFuture.completedFuture(new Data());
  }

  @Async
  public void voidType() {
    return;
  }

  @Async
  public CompletableFuture<Integer> futureSubtype() {
    return CompletableFuture.completedFuture(42);
  }

  @Async
  public Data unknownType() {
    return new Data();
  }

  @Async
  public Integer builtinType() {

    return 42;
  }

}
