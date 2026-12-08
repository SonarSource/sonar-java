package checks;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.WeakHashMap;

class KnownCapacityHashBasedCollectionCheckSample {

  private static final int cap = 1;

  void nonCompliant() {
    HashMap<String, String> quickFixable = new HashMap<>(100);
    //fix@map {{Replace with "HashMap.newHashMap".}}


    HashMap<String, String> hashMap = new HashMap<>(100);
    HashMap<String, String> hashMap2 = new HashMap<>(100);
    HashSet<String> hashSet2 = new HashSet<>(100);
    Integer capacity = 10;
    HashMap<String, String> hm = new HashMap<>(capacity);
    HashSet<String> hs = new HashSet<>(cap);
    WeakHashMap<String, String> whm = new WeakHashMap<>(2);
    LinkedHashMap<String, String> lhm = new LinkedHashMap<>(3);
    LinkedHashSet<String> lhs = new LinkedHashSet<>(3);
  }

  void compliant() {
    HashMap<String, String> hashMap = new HashMap<>();
    HashSet<String> hashSet = new HashSet<>();
    HashMap<String, String> hashMap2 = new HashMap<>(Map.of("key", "val"));
    HashSet<String> hashSet2 = new HashSet<>(Collections.singleton(""));
    WeakHashMap<String, String> whm2 = new WeakHashMap<>(2, 2f); 
  }

}
