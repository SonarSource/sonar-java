package checks.tests;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.ModelAndViewAssert;
import org.springframework.ui.ModelMap;
import org.springframework.web.servlet.ModelAndView;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SpringAssertionsSimplificationCheckSample {

  Object myObject;
  ModelAndView modelAndView;
  ModelAndView mav = getMyModelAndView();
  Object modelMap = getMyModelAndView().getModelMap().get("myAttribute");

  @Test
  void couldBeSimplified() {
    ModelAndView mav = getMyModelAndView();

    assertEquals("register", mav.getViewName());

    assertTrue((Boolean) mav.getModelMap().get("myAttribute"));

    assertFalse((Boolean) mav.getModelMap().get("myAttribute"));
    assertEquals(myObject, mav.getModelMap().get("myAttribute"));

    assertEquals("register", mav.getView().toString());
    helper(mav.getViewName());
    helper(mav.getModelMap().get("myAttribute"));
    assertEquals(myObject, helper(mav.getModelMap()));

    ModelMap modelMap = mav.getModelMap();
    assertTrue((Boolean) modelMap.get("myAttribute"));
    assertFalse((Boolean) modelMap.get("myAttribute"));
    assertEquals(myObject, modelMap.get("myAttribute"));

    Object o = modelMap.get("myAttribute");

    // AssertJ
    assertThat(mav.getViewName()).isEqualTo("register");

    assertThat((Boolean) mav.getModelMap().get("myAttribute")).isTrue();
    assertThat((Boolean) mav.getModelMap().get("myAttribute")).isFalse();
    assertThat(mav.getModelMap().get("myAttribute")).isEqualTo(myObject);

    assertThat(mav.getViewName()).isNotNull();
    assertThat(mav.getModelMap().get("myAttribute")).isInstanceOf(Boolean.class);

    // Fest
    org.fest.assertions.Assertions.assertThat(mav.getViewName()).isEqualTo("register");
    org.fest.assertions.Assertions.assertThat((Boolean) mav.getModelMap().get("myAttribute")).isTrue();
    org.fest.assertions.Assertions.assertThat((Boolean) mav.getModelMap().get("myAttribute")).isFalse();
    org.fest.assertions.Assertions.assertThat(mav.getModelMap().get("myAttribute")).isEqualTo(myObject);

    org.fest.assertions.Assertions.assertThat(mav.getViewName()).isNotNull();
    org.fest.assertions.Assertions.assertThat(mav.getModelMap().get("myAttribute")).isInstanceOf(Boolean.class);
  }

  @Test
  void betterUsage() {
    ModelAndView mav = getMyModelAndView();

    ModelAndViewAssert.assertViewName(mav, "register");
    ModelAndViewAssert.assertModelAttributeValue(mav, "myAttribute", Boolean.TRUE);
    ModelAndViewAssert.assertModelAttributeValue(mav, "myAttribute", Boolean.FALSE);
    ModelAndViewAssert.assertModelAttributeValue(mav, "myAttribute", myObject);
  }

  private ModelAndView getMyModelAndView() {
    return modelAndView;
  }

  private void helper(String mav) {}

  private Object helper(Object mav) {
    return new Object();
  }
}
