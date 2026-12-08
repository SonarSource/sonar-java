package checks.tests;

import org.easymock.EasyMockSupport;

import static org.easymock.EasyMock.expectLastCall;

class AssertionInThreadRunCheckSample extends Thread {
  @Override
  public void run() {
    org.junit.Assert.assertTrue(true);

    org.junit.jupiter.api.Assertions.assertTrue(true);

    org.junit.Assert.assertEquals(true, false);
    org.junit.jupiter.api.Assertions.assertEquals("a", "b");
    junit.framework.Assert.assertEquals(true, true);
    junit.framework.Assert.fail("message");
    org.fest.assertions.Assertions.assertThat(true).isTrue();
    org.assertj.core.api.Assertions.assertThat(true).isTrue();
  }
  public void foo() {}
  public void run(int i){}
}

abstract class AssertionInThreadRunCheckSample_B {
  public void run() {
    org.junit.Assert.assertTrue(true);
    org.junit.jupiter.api.Assertions.assertTrue(true);
  }
  abstract void foo();
}

class AssertionInThreadRunCheckSample_C extends junit.framework.TestCase {
  class A extends Thread {
    @Override
    public void run() {
      assertTrue(true);
    }
  }
}

class AssertionInThreadRunCheckSample_D extends Thread {

  @Override
  public void run() {
    foo();
  }

  void foo() { }
}


class AssertionInThreadRunCheckSample_ThreadStopperTest extends EasyMockSupport {

  public void failsToScan() {

    new Thread("testFailsToScan") {
      @Override
      public void run() {
        expectLastCall().once();
      }
    };

  }
}
