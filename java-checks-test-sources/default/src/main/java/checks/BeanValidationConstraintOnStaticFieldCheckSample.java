package checks;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

class BeanValidationConstraintOnStaticFieldCheckSample {

  @NotNull
  private static String staticField;

  @Size(min = 1, max = 100)
  static String anotherStaticField;

  @Min(1)
  private static int minStaticField;

  @Pattern(regexp = ".*")
  private static String patternStaticField;

  @NotBlank
  private static String notBlankStaticField;

  @NotNull
  private String instanceField;

  @Size(min = 1, max = 100)
  String anotherInstanceField;

  private static String unannotatedStaticField;

  @SuppressWarnings("unused")
  private static String suppressedStaticField;

  @CustomConstraint
  private static String customConstraintStaticField;

  @CustomConstraint
  private String customConstraintInstanceField;

  @Pattern.List({@Pattern(regexp = "[a-z]+"), @Pattern(regexp = ".{1,10}")})
  private static String patternListStaticField;
}

@Constraint(validatedBy = CustomConstraintValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@interface CustomConstraint {
  String message() default "custom constraint violated";
  Class<?>[] groups() default {};
  Class<? extends Payload>[] payload() default {};
}

class CustomConstraintValidator implements ConstraintValidator<CustomConstraint, String> {
  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    return value != null && !value.isEmpty();
  }
}
