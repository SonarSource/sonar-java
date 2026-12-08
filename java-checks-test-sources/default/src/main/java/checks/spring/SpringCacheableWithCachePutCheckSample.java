package checks.spring;

import jakarta.annotation.Nullable;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import javax.transaction.Transactional;

public class SpringCacheableWithCachePutCheckSample {

  @Transactional
  @Cacheable

  @CachePut

  public void foo() {

  }

  @Cacheable
  public void goo() {
  }

  @CachePut
  public void zoo() {
  }

  @Cacheable

  @CachePut

  class CacheableAndCachePutClass {

  }

  @Cacheable

  @Component
  class CacheableClass {

    @CachePut

    public void foo() {

    }

  }

  @CachePut
  record Record(String name) {
    @Cacheable
    public String prettyName() {
      return "~" + name + "~";
    }
  }

  @CachePut
  class CachePutClass {

    @Cacheable
    @Nullable
    public String foo() {
      return null;
    }

  }

  @Cacheable
  enum CacheableEnum {
    FOO;

    @CachePut
    public CacheableEnum foo() {
      return FOO;
    }

  }

  @Component
  class NoCacheAnnotationClass {

    @Cacheable
    public void foo() {
    }

    @CachePut
    @Nullable
    public String bar() {
      return null;
    }

  }

  @Cacheable
  class OkCacheableClass {

  }

  @CachePut
  class OkCachePutClass {

  }

}
