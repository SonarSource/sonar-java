package checks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Locale;
import java.util.Random;

public class RedundantRecordMethodsCheckSample {

  record RedundantConstructorAndGetters(String name, int age) {

    static Object variable = null;
    static Object someOtherVariable = null;

    RedundantConstructorAndGetters(String name, int age) {

      this.name = name;
      this.age = age;
    }

    public String name() {

      return this.name;
    }

    public int age() {

      return age;
    }
  }

  record ConstructorAssignsWithRedundantCast(String name, int age) {
    ConstructorAssignsWithRedundantCast(String name, int age) {
      this.name = (String) name;
      this.age = age;
    }

    public String name() {

      return this.name;
    }

    public int age() {

      return age;
    }
  }

  record ConstructorWithSideEffects(String name, int age) {
    ConstructorWithSideEffects(String name, int age) {
      sideEffect();
      this.name = name;
      this.age = age;
    }

    public void sideEffect() {
      System.out.println("Here's a side effect!");
    }
  }

  record ThrowingConstructor(String name, int age) {
    ThrowingConstructor(String name, int age) {
      if (age < 0) {
        throw new IllegalArgumentException("Negative age");
      }
      this.name = name;
      this.age = age;
    }
  }

  record ParameterMismatch(String name, String address) {
    ParameterMismatch(String name, String address) {
      this.name = address;
      this.address = name;
    }
  }

  record CompliantConstructorIgnoringParameter(String name, int age) {
    CompliantConstructorIgnoringParameter(String name, int age) {
      this.name = name;
      this.age = 42;
    }
  }

  record CompliantConstructorNotAssigningToComponent(String name, int age) {
    CompliantConstructorNotAssigningToComponent(String name, int age) {
      this.name = "A";
      this.age = age;
    }

    CompliantConstructorNotAssigningToComponent(int age) {
      this("ignored", 42);
    }
  }

  record ConstructorAssignsStaticValue(String name, int age) {
    static final String THE_ONLY_ACCEPTABLE_NAME = "A";

    ConstructorAssignsStaticValue(String name, int age) {
      this.name = THE_ONLY_ACCEPTABLE_NAME;
      this.age = 42;
    }
  }

  record EmptyConstructorAndRedundantGetter(String name, int age) {
    EmptyConstructorAndRedundantGetter {

    }

    public String name() {

      return name;
    }
  }

  record Compliant(String name, int age) {
  }

  record CompliantConstructorWithAddedValue(String name, int age) {
    CompliantConstructorWithAddedValue(String name, int age) {
      this.name = name.toLowerCase(Locale.ROOT);
      this.age = age;
    }
  }

  record CompliantConstructorWithSideEffect(String name, int age) {
    CompliantConstructorWithSideEffect(String name, int age) {
      if (age < 0) {
        throw new IllegalArgumentException("Negative age");
      }
      this.name = name.toLowerCase(Locale.ROOT);
      this.age = age;
      System.out.println("Hello");
    }
  }

  record CompliantConstructorComplementAndTransformativeGetter(String name, int age) {
    CompliantConstructorComplementAndTransformativeGetter {
      if (age < 0) {
        throw new IllegalArgumentException("Negative age");
      }
    }

    public String name() {
      return name.toUpperCase(Locale.ROOT);
    }
  }

  record MisleadingGetters(String name, int age) {
    static final String MESSAGE = "Hello";

    public String name() {
      return MESSAGE;
    }

    public int age() {
      return 42;
    }
  }

  record PoorlyNamedGetter(String name, int age) {
    public String something() {
      return name;
    }
  }

  record GetterWithBranches(String name, int age) {
    public String name() {

      if ((new Random()).nextBoolean()) {
        return this.name;
      } else {
        return this.name;
      }
    }
  }

  record RecordWithConstructorAnnotation(String value) {
    @JsonCreator
    RecordWithConstructorAnnotation(@JsonProperty("myName") String value) {
      this.value = value;
    }
  }

  record RecordWithParamAnnotation(String value) {
    // The annotation can be applied to the component and the constructor can be removed.
    RecordWithParamAnnotation(@JsonProperty("myName") String value) {
      this.value = value;
    }
  }

  @interface MyAnnotation {}

  record RecordWithCustomAnnotation(String value) {
    @MyAnnotation
    RecordWithCustomAnnotation(String value) {
      this.value = value;
    }
  }

  record AssignmentInConstructor(int arg1, int arg2) {
    public AssignmentInConstructor(int arg1, int arg2) {
      this.arg1 = arg1;
      if (arg2 == 5) {
        arg2 = 4;
      }
      this.arg2 = arg2;
    }
  }
  record BranchInConstructor(int arg1, int arg2) {
    public BranchInConstructor(int arg1, int arg2) {
      this.arg1 = arg1;
      if (arg2 == 5) {
        this.arg2 = arg2;
      } else {
        arg1 = 0;
        this.arg2 = arg2;
      }
    }
  }

  record BranchInConstructor2(int arg1, int arg2) {
    public BranchInConstructor2(int arg1, int arg2) {
      this.arg1 = arg1;
      if (arg2 == 5) {
        this.arg2 = arg2;
      } else {
        this.arg2 = 0;
      }
    }
  }

  record AccessorWithLoop(String name) {
    public String name() {

      while (true) {
        return name;
      }
    }
  }

  interface NamedThing {

    String name();

  }

  record AnnotatedAccessor(String name) implements NamedThing {
    @Override
    public String name() {
      return name;
    }
  }

  record DifferentlyNamedAccessor(String name) {
    public String getName() {
      return name;
    }
  }

  record AccessorSettingField(String name) {
    private static int AGE;

    public String name() {
      AGE = 0;
      return name;
    }
  }

  record AccessorWithParameter(String name) {
    public String name(int x) {
      return name;
    }
  }

  record AccessorWithLogic(String name) {
    public String name() {
      System.out.println("Side effects !");
      return name;
    }
  }

  record AccessorWithLogic2(String name) {
    public String name() {
      int x = 42;
      System.out.println(x);
      return name;
    }
  }

  record AccessorWithAssertion(String name) {
    public String name() {
      assert name != null;
      return name;
    }
  }

  record AccessorWithThrow(int age) {
    public int age() {
      if (age < 0) {
        throw new IllegalStateException("Negative age");
      }
      return age;
    }
  }

  record AccessorWithValidation(int age) {
    public int age() {
      validate(age);
      return age;
    }

    void validate(int age) {
      // Do something with potential side effects.
    }
  }
}
