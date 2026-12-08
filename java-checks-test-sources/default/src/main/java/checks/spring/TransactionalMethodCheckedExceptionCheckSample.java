package checks.spring;

import java.io.IOException;
import java.sql.SQLException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import static org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// Composed/meta-annotation for testing
@Retention(RetentionPolicy.RUNTIME)
@Transactional
@interface MyTransactional {
}

class Order {}
class NotificationException extends Exception {}
class CustomCheckedException extends Exception {}

public class TransactionalMethodCheckedExceptionCheckSample {

  @Transactional
  public void processOrder(Order order) throws IOException, SQLException {

  // fix@qf1 {{Add rollbackFor attribute}}

  // fix@qf2 {{Add rollbackFor = Exception.class}}

  }

  @Transactional
  public void importData() throws Exception {

  // fix@qf3 {{Add rollbackFor = Exception.class}}

  }

  @Transactional(timeout = 30)
  public void withOtherAttributes() throws SQLException {

  }

  @Transactional
  public void customException() throws CustomCheckedException {

  // fix@qf7 {{Add rollbackFor attribute}}

  // fix@qf8 {{Add rollbackFor = Exception.class}}

  }

  @Transactional
  public void mixedExceptions() throws IOException, RuntimeException {

  // fix@qf9 {{Add rollbackFor attribute}}

  // fix@qf10 {{Add rollbackFor = Exception.class}}

  }

  @Transactional(rollbackFor = IOException.class)
  public void withRollbackFor() throws IOException {
  }

  @Transactional(rollbackFor = {IOException.class, SQLException.class})
  public void withMultipleRollbackFor() throws IOException, SQLException {
  }

  @Transactional(rollbackFor = Exception.class)
  public void rollbackForAll() throws Exception {
  }

  @Transactional(noRollbackFor = NotificationException.class)
  public void withNoRollbackFor() throws NotificationException {
  }

  @Transactional(rollbackFor = Exception.class, noRollbackFor = NotificationException.class)
  public void withBoth() throws Exception {
  }

  @Transactional(rollbackForClassName = "java.io.IOException")
  public void rollbackForClassName() throws IOException {
  }

  @Transactional(noRollbackForClassName = "checks.spring.NotificationException")
  public void noRollbackForClassName() throws NotificationException {
  }

  @Transactional
  public void noExceptions() {
  }

  @Transactional
  public void uncheckedOnly() throws RuntimeException {
  }

  public void noAnnotation() throws IOException {
  }

  @Transactional(rollbackFor = Exception.class)
  static class ClassLevelConfig {
    public void inherited() throws IOException {
    }
  }

  @Transactional
  static class ClassLevelNoConfig {
    public void noConfig() throws IOException {
    }

    public void saveOrder() throws IOException {

    }

    public void deleteRecord() throws IOException {

    }

    public void updateStatus() throws IOException {

    }

    public void persistEntity() throws IOException {

    }

    public void mergeData() throws IOException {

    }

    public void flushChanges() throws IOException {

    }

    public void insertRecord() throws IOException {

    }

    public void createEntity() throws IOException {
    }

    public void removeItem() throws IOException {
    }

    public void storeData() throws IOException {
    }

    public void executeUpdate() throws IOException {
    }

    public void save() throws IOException {

    }

    public void readData() throws IOException {
    }

    public void savedSearch() throws IOException {
    }

    public void persisted() throws IOException {
    }

    public void deletes() throws IOException {
    }

    @Transactional(rollbackFor = IOException.class)
    public void methodOverrides() throws IOException {
    }
  }

  @Transactional
  public void errorNotChecked() throws Error {
  }

  @org.springframework.transaction.annotation.Transactional
  public void fullyQualified() throws IOException {

  // fix@qf13 {{Add rollbackFor attribute}}

  // fix@qf14 {{Add rollbackFor = Exception.class}}

  }

  @Transactional(rollbackFor = IOException.class)
  public void partialConfig() throws SQLException {
  }

  @Transactional(value = "txManager")
  public void withValueAttribute() throws IOException {

  }

  // Test nested structure to ensure parent traversal works
  static class OuterClass {
    @Transactional
    static class InnerClassWithAnnotation {
      public void nestedMethod() throws IOException {
      }

      public void saveNestedEntity() throws IOException {

      }
    }

    static class InnerClassNoAnnotation {
      public void nestedMethodNoAnnotation() throws IOException {
        // No @Transactional at any level, so no issue
      }
    }
  }

