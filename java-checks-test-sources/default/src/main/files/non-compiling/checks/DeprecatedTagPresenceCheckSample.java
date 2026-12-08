class Foo {

  @Deprecated(forRemoval = true)
  public String getName;

  @Deprecated(forRemoval = false)
  public String getName;

  @Deprecated
  public int foo;


  public void foo1() {
  }

  @Deprecated
  public void foo2() {
  }

  /**
   * @deprecated
   */
  public void foo3() {

  }

  /**
   * @deprecated
   */
  @Ignore
  @Deprecated
  public void foo4() {

  }

  @Deprecated
  /**
   * @deprecated
   */
  public void foo5() {
  }

  /*
   * @deprecated
   */
  @Deprecated
  public int foo7() {
  }

  /**
   *
   */
  @Deprecated
  public void foo8() {
  }

  @java.lang.Deprecated
  public void foo9() {

    @Deprecated
    int local1 = 0;

  }

}

interface Bar {

  @Deprecated
  int foo();

}

// Test cases for SONARJAVA-6070: Legitimate deprecation documentation should NOT be flagged

class LegitimateDeprecation {

  /**
   * @deprecated Use the new DynEnum instead
   */
  public void oldMethod1() {
  }

  /**
   * @deprecated Will be removed in Tomcat 10.
   */
  public int getPollerThreadCount() {
    return 1;
  }

  /**
   * @deprecated Please use {@link NewClass} instead
   */
  public void oldMethod2() {
  }

  /**
   * @deprecated Scheduled for removal in version 2.0
   */
  public void oldMethod3() {
  }

  /**
   * @deprecated Use newApi() instead.
   */
  public void oldMethod4() {
  }

  /**
   * @deprecated See {@link NewApi#betterMethod}
   */
  public void oldMethod5() {
  }

  /**
   * @deprecated Prefer using modernMethod()
   */
  public void oldMethod6() {
  }

  /**
   * @deprecated Migrate to the new API
   */
  public void oldMethod7() {
  }

  /**
   * @deprecated Removed in version 3.0
   */
  public void oldMethod8() {
  }

  /**
   * @deprecated To be removed in future releases
   */
  public void oldMethod9() {
  }

  /**
   * @deprecated To be removed in future releases
   */
  @Deprecated
  public void methodWithDeprecatedAnnotationAndTag() {
  }

  /**
   * @deprecated deprecated since version 1.5, use newMethod() instead
   */
  public void oldMethod10() {
  }

  /**
   * @deprecated This is old and not useful
   */
  public void oldMethod11() {
  }

  /**
   * @deprecated
   */
  public void oldMethod12() {
  }

  /**
   * Some javadoc
   * @deprecated This method is outdated
   */
  public void oldMethod13() {
  }

  /**
   * Some javadoc
   * @deprecated This method is outdated
   */
  @Deprecated
  public void oldMethod14() {
  }

  // Use multiline comments

  /**
   * Returns the empty iterator.
   *
   * @deprecated Use
   *     newApi() instead.
   * @since 1.0
   */
  public static void oldMethod15() {
  }

  /**
   * Returns the empty iterator.
   *
   * @deprecated Use
   *     newApi() instead.
   */
  public static void oldMethod16() {
  }
}
