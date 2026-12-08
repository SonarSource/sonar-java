package checks;

import java.util.ArrayList;
import java.util.List;

public class SillyEqualsCheckSample {

  public enum MyEnum1 {
    VALUE;
  }

  public enum MyEnum2 {
    VALUE;
  }

  public interface Interface {
  }

  Object object;
  Object[] arrayOfObjects;
  Integer integer;
  Integer[] arrayOfIntegers;
  String string;
  StringBuilder stringBuilder;
  String[] arrayOfStrings;
  Comparable comparable;
  java.io.File file;
  java.io.Serializable serializable;
  Interface intf;
  SillyEqualsCheckSample my;
  MyEnum1 myEnum1;
  MyEnum2 myEnum2;

  public void method() {
    // class vs array
    object.equals(arrayOfObjects);
    arrayOfObjects.equals(object);
    integer.equals(arrayOfObjects);

    arrayOfObjects.equals(integer);
    arrayOfIntegers.equals(arrayOfStrings);
    object.equals(1);
    integer.equals(1);
    string.equals(1);
    string.equals(stringBuilder);
    arrayOfObjects.equals(1);

    // arrays vs arrays
    arrayOfObjects = arrayOfIntegers;
    arrayOfObjects.equals(arrayOfIntegers);
    arrayOfIntegers.equals(arrayOfObjects);
    arrayOfIntegers.equals(arrayOfStrings);

    // class vs class
    object.equals(my);
    my.equals(object);
    my.equals(string);
    string.equals(my);
    my.equals(file);
    file.equals(my);
    myEnum1.equals(myEnum2);

    // class vs interface
    my.equals(serializable);
    integer.equals(serializable);
    string.equals(intf);

    // interface vs class
    serializable.equals(my);
    serializable.equals(integer);
    intf.equals(string);

    // interface vs interface
    comparable.equals(serializable);
    serializable.equals(comparable);

    equals(this);
    equals(object);
    equals(arrayOfObjects); // False negative, method equals is not overridden

    object.equals(null);

    Class<?> that = Object.class;
    ((Class<?>) getClass()).equals(that);

    Class<Object> that2 = Object.class;
    getClass().equals(that2); // False negative, if it is a Class<Object> then it cannot be a Class<MyClass>

    List<String> listOfStrings = getList();
    List<java.io.File> listOfFiles = getList();
    listOfStrings.equals(listOfFiles); // False negative, since String and File are not related

    List<Object> listOfObjects = getList();
    listOfObjects.equals(listOfStrings); // False negative, compliant if listOfObjects only contains strings, but it is not type-safe
    listOfStrings.equals(listOfObjects); // False negative, compliant if listOfObjects only contains strings, but it is not type-safe

    List<?> listOfObjectsExtended = listOfStrings;
    listOfObjectsExtended.equals(listOfStrings);


    object.hashCode();
  }

  public <T> void parameterizedMethod1(T o) {
    equals(o);
  }

  public <T extends String> void parameterizedMethod2(T o) {
    equals(o); // False negative, String and MyClass are unrelated
    o.equals(stringBuilder);
  }

  public <T> List<T> getList() {
    return new ArrayList<>();
  }

}
