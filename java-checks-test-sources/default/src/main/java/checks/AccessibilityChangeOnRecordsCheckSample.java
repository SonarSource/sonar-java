package checks;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;

public class AccessibilityChangeOnRecordsCheckSample {
  record Person(String name, int age) {
  }

  private void modifyAccessibility() throws IllegalAccessException, NoSuchFieldException {
    Person person = new Person("A", 26);
    Field field = Person.class.getDeclaredField("name");
    field.setAccessible(true);

    field.set(person, "B");



    Field nameField = Person.class.getDeclaredField("name");
    nameField.setAccessible(false);
    nameField.set(person, "B");

    Field ageField = Person.class.getDeclaredField("age");
    ageField.setInt(person, 42);


    Person.class.getField("age").setInt(person, 42);
    Person.class.getDeclaredField("age").setInt(person, 42);

    Person.class.getFields()[0].set(person, null);
    Person.class.getDeclaredFields()[0].set(person, null);
  }

  class ChildOfAccessibleObject extends AccessibleObject {
    private void selfModify() {
      setAccessible(true);
    }
  }

  class Individual {
    private String name;
    private int age;

    Individual(String name, int age) {
      this.name = name;
      this.age = age;
    }

    private int getZero() {
      return 0;
    }
  }

  void irrelevantModifications() throws NoSuchFieldException, IllegalAccessException {
    Individual individual = new Individual("A", 26);
    Field field = Individual.class.getField("name");
    field.setAccessible(true);
    field.set(individual, "B");
  }
}
