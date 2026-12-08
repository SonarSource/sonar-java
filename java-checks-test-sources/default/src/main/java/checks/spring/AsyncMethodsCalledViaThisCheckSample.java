package checks.spring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AsyncMethodsCalledViaThisCheckSample {

  @Autowired
  private AsyncMethodsCalledViaThisCheckSample self;

  @Async
  void asyncMethod() {
  }

  @Transactional
  public void transactionalMethod() {
  }

  @Cacheable
  public void cacheableMethod() {
  }

  void normal() {
  }

  void asyncNoncompliant1() {
    asyncMethod();

  }

  void asyncNoncompliant2() {
    this.asyncMethod();
  }

  void asyncCompliant1() {
    self.asyncMethod();
  }

  void transactionalNoncompliant1() {
    transactionalMethod();
  }

  void transactionalNoncompliant2() {
    this.transactionalMethod();
  }

  void transactionalCompliant1() {
    self.transactionalMethod();
  }

  void cacheableNoncompliant1() {
    cacheableMethod();
  }

  void cacheableNoncompliant2() {
    this.cacheableMethod();
  }

  void cacheableCompliant() {
    self.cacheableMethod();
  }

  void compliant() {
    normal();
  }
}
