package checks.tests;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.assertj.core.api.AbstractObjectAssert;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.description.TextDescription;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatObject;

public class AssertJContextBeforeAssertionCheckSample {

  void foo() {
    assertThat("").isEqualTo("").as("Description1").isEqualTo("");
    assertThat("").isEqualTo("").as("Description");

    assertThat("").isEqualTo("").as(new TextDescription("Description"));
    assertThat("").isEqualTo("").as("Description", new Object());
    assertThat("").as("Description1").isEqualTo("").as("Description2");

    assertThat("").as("Description").isEqualTo("");
    assertThat("").isEqualTo("").as("Description1").isEqualTo("");

    assertThat("").isEqualTo("").describedAs("Description");

    assertThat("").isEqualTo("").describedAs(new TextDescription("Description"));
    assertThat("").isEqualTo("").describedAs("Description", new Object());
    assertThat("").describedAs("Description").isEqualTo("");

    assertThat("").isEqualTo("").withFailMessage("fail message");
    assertThat("").isEqualTo("").withFailMessage("fail message", new Object());
    assertThat("").withFailMessage("fail message").isEqualTo("");

    assertThat("").isEqualTo("").overridingErrorMessage("new error message");
    assertThat("").isEqualTo("").overridingErrorMessage("new error message", new Object());
    assertThat("").withFailMessage("new error message").isEqualTo("");

    // Comparison
    assertThat(1).isEqualTo(2).usingComparator(new MyComparator());
    assertThat(1).isEqualTo(2).usingComparator(new MyComparator(), "My comparator");
    assertThat(1).isEqualTo(2).usingComparator(new Comparator<Integer>() {
      @Override
      public int compare(Integer o1, Integer o2) {
        return 0;
      }
    });
    assertThat(1).usingComparator(new MyComparator()).isEqualTo(2);
    assertThat(1).usingComparator(new MyComparator()).isEqualTo(2).usingDefaultComparator().isEqualTo(1);

    assertThat(1).isEqualTo(2).usingDefaultComparator();
    assertThat(1).isEqualTo(2).usingRecursiveComparison();
    assertThat(1).isEqualTo(2).usingRecursiveComparison(new RecursiveComparisonConfiguration());
    assertThat(1).isEqualTo(2).usingComparatorForFields(new MyComparator());
    assertThat(1).isEqualTo(2).usingComparatorForFields(new MyComparator(), "a", "b");
    assertThat(1).isEqualTo(2).usingComparatorForType(new MyComparator(), Integer.class);

    // Element comparison
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingDefaultElementComparator();
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingFieldByFieldElementComparator();
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingComparatorForElementFieldsWithNames(new MyComparator(), "");
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingComparatorForElementFieldsWithType(new MyComparator(), Object.class);
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingElementComparator(new MyComparator());
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingElementComparatorIgnoringFields("field");
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingElementComparatorOnFields();
    assertThat(getList()).isEqualTo(new ArrayList<>()).usingRecursiveFieldByFieldElementComparator();

    // Extracting
    assertThat(getObject()).isEqualTo("field").extracting("f");
    assertThat(getObject()).isEqualTo("field").extracting(Object::toString);
    assertThat(getObject()).isEqualTo("field").extracting(Object::toString).isEqualToComparingFieldByField(new Object());

    // Filtering
    assertThat(getList()).isEqualTo(new ArrayList<>()).filteredOn("field", new Object());
    assertThat(getList()).isEqualTo(new ArrayList<>()).filteredOnNull("field");
    assertThat(getList()).isEqualTo(new ArrayList<>()).filteredOnAssertions(o -> {});

    // Only one issue when multiple missplaced calls.
    assertThat("").isEqualTo("").as("message").withFailMessage("fail message");


    // assertThatObject
    assertThatObject("").isEqualTo("").as("Description1");
    assertThatObject("").as("Description").isEqualTo("");

    // Can overlap AssertionsCompletenessCheck (S2970), but it will complement the other issue.
    assertThat("").as("Description");
    Assertions.assertThat("").as("Description");
    assertThatObject("").as("Description");
    assertThat("").usingComparator(new MyComparator());
    org.assertj.core.api.AssertionsForClassTypes.assertThat("").as("Description1");

    // Assertion started in another place
    AbstractObjectAssert<?, ?> variableAssert = assertThat(getObject()).isEqualTo("field").extracting("f");
    variableAssert.isEqualTo("");
    getAssert().isEqualTo("expected");
    getAssert().as("expected");
  }

  protected AbstractObjectAssert<?, ?> getAssert() {
    return assertThat(getObject()).isEqualTo("field").extracting("f");
  }

  Object getObject() {
    return new Object();
  }

  List<Integer> getList() {
    return new ArrayList<>();
  }

  class MyComparator implements Comparator<Object> {
    @Override
    public int compare(Object o1, Object o2) {
      return 0;
    }
  }

}
