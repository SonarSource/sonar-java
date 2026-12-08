package checks;

import java.lang.reflect.Field;

class AccessibilityChangeCheckSample {
  record Person(String name, int age) {
  }

  void fieldModificationIsAlwaysCompliantForRecords() throws NoSuchFieldException, IllegalAccessException, ClassNotFoundException {
    Person person = new Person("A", 26);

    Field uninitializedField;
    uninitializedField.setAccessible(true);
    uninitializedField.set(person, "B");

    Field fieldOfUnknownOrigin = unknown();
    fieldOfUnknownOrigin.setAccessible(true);
    fieldOfUnknownOrigin.set(person, "B");

    Field fieldFromConstructor = new Field(){};
    fieldFromConstructor.setAccessible(true);
    fieldFromConstructor.set(person, "B");

    Field fieldFromUnkwownClass = Unknown.class.getField("myField");
    fieldFromUnkwownClass.setAccessible(true);
    fieldFromUnkwownClass.set(person, "B");

    Field fieldFromUnkwownClass = getUnknownClass().getField("myField");
    fieldFromUnkwownClass.setAccessible(true);
    fieldFromUnkwownClass.set(person, "B");
  }

  Field getAField() {
    return Person.class.getDeclaredFields()[0];
  }
}
