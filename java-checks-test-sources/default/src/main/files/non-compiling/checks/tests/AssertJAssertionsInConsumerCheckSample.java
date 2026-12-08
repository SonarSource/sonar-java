package checks.tests;

import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class AssertJAssertionsInConsumerCheckSample {

  private static final Consumer<String> classRequirements = s -> assertThat(s).isEqualTo("b");

  @Test
  public void testIsInstanceOfSatisfying(Consumer<String> unknownRequirements) {
    Object myObj = getSomeObject();
    assertThat(myObj).isInstanceOfSatisfying(String.class, "b"::equals);
    assertThat(myObj).isInstanceOfSatisfying(String.class, somethingUnknown());
  }

  protected abstract Object getSomeObject();
}
