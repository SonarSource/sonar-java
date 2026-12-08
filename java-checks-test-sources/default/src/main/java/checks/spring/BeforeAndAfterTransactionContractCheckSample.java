package checks.spring;

import org.junit.jupiter.api.TestInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.test.context.transaction.AfterTransaction;
import org.springframework.test.context.transaction.BeforeTransaction;

public class BeforeAndAfterTransactionContractCheckSample {

  @BeforeTransaction

  private String beforeTransaction() {

    return "before";
  }

  @AfterTransaction
  private String afterTransaction() {

    return "after";
  }

  @BeforeTransaction
  public void beforeTransaction2(String name) {
    assert name != null;
  }

  @AfterTransaction
  public void afterTransaction2(String name, String surname) {

    assert name != null;
    assert surname != null;
  }

  @BeforeTransaction
  public void beforeTransaction5(@Autowired Object notAComponent) { // FN, not really a component, requires spring context
    // ...
  }

  @BeforeTransaction
  public void beforeTransaction3(TestInfo info) {
    // ...
  }

  @BeforeTransaction
  public void beforeTransaction4(@Autowired MyService myService) {
    // ...
  }

  @Service
  class MyService {
    // ...
  }

}