  @Transactional
  interface TransactionalInterface {
    void interfaceMethod() throws IOException;

    void saveEntity() throws IOException;

  }

  // Test meta-annotated (composed) annotation
  @MyTransactional
  public void metaAnnotated() throws IOException {

  }

  // Test annotation with value attribute (transaction manager name)
  @Transactional("txManager")
  public void valueShorthand() throws IOException {

    // Has value attribute but no rollback configuration
  }

  // @Transactional has no effect on non-public methods (Spring proxy-based AOP only intercepts public methods)
  @Transactional
  private void privateMethod() throws IOException {
  }

  @Transactional
  private void privateMethodMultipleExceptions() throws IOException, SQLException {
  }

  @Transactional
  protected void protectedMethod() throws IOException {
  }

  @Transactional
  void packagePrivateMethod() throws IOException {
  }

  @Transactional
  static class ClassLevelWithNonPublicMethods {
    private void privateInClassLevel() throws IOException {
    }

    protected void protectedInClassLevel() throws IOException {
    }

    void packagePrivateInClassLevel() throws IOException {
    }

    public void publicInClassLevel() throws IOException {
    }

    public void savePublicInClassLevel() throws IOException {

    }
  }


  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void notSupported() throws IOException {
  }


  @Transactional(propagation = Propagation.NEVER)
  public void neverPropagation() throws IOException {
  }


  @Transactional(readOnly = true)
  public void readOnlyTransaction() throws IOException {
  }


  @Transactional(readOnly = true, propagation = Propagation.NOT_SUPPORTED)
  public void readOnlyAndNotSupported() throws IOException {
  }

  // readOnly = false with default propagation is still noncompliant
  @Transactional(readOnly = false)
  public void readOnlyFalse() throws IOException {

  }

  // Explicit REQUIRED propagation still needs rollback config
  @Transactional(propagation = Propagation.REQUIRED)
  public void requiredPropagation() throws IOException {

  }


  @Transactional(propagation = Propagation.NOT_SUPPORTED, timeout = 30)
  public void notSupportedWithTimeout() throws IOException {
  }


  @Transactional(readOnly = true, timeout = 30)
  public void readOnlyWithTimeout() throws IOException {
  }


  @Transactional(propagation = NOT_SUPPORTED)
  public void notSupportedStaticImport() throws IOException {
  }

  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  static class ClassLevelNotSupported {
    public void methodInNotSupportedClass() throws IOException {
    }
  }

  @Transactional(readOnly = true)
  static class ClassLevelReadOnly {
    public void methodInReadOnlyClass() throws IOException {
    }
  }

  // Method with non-Transactional annotations, class-level @Transactional found after iterating class annotations
  @Deprecated
  @Transactional
  static class ClassWithMultipleAnnotations {
    @Deprecated
    @SuppressWarnings("unused")
    public void methodWithOtherAnnotations() throws IOException {
    }

    @Deprecated
    public void deleteWithAnnotations() throws IOException {

    }
  }

  @Transactional
  static class ClassLevelWithMethodCalls {
    public void processOrder(Object repository) throws IOException {

      repository.toString();
      saveOrder();
    }

    public void doWork() throws IOException {
      System.out.println("work");
    }

    private void saveOrder() {
    }

    public void delegateToFlush() throws IOException {

      flushAll();
    }

    private void flushAll() {
    }

    public void delegateToDelete(Object entity) throws IOException {

      deleteEntity(entity);
    }

    private void deleteEntity(Object entity) {
    }

    public void noTransactionalCalls() throws IOException {
      System.out.println("no transaction");
      computeResult();
    }

    private void computeResult() {
    }

    public void onlySavesInsideLambda() throws IOException {
      Runnable r = () -> saveOrder();
    }

    public void savesInsideLambdaArgument() throws IOException {

      java.util.List.of().forEach(o -> saveOrder());
    }

    public void onlySavesInsideAnonymousClass() throws IOException {
      Runnable r = new Runnable() {
        @Override
        public void run() {
          saveOrder();
        }
      };
    }

    public void onlySavesInsideLocalClass() throws IOException {
      class Local {
        void doSave() {
          saveOrder();
        }
      }
    }

    public void directSaveAndLambda() throws IOException {

      saveOrder();
      Runnable r = () -> deleteEntity(null);
    }
  }

  static class Repository {
    void save(Object o) {
    }

    void saveChecked(Object o) throws IOException {
    }
  }

  static class Validator {
    static void validate(Object o) throws IOException {
    }

    Validator() throws SQLException {
    }
  }

