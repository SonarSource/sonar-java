package checks.tests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatObject;
import static org.assertj.core.api.AssertionsForClassTypes.withinPercentage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;

class AssertionArgumentOrderCheckSample {
  static final String CONSTANT = "";
  void junit() {
    assertEquals(0, new AssertionArgumentOrderCheckSample().actual());
    assertEquals(new AssertionArgumentOrderCheckSample().actual(), 0);

    assertEquals("message", new AssertionArgumentOrderCheckSample().actual(), 0);
    assertEquals("message", 0, new AssertionArgumentOrderCheckSample().actual());
    assertEquals("message", "constantString", actualObject());
    assertEquals("message", actualObject(), "constantString");
    assertSame(0, new AssertionArgumentOrderCheckSample().actual());
    assertSame(new AssertionArgumentOrderCheckSample().actual(), 0);
    assertNotSame(new AssertionArgumentOrderCheckSample().actual(), 0);
    assertNotSame("message", new AssertionArgumentOrderCheckSample().actual(), 0);

    //assert equals with double/float and delta
    assertEquals("message", 0d, actualDouble(), 1d);
    assertEquals(0d, actualDouble(), 1d);
    assertEquals(actualDouble(), 0.0d, 1d);
    assertEquals("message", actualDouble(), 0.0d, 1d);
    assertEquals(actualDouble(), 0.0d);

    assertEquals("message", 0f, actualFloat(), 1f);
    assertEquals(0f, actualFloat(), 1f);
    assertEquals(actualFloat(), 0.0f, 1f);
    assertEquals("message", actualFloat(), 0.0f, 1f);
    assertEquals(actualFloat(), 0.0f);


    assertEquals("message", actualObject(), CONSTANT);
    assertEquals("message", actualObject(), AssertionArgumentOrderCheckSample.CONSTANT);
    assertEquals("message", AssertionArgumentOrderCheckSample.CONSTANT, actualObject());

    assertEquals(1, 2);
    assertEquals(actualObject(), Boolean.FALSE);
    assertEquals(Boolean.FALSE, actualObject());

    assertEquals(MyBean.MY_CST, 123);
    assertEquals(123, MyBean.MY_CST);
    assertEquals(actualObject(), ConstantUtils.MY_CONSTANT);
    assertEquals(ConstantUtils.MY_CONSTANT, MyBean.MY_CST);
  }

  void assertJ() {
    // Simple cases, we can find the expected value
    assertThat(0).isEqualTo(new AssertionArgumentOrderCheckSample().actual());

    assertThat(new AssertionArgumentOrderCheckSample().actual()).isEqualTo(0);
    assertThat("a").isEqualTo("b");
    assertThat(actualObject()).isEqualTo("constantString");
    assertThat("constantString").isEqualTo(actualObject());
    assertThat(0).isLessThanOrEqualTo(actualObject());
    assertThat(CONSTANT).isEqualTo(actualObject());
    assertThat(CONSTANT).isEqualTo(123);
    assertThat(MyBean.MY_CST).isEqualTo(actualObject());
    assertThat(MyBean.MY_CST).isEqualTo(123);
    assertThat(MyBean.MY_CST).isEqualTo(ConstantUtils.MY_CONSTANT);
    assertThat(123).isEqualTo(ConstantUtils.MY_CONSTANT);

    // More "complex" case, we don't have the expected value, report only when the actual is a literal
    assertThat("constantString").as("message").isEqualTo(actualObject());
    assertThat(0.1).isCloseTo(actualObject(), withinPercentage(11));
    assertThat(ConstantUtils.MY_CONSTANT).isCloseTo(actualObject(), withinPercentage(11));
    assertThat(ConstantUtils.MY_CONSTANT).as("message").isEqualTo(actualObject());
    assertThat(ConstantUtils.MY_CONSTANT).isEqualTo(CONSTANT);
    assertThat("constantString");

    assertThatObject(2).isEqualTo(actualObject());
    assertThatObject(actualObject()).isEqualTo(3);

  }

  int actual() {
    return 0;
  }
  double actualDouble() {
    return 0;
  }
  float actualFloat() {
    return 0;
  }
  int actualObject() {
    return 0;
  }

  public void testMethod() throws Exception {
    MyBean bean = new MyBean();

    assertEquals(1, bean.getDouble(), 0);
    assertEquals("no FP here", 1, bean.getDouble(), 0);
  }

  static class MyBean {
    static final int MY_CST = 123;

    public double getDouble() {
      return 1;
    }
  }
}

class ConstantUtils {
  static final int MY_CONSTANT = 123;
}
