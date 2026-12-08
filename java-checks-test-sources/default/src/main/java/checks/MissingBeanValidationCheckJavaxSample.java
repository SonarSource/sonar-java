package checks;

import java.util.List;
import javax.validation.Constraint;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

class User {
  @NotNull
  private String name;
}

@Constraint(validatedBy = CheckMyConstraint.class)
@interface MyConstraint {
}

@MyConstraint
class Department {
  private int hierarchyLevel;
}

class CheckMyConstraint implements ConstraintValidator<MyConstraint, Department> {
  public void initialize(MyConstraint constraintAnnotation) {
  }

  public boolean isValid(Department bean, ConstraintValidatorContext context) {
    return true;
  }
}

class NonCompliantGroup {
  private Department department;

  private User owner;

  private List<User> members;


  private Building.Size<User> office;

  private Building.Size company;
}

class CompliantGroup {
  @Valid
  private Department department;

  @Valid
  private User owner;

  @Valid
  private List<User> members;
}

class NonCompliantService {
  public void login(User user) {
  }

  public List<User> list(Department department) {

    return List.of();
  }
}

class CompliantService {
  public void login(@Valid User user) {
    // ...
    updateLastLoginDate(user);
  }

  private void updateLastLoginDate(User user) {
  }

  public List<User> list(@Valid Department department) {
    return List.of();
  }
}

@interface KeepsDoctorAway {
}

@KeepsDoctorAway
class Apple {
}

class Orange {
}

class FoodInventory {
  private List<Apple> apples;

  private List<Orange> oranges;
}

class Human {
  public void eat(Apple apple) {
  }

  public void eat(Orange orange) {
  }
}

class Building {
  static class Size<T> {
  }
}
