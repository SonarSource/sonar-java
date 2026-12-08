package checks;

import checks.annotations.CustomAnnotation;

@interface MyAnnotationDefaultCheck {
  String myName() default "myName";
  int myInteger() default 0;
}
@interface MyAnnotationDefaultCheck2 {
  String value() default "defaultValue";
}
@interface MyAnnotationDefaultCheck3 {
  int myHexaInteger() default 0x000;
}
class AnnotationDefaultArgumentCheckSample {
  private static final String FIELD_VALUE = "field1Default";
  private static final int FIELD_VALUE_INT = 0;

  @CustomAnnotation(field1="field1Default", field2="", field3="")
  @MyAnnotationDefaultCheck(myName="myName", myInteger=2)

  @MyAnnotationDefaultCheck2("defaultValue")
  @MyAnnotationDefaultCheck3(myHexaInteger = 0x000)
  void m1() { }

  @MyAnnotationDefaultCheck(myName="foo", myInteger=0)

  @MyAnnotationDefaultCheck2("someValue")
  @CustomAnnotation(field1="", field2="field2Default", field3="")
  void m2() { }

  @MyAnnotationDefaultCheck(myName="foo", myInteger=2)
  @CustomAnnotation(field1="", field2="field2"+"Default", field3="")
  void m3() { }

  @CustomAnnotation(field1=FIELD_VALUE, field2="", field3="")
  @MyAnnotationDefaultCheck(myName="foo", myInteger=FIELD_VALUE_INT)
  void m4() { }

  @CustomAnnotation(field1="", field2="field2", field3="")
  void m5() { }

}
