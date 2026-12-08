package checks;

import io.quarkus.cache.CacheResult;

public class QuarkusCacheResultOnVoidMethodCheckSample {

  @CacheResult(cacheName = "my-cache")
  public void processData(UnknownType key) {
  }

  @CacheResult(cacheName = "my-cache")
  public UnknownType getData(String key) {
  }

  @CacheResult(cacheName = "my-cache")
  public unknownReturnType computeValue(String input) {
  }

  public void methodWithoutAnnotation(UnknownType param) {
  }
}
