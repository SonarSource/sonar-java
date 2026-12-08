package checks;

import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import java.util.List;
import java.util.Optional;

public class QuarkusCacheResultOnVoidMethodCheckSample {

  @CacheResult(cacheName = "my-cache")

  public void processData(String key) {
  }

  @CacheResult(cacheName = "calc-cache", lockTimeout = 1000)
  public void performCalculation(String input) {
  }

  @CacheResult(cacheName = "cache")
  void packagePrivateVoid(String data) {
  }

  @CacheResult(cacheName = "cache")
  protected void protectedVoid() {
  }

  @CacheResult(cacheName = "cache")
  private void privateVoid(int value) {
  }

  @CacheResult(cacheName = "my-cache")
  public String getData(String key) {
    return "result-" + key;
  }

  @CacheResult(cacheName = "user-cache")
  public User getUser(Long userId) {
    return new User();
  }

  @CacheResult(cacheName = "int-cache")
  public Integer calculate(String input) {
    return input.length();
  }

  @CacheResult(cacheName = "optional-cache")
  public Optional<String> findValue(String key) {
    return Optional.empty();
  }

  @CacheResult(cacheName = "list-cache")
  public List<String> getList(String item) {
    return List.of(item);
  }

  @CacheResult(cacheName = "array-cache")
  public String[] getArray() {
    return new String[]{"a", "b"};
  }

  public void voidMethodNoAnnotation(String key) {
  }

  @CacheInvalidate(cacheName = "my-cache")
  public void invalidateCache(String key) {
  }

  @CacheInvalidateAll(cacheName = "my-cache")
  public void clearCache() {
  }

  public String methodNoAnnotation(String input) {
    return input;
  }

  private static class User {
  }
}
