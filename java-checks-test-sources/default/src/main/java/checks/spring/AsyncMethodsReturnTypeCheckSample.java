package checks.spring;

import com.google.common.util.concurrent.ListenableFuture;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import org.springframework.scheduling.annotation.Async;

public class AsyncMethodsReturnTypeCheckSample {
  @Async
  String asyncString() {

    return null;
  }

  @Async
  int asyncInt() {
    return 0;
  }

  @Async
  void asyncVoid() {
  }

  @Async
  Future<String> asyncFutureString() {
    return null;
  }

  @Async
  ListenableFuture<String> asyncListenableFutureString() {
    return null;
  }

  @Async
  CompletableFuture<String> asyncCompletableFutureString() {
    return null;
  }

  String synchronousMethod() {
    return null;
  }

  @Async
  <T> T generic() {
    return null;
  }

  @Async
  <T extends URL> T genericExtNotFuture() {
    return null;
  }

  @Async
  <T extends Future<?>> T genericExtFuture() {
    return null;
  }

  @Async
  <T extends CompletableFuture<?>> T genericExtCompletableFuture() {
    return null;
  }
}

class MyTypeOfList<T> extends ArrayList<T> {
  @Async
  T doSomething(int unused) {
    return null;
  }
}

class MyTypeOfListExtFuture<T extends Future<?>> extends ArrayList<T> {
  @Async
  T doSomething(int unused) {
    return null;
  }
}