  @Transactional
  static class ThrowsBeforeWrites {
    private final Repository repository = new Repository();

    public void saveAfterThrow(Object o) throws IOException {
      if (o == null) {
        throw new IOException("null");
      }
      repository.save(o);
    }

    public void saveAfterValidation(Object o) throws IOException {
      Validator.validate(o);
      repository.save(o);
    }

    public void saveAfterConstructor(Object o) throws SQLException {
      new Validator();
      repository.save(o);
    }

    public void saveAfterThrowInLoop(java.util.List<Object> list) throws IOException {
      for (Object o : list) {
        if (o == null) {
          throw new IOException("null");
        }
      }
      list.forEach(repository::save);
      list.forEach(o -> repository.save(o));
    }

    public void saveBeforeThrow(Object o) throws IOException {

      repository.save(o);
      if (o == null) {
        throw new IOException("null");
      }
    }

    public void saveBeforeValidation(Object o) throws IOException {

      repository.save(o);
      Validator.validate(o);
    }

    public void saveBeforeConstructor(Object o) throws SQLException {

      repository.save(o);
      new Validator();
    }

    public void saveThrowingChecked(Object o) throws IOException {

      repository.saveChecked(o);
    }

    public void saveInLoopWithThrow(java.util.List<Object> list) throws IOException {

      for (Object o : list) {
        if (o == null) {
          throw new IOException("null");
        }
        repository.save(o);
      }
    }

    public void saveInLambdaBeforeThrow(java.util.List<Object> list) throws IOException {

      list.forEach(o -> repository.save(o));
      Validator.validate(list);
    }

    public void saveInMethodReferenceBeforeThrow(java.util.List<Object> list) throws IOException {

      list.forEach(repository::save);
      Validator.validate(list);
      repository.save(list);
    }

    public void saveInTryThenThrowInCatch(Object o) throws IOException {

      try {
        repository.save(o);
      } catch (RuntimeException e) {
        throw new IOException(e);
      }
    }

    public void saveThenRethrowUnknownType(Object o, Exception e) throws Exception {

      repository.save(o);
      throw e;
    }

    public void saveInTryWithResources(java.nio.file.Path path, Object o) throws IOException {

      try (java.io.BufferedReader reader = java.nio.file.Files.newBufferedReader(path)) {
        repository.save(o);
      }
    }

    public void saveInTryWithResourcesNotThrowingOnClose(java.nio.file.Path path, java.util.List<Object> list) throws IOException {
      try (java.util.stream.Stream<String> lines = java.nio.file.Files.lines(path)) {
        repository.save(lines);
      }
    }

    public void saveBeforeTryWithResources(Object o) throws IOException {

      if (o == null) {
        throw new IOException();
      }
      repository.save(o);
      try (java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream(new byte[0])) {
        in.available();
      }
    }

    public void saveAfterTryWithResources(Object o) throws IOException {
      try (java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream(new byte[0])) {
        in.available();
      }
      repository.save(o);
    }

    public void executeUpdateBeforeValidation(jakarta.persistence.EntityManager em, Object o) throws IOException {

      em.createQuery("UPDATE Order o SET o.status = 'DONE'").executeUpdate();
      Validator.validate(o);
      repository.save(o);
    }

    public void batchUpdateBeforeValidation(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate, Object o) throws IOException {

      jdbcTemplate.batchUpdate("UPDATE orders SET status = 'DONE'");
      Validator.validate(o);
      repository.save(o);
    }

    public void readBeforeValidation(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate, Object o) throws IOException {
      jdbcTemplate.queryForList("SELECT * FROM orders");
      Validator.validate(o);
      jdbcTemplate.execute("UPDATE orders SET status = 'DONE'");
    }

    public void saveAfterUncheckedThrow(Object o) throws IOException {

      if (o == null) {
        throw new IllegalArgumentException();
      }
      repository.save(o);
      throw new IllegalStateException();
    }
  }

  private final Repository repository = new Repository();

  @Transactional
  public void methodLevelThrowBeforeWrite(Object o) throws IOException {
    if (o == null) {
      throw new IOException("null");
    }
    repository.save(o);
  }

  @Transactional
  public void methodLevelThrowWithoutWrite(Object o) throws IOException {

    if (o == null) {
      throw new IOException("null");
    }
    o.toString();
  }

  @Transactional
  public void methodLevelWriteBeforeThrow(Object o) throws IOException {

    repository.save(o);
    if (o == null) {
      throw new IOException("null");
    }
  }
}
