package checks;

import java.lang.reflect.Field;

class AccessibilityChangeCheckSample {
  void makeItPublic(String methodName, java.lang.reflect.AccessibleObject[] arr, boolean someBool) throws NoSuchMethodException {
    this.getClass().getMethod(methodName).setAccessible(true);
    this.getClass().getMethod(methodName).setAccessible(arr, true);
    this.getClass().getMethod(methodName).setAccessible(arr, false);
    this.getClass().getMethod(methodName).setAccessible(arr, someBool);
  }

  void setItAnyway(String fieldName, int value) throws NoSuchFieldException, IllegalAccessException {
    this.getClass().getDeclaredField(fieldName).setInt(this, value);
  }

  record Person(String name, int age) {
  }

  void accessibilityChangeOnRecordFields() throws NoSuchFieldException, IllegalAccessException, ClassNotFoundException {
    Person person = new Person("A", 26);

    Field field = Person.class.getDeclaredField("name");
    field.setAccessible(true);
    field.set(person, "B");

    Person.class.getField("name").setAccessible(true);
    Person.class.getField("name").set(person, "B");


    Field[] fields = Person.class.getDeclaredFields();
    fields[0].setAccessible(true);
    fields[0].set(person, "B");
    fields[0].setAccessible(true);
    fields[0].set(person, "B");

    Person.class.getFields()[0].setAccessible(true);
    Person.class.getFields()[0].set(person, "B");
    Person.class.getDeclaredFields()[0].setAccessible(true);
    Person.class.getDeclaredFields()[0].set(person, "B");

    Field someMagicField = getAField();
    someMagicField.setAccessible(true);
    someMagicField.set(person, "B");

    getAField().setAccessible(true);
    getAField().set(person, "B");

    Field nullInitializedField = null;
    nullInitializedField.setAccessible(true);
    nullInitializedField.set(person, "B");

    Field fieldFromDynamicallyLoadedClass = Class.forName("org.sonar.some.package.SomeClass").getDeclaredField("");
    fieldFromDynamicallyLoadedClass.setAccessible(true);
    fieldFromDynamicallyLoadedClass.set(person, "B");
  }

  Field getAField() {
    return Person.class.getDeclaredFields()[0];
  }
}
