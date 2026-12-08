package checks;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;

public class MapKeyNotComparableCheckSample {
  static class MyComparable implements Comparable {
    @Override
    public int compareTo(@NotNull Object o) {
      return 0;
    }
  }

  static class NonComparable {
    @Override
    public String toString() {
      return super.toString();
    }
  }

  static class NonComparable2 {
    @Override
    public String toString() {
      return super.toString();
    }
  }

  static class ParametrizedNonComparable<T> {
    @Override
    public String toString() {
      return super.toString();
    }
  }

  abstract class A implements Map<NonComparable, String> {

  }

  abstract static class ThreeTypeParams<Y, K, V> implements Map<K, V> {
  }

  static class FieldDecl {
    Map noParams = new HashMap();
    Map<NonComparable, Object> nonComparable = new HashMap<>();
    Map<MyComparable, Object> comparable = new HashMap<>();
    Map<ParametrizedNonComparable<String>, Object> parametrizedNonComparable = new HashMap<>();
    Map<MapKeyNotComparableCheckSample.NonComparable, Object> memberSelect = new HashMap<>();
    Map<?, Object> wildCard = new HashMap<>();
    ThreeTypeParams<Object, MyComparable, Object> threeTypeParams = null;
    HashMap<NonComparable, Object> nonInterface = new HashMap<>();

    Map<NonComparable, Object> twoLines =
      new HashMap<NonComparable, Object>();
    Object newMap = new HashMap<NonComparable, Object>();
    List<Map<NonComparable, MyComparable>> mapAsTypeParam = new LinkedList<>();

  }

  static class MethodDecl {
    Map<NonComparable, Object> buildNonComparableMap() {

      return null;
    }

    Map<MyComparable, Object> buildComaparableMap() {
      return null;
    }

    void highFunc(Function<Map<NonComparable, String>, String> f) {

    }

    // Should throw twice because NomComparable and NonComparable2 are different
    Map<NonComparable, Object> highFunc2

    (Function<Map<NonComparable2, String>, String> f) {


      return null;
    }
  }
}
