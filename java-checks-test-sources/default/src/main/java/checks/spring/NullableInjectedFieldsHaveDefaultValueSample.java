package checks.spring;

import javax.annotation.CheckForNull;
import javax.annotation.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;

public class NullableInjectedFieldsHaveDefaultValueSample {
  @Nullable
  @Value("${my.property}")
  private String myProperty;

  @Value("${my.property}")
  @Nullable
  private String myPropertyWithReversedAnnotations;

  @Nullable
  @Value(value = "${my.property}")
  private String myOtherProperty;

  @Nullable
  @Value("${my.property}")
  private String myPropertyToFix;
  // fix@literalfix {{Set null as default value}}


  @Nullable
  @Value(value = "${my.property}")
  private String myPropertyToFixOnNamedArgument;
  // fix@argumentfix {{Set null as default value}}


  public void foo(@Nullable @Value("${my.property}") String argument) {
    /* Do something */
  }

  public void bar(@Value(value = "${my.property}") @Nullable String argument) {
    /* Do something */
  }

  private static final String NON_COMPLIANT_IN_A_CONSTANT = "${non.compliant.constant}";
  //fix@fixStaticConstant {{Set null as default value}}

  @Nullable
  @Value(value = NON_COMPLIANT_IN_A_CONSTANT)
  //fix@localFixOnStaticConstant {{Set null as default value locally}}

  private String myNoncompliantIndirectProperty;

  private final String finalButNotStatic = "${non.compliant.constant}";
  //fix@fixConstant {{Set null as default value}}

  @Nullable
  @Value(finalButNotStatic)
  // fix@localFixOnConstant {{Set null as default value locally}}

  private String myOtherNoncompliantIndirectProperty;

  @Nullable
  @Value(Constants.NON_COMPLIANT_PROPERTY_EXPRESSION_WITHOUT_NULLABLE_DEFAULT)
  // fix@fixEternal {{Set null as default value locally}}

  private String resolvableButForeignConstant;

  private static final String DEFINED_IN_A_CONSTANT = "${my.constant:#{null}}";
  @Nullable
  @Value(value = DEFINED_IN_A_CONSTANT)
  private String myCompliantIndirectProperty;

  private String myNonCompliantAttribute;

  @Value("${my.property}")
  public void setMyNonCompliantAttribute(@Nullable String myNonCompliantAttribute) {
    this.myNonCompliantAttribute = myNonCompliantAttribute;
  }

  @Nullable
  @Value(value = DEFINED_IN_A_CONSTANT)
  private String myOtherCompliantIndirectProperty;

  @Nullable
  @Value("myProperty")
  private String myPropertyNotUsingSpEL;

  @Nullable
  @Value("${myProperty")
  private String myPropertyWithBrokenSpEL;

  @Nullable
  @Value("${my.property:#{null}}")
  private String myCompliantProperty;

  @Value(value = "${my.property}")
  private String myNonNullProperty;

  @Value("#{null}")
  @Nullable
  private String nullAnyway;


  private String myCompliantAttribute;

  @Value("${my.property:#{null}}")
  public void setMyCompliantAttribute(@Nullable String myCompliantAttribute) {
    this.myCompliantAttribute = myCompliantAttribute;
  }

  @CheckForNull
  private String setNothing(@Nullable String useless) {
    return useless;
  }

  @Value("${my.property}")
  private String setNothingWithTwoParameters(@Nullable String a, String b) {
    a = b;
    return a;
  }

  @org.jspecify.annotations.Nullable
  @Value("${my.property_jspecify}")
  private String myProperty_jspecify;

  @Value("${notNull}")
  @NonNull
  private String notNull;

  private String nonNullArgument1(@Value("${x}") @org.jspecify.annotations.NonNull String x) {
    return x;
  }

  private String nonNullArgument2(@Value("${x}") @NonNull String x) {
    return x;
  }
}
