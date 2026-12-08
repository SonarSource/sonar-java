package checks.tests;

import static org.hamcrest.core.IsNot.not;

class BooleanOrNullLiteralInAssertionsCheckSample {
  void booleans() {
    org.junit.Assert.assertTrue(

      true

    );
    org.junit.Assert.assertEquals(

      true,

      true

    );
    org.junit.Assert.assertTrue("message", true);
    org.junit.Assert.assertTrue(1 > 2);
    org.junit.Assert.assertFalse(false);
    org.junit.Assert.assertFalse("message", false);
    org.junit.jupiter.api.Assertions.assertTrue(true);

    org.junit.jupiter.api.Assertions.assertFalse(true);
    org.junit.jupiter.api.Assertions.assertTrue(getBool());
    org.junit.jupiter.api.Assertions.assertFalse(getBool());
    org.junit.jupiter.api.Assertions.assertEquals(true, getBool());

    org.junit.jupiter.api.Assertions.assertSame(getBool(), false);

    org.junit.jupiter.api.Assertions.assertNotEquals(true, getBool());
    org.junit.jupiter.api.Assertions.assertNotEquals(false, getBool());

    junit.framework.Assert.assertTrue(true);
    junit.framework.Assert.assertTrue("message", true);
    junit.framework.Assert.assertNull("message", true);
    junit.framework.Assert.assertNotNull(true);
    junit.framework.Assert.assertTrue(1 > 2);
    junit.framework.Assert.assertFalse(true);
    org.fest.assertions.Assertions.assertThat(true).isTrue();
    org.fest.assertions.Assertions.assertThat(1 > 2).isTrue();
    org.fest.assertions.Assertions.assertThat("foo").isNotNull();
    org.junit.Assert.assertTrue(true);
    org.junit.Assert.assertThat(true, null);
    org.junit.Assert.assertThat("", not(false));
    junit.framework.TestCase.assertTrue(true);
  }

  boolean getBool() {
    return true;
  }

  void nulls() {
    org.junit.Assert.assertNull(null);
    org.junit.Assert.assertEquals(null, null);
    org.junit.Assert.assertEquals(null, getObject());
    org.junit.Assert.assertEquals(getObject(), null);
    org.junit.Assert.assertNotEquals(null, getObject());
    org.junit.Assert.assertNotEquals(getObject(), null);
    org.junit.Assert.assertSame(null, null);
    org.junit.Assert.assertSame(null, getObject());
    org.junit.Assert.assertSame(getObject(), null);
    org.junit.Assert.assertNotSame(null, getObject());
    org.junit.Assert.assertNotSame(getObject(), null);
    org.junit.Assert.assertNull(getObject());
    org.junit.Assert.assertNotNull(getObject());
    org.junit.Assert.assertEquals("message", getObject(), getObject());

    org.junit.jupiter.api.Assertions.assertNull(null);
    org.junit.jupiter.api.Assertions.assertEquals((Object) null, null);
    org.junit.jupiter.api.Assertions.assertEquals(null, getObject());
    org.junit.jupiter.api.Assertions.assertEquals(getObject(), null);
    org.junit.jupiter.api.Assertions.assertNotEquals(null, getObject());
    org.junit.jupiter.api.Assertions.assertNotEquals(getObject(), null);
    org.junit.jupiter.api.Assertions.assertSame(null, null);
    org.junit.jupiter.api.Assertions.assertSame(null, getObject());
    org.junit.jupiter.api.Assertions.assertSame(getObject(), null);
    org.junit.jupiter.api.Assertions.assertNotSame(null, getObject());
    org.junit.jupiter.api.Assertions.assertNotSame(getObject(), null);
    org.junit.jupiter.api.Assertions.assertNull(getObject());
    org.junit.jupiter.api.Assertions.assertNotNull(getObject());
    org.junit.jupiter.api.Assertions.assertEquals(getObject(), getObject(), "message");


    junit.framework.Assert.assertNull(null);
    junit.framework.Assert.assertEquals(null, null);
    junit.framework.Assert.assertEquals(null, getObject());
    junit.framework.Assert.assertEquals(getObject(), null);
    junit.framework.Assert.assertSame(null, null);
    junit.framework.Assert.assertSame(null, getObject());
    junit.framework.Assert.assertSame(getObject(), null);
    junit.framework.Assert.assertNotSame(null, getObject());
    junit.framework.Assert.assertNotSame(getObject(), null);
    junit.framework.Assert.assertNull(getObject());
    junit.framework.Assert.assertNotNull(getObject());
    junit.framework.Assert.assertEquals("message", getObject(), getObject());


    org.fest.assertions.Assertions.assertThat((Object) null).isNull();
    org.fest.assertions.Assertions.assertThat((Object) null).isEqualTo(null);
    org.fest.assertions.Assertions.assertThat((Object) null).isEqualTo(getObject());
    org.fest.assertions.Assertions.assertThat(getObject()).isNotEqualTo(null);
    org.fest.assertions.Assertions.assertThat((Object) null).isNotEqualTo(getObject());
    org.fest.assertions.Assertions.assertThat(getObject()).isEqualTo(null);
    org.fest.assertions.Assertions.assertThat((Object) null).isSameAs(null);
    org.fest.assertions.Assertions.assertThat((Object) null).as("description").isSameAs(getObject());
    org.fest.assertions.Assertions.assertThat(getObject()).isSameAs(null);
    org.fest.assertions.Assertions.assertThat((Object) null).isNotSameAs(getObject());
    org.fest.assertions.Assertions.assertThat(getObject()).isNotSameAs(null);
    org.fest.assertions.Assertions.assertThat(getObject()).isNull();
    org.fest.assertions.Assertions.assertThat(getObject()).isNotNull();
    org.fest.assertions.Assertions.assertThat(getObject()).isEqualTo(getObject());

    org.fest.assertions.ObjectAssert objectAssert = org.fest.assertions.Assertions.assertThat(getObject());
    objectAssert.isEqualTo(null);
    objectAssert.isEqualTo(getObject());

    // Make sure the code for finding the actual value doesn't explode when calling is* methods without an
    // explicit receiver
    new org.fest.assertions.ObjectAssert(getObject()) {
      public void foo() {
        isEqualTo(null);
        isEqualTo(getObject());
      }
    };
  }

  Object getObject() {
    return null;
  }
}
