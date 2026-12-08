package checks;

import com.google.common.collect.Maps;
import java.util.Map;

class IdentityHashMapBoxedKeyCheckGuavaSample {

  void boxedKeys() {
    Map<Boolean, String> booleans = Maps.newIdentityHashMap();

    Map<Byte, String> bytes = Maps.newIdentityHashMap();
    Map<Character, String> characters = Maps.newIdentityHashMap();
    Map<Short, String> shorts = Maps.newIdentityHashMap();
    Map<Integer, String> integers = Maps.newIdentityHashMap();
    Map<Long, String> longs = Maps.newIdentityHashMap();
    Map<Float, String> floats = Maps.newIdentityHashMap();
    Map<Double, String> doubles = Maps.newIdentityHashMap();
  }

  void compliant() {
    Map<String, Boolean> boxedValue = Maps.newIdentityHashMap();
    Map<String, String> strings = Maps.newIdentityHashMap();
    Map<Object, String> objects = Maps.newIdentityHashMap();
  }

  <T> void genericKey() {
    Map<T, String> generic = Maps.newIdentityHashMap();
  }
}
