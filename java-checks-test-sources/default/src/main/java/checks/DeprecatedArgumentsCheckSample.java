package checks;

class DeprecatedArgumentsCheckSample {

  @Deprecated

  public int lim;

  /**
   * @deprecated
   */
  @Deprecated

  public int foo;

  /**
   * @deprecated
   */
  @Deprecated(since = "4.2")
  public int bar;

  /**
   * @deprecated
   */
  @Deprecated(forRemoval = false)
  public int gul;

  /**
   * @deprecated
   */
  @Deprecated(since = "4.2", forRemoval = true)
  public int qix;

}
