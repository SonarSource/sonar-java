package checks.tests;

class TestNGJavadocTagsCheckSample {

  /**
   * @test
   */
  public void shouldValidateInput() {

  }

  /**
   * @beforeMethod
   */
  public void setUp() {

  }

  /**
   * @afterMethod
   */
  public void tearDown() {

  }

  /**
   * @beforeSuite
   */
  public void suiteSetUp() {

  }

  /**
   * @afterSuite
   */
  public void suiteTearDown() {

  }

  /**
   * @beforeTest
   */
  public void testSetUp() {

  }

  /**
   * @afterTest
   */
  public void testTearDown() {

  }

  /**
   * @beforeGroups
   */
  public void groupSetUp() {

  }

  /**
   * @afterGroups
   */
  public void groupTearDown() {

  }

  /**
   * @dataProvider
   */
  public Object[][] provideData() {

    return new Object[][] {};
  }

  /**
   * @factory
   */
  public Object[] createInstances() {

    return new Object[] {};
  }

  /**
   * @Test
   */
  public void caseInsensitiveUpperCase() {

  }

  /**
   * @TEST
   */
  public void caseInsensitiveAllCaps() {

  }

  /**
   * Validates user input.
   * @param input the input string
   * @test
   */
  public void mixedWithStandardTags(String input) {

  }

  /**
   * Sets up resources.
   * @test
   * @beforeMethod
   */
  public void multipleTestNGTags() {

  }

  /** @test */
  public void singleLineJavadoc() {

  }

  /**
   * @beforeClass
   */
  public void classSetUp() {

  }

  /**
   * @afterClass
   */
  public void classTearDown() {

  }

  /**
   * Example of TestNG usage:
   * <pre>
   * @Test
   * public void exampleTest() {}
   * </pre>
   */
  public void withPreBlock() {
  }

  /**
   * How to use annotations:
   * {@code @Test public void test() {}}
   */
  public void withCodeTag() {
  }

  /**
   * How to use annotations:
   * {@code
   * @Test
   * void example() {}
   * }
   */
  public void withMultilineCodeTag() {
  }

  // --- Compliant cases ---

  /**
   * @param input the input string
   * @return the result
   * @throws IllegalArgumentException if input is invalid
   */
  public String standardJavadocTags(String input) {
    return input;
  }

  /**
   * @see String
   * @since 1.0
   * @deprecated Use another method
   */
  public void otherStandardTags() {
  }

  public void noJavadoc() {
  }

  /* @test - not a Javadoc comment */
  public void blockComment() {
  }

  // @test - not a Javadoc comment
  public void lineComment() {
  }

  /**
   * Processes input data.
   */
  public void javadocWithoutTags() {
  }

  /**
   * @author John Doe
   * @version 1.0
   */
  public void authorAndVersionTags() {
  }

  /**
   * @listeners - Type-only annotation, not applicable to methods
   */
  public void typeOnlyTag() {
  }

  /**
   * @parameters - Type-only annotation, not applicable to methods
   */
  public void anotherTypeOnlyTag() {
  }
}
