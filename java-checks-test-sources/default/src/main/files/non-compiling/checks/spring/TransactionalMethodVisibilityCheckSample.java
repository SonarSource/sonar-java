package checks;

import org.springframework.transaction.annotation.Transactional;

class TransactionalMethodVisibilityCheckSample {
  // Cannot compile because a Transactional method should be overridable
  @org.springframework.transaction.annotation.Transactional
  private void privateTransactionalMethod() {}


  // Cannot compile because a Transactional method should be overridable
  @Transactional
  private void privateTransactionalMethodWithImportBasedAnnotation() {}

  @org.xxx.Transactional
  private void privateMethodWithNonSpringAnnotation() {}
  
}
