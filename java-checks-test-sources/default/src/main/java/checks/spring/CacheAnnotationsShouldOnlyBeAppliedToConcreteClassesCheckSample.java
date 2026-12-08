package checks.spring;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.Repository;

public class CacheAnnotationsShouldOnlyBeAppliedToConcreteClassesCheckSample {

  @Cacheable("aCache")
  public interface InterfaceCacheable {
    @Cacheable("aCache")

    String getData(String id);
  }


  @Cacheable("aCache")
  abstract class AbstractClassCacheable {
    @Cacheable("aCache")
    String getData(String id){return "";}
  }

  @Cacheable("aCache")
  class ClassCacheable {
    @Cacheable("aCache")
    String getData(String id){return "";}
  }


  @Cacheable("aCache")
  record RecordCacheable() {
    @Cacheable("aCache")
    String getData(String id){return "";}
  }

  @Cacheable("aCache")
  enum EnumCacheable {
    FOO;
    @Cacheable("aCache")
    String getData(String id){return "";}
  }

  @Cacheable("aCache") // here we apply it on an annotation and not an interface. There is no problem.
  @interface MyAnnotation {}

  @CacheConfig
  public interface InterfaceCacheConfig { }

  @CacheConfig
  class ClassCacheConfig { }

  @CachePut("aCache")
  public interface InterfaceCachePut {
    @CachePut("aCache")
    String getData(String id);
  }

  @CachePut("aCache")
  class ClassCachePut {
    @CachePut("aCache")
    String getData(String id){return "";}
  }

  @CacheEvict("aCache")
  public interface InterfaceCacheEvict {
    @CacheEvict("aCache")
    String getData(String id);
  }

  @CacheEvict("aCache")
  class ClassCacheEvict {
    @CacheEvict("aCache")
    String getData(String id){return "";}
  }

  @Caching
  public interface InterfaceCaching {
    @Caching
    String getData(String id);
  }

  @Caching
  class ClassCaching {
    @Caching
    String getData(String id){return "";}
  }

  interface MyRepository extends Repository<Integer, Integer> {
    @Cacheable("aCache")
    // repositories don't work at all
    Integer findById(Integer id);

    @CachePut("aCache")
    Integer findByIdCachePut(Integer id);

    @CacheEvict("aCache")
    Integer findByIdCacheEvict(Integer id);

    @org.springframework.cache.annotation.Cacheable("aCache")
    Integer fullyQualifiedCache(Integer i);
  }

  public interface MyCrudRepository extends CrudRepository<Integer, Integer> {
    @CachePut("aCache")
    Integer findByIdCachePut(Integer id);

    @CacheEvict("aCache")
    Integer findByIdCacheEvict(Integer id);

    @org.springframework.cache.annotation.Cacheable("aCache")
    Integer fullyQualifiedCache(Integer i);
  }
}
