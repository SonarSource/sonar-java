package checks.tests;

import org.testng.annotations.Test;

public class TestStabilityCheckSample {

  @Test(successPercentage = 80, invocationCount = 10)

  public void flakyTest() {
  }

  @Test
  public void normalTest() {
  }

  @Test(invocationCount = 10)
  public void normalTestDoubled() {
  }

  @org.junit.Test
  public void junitTest() {

  }

}
