package checks;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Valid;
import java.util.List;

@Constraint(validatedBy = ConstraintChecker.class)
@interface WellNamed {
}

class ConstraintChecker implements ConstraintValidator<WellNamed, Occupant> {
  @Override
  public boolean isValid(Occupant occupant, ConstraintValidatorContext constraintValidatorContext) {
    return occupant.name != null;
  }
}

@WellNamed
class Occupant {
  public String name;
}

class Floor {
  private Id id;


  private List<Occupant> occupants;


  @Valid
  private List<Occupant> validatedOccupants;

  // Preferred style as of Bean Validation 2.0
  private List<@Valid Occupant> validatedOccupants2;

  public void ignore(Occupant occupant) {

  }

  public void validate(@Valid Occupant occupant) {
  }
}

class Id {
  @jakarta.validation.constraints.NotNull
  private String name;
}
