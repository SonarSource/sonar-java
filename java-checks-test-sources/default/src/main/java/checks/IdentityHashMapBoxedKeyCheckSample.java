package checks;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

class IdentityHashMapBoxedKeyCheckSample {

  void boxedKeys(Map<Integer, String> source) {
    Map<Boolean, String> booleans = new IdentityHashMap<>();
    Map<Byte, String> bytes = new IdentityHashMap<>();
    Map<Character, String> characters = new IdentityHashMap<>();
    Map<Short, String> shorts = new IdentityHashMap<>();
    Map<Integer, String> integers = new IdentityHashMap<>();
    Map<Long, String> longs = new IdentityHashMap<>();
    Map<Float, String> floats = new IdentityHashMap<>();
    Map<Double, String> doubles = new IdentityHashMap<>();
    Map<Integer, String> explicit = new IdentityHashMap<Integer, String>();
    Map<Integer, String> copied = new IdentityHashMap<>(source);
    var inferred = new IdentityHashMap<Integer, String>();

  }

  void compliant() {
    Map<String, Boolean> boxedValue = new IdentityHashMap<>();
    Map<String, String> strings = new IdentityHashMap<>();
    Map<Object, String> objects = new IdentityHashMap<>();
    Map<Integer, String> hashMap = new HashMap<>();
    IdentityHashMap raw = new IdentityHashMap();
  }

  <T> void genericKey() {
    Map<T, String> generic = new IdentityHashMap<>();
  }
}
