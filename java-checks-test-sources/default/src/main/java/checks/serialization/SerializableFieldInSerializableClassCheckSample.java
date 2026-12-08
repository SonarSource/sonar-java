package checks.serialization;

import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableMultiset;
import com.google.common.collect.ImmutableRangeMap;
import com.google.common.collect.ImmutableRangeSet;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableTable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Stateful;
import javax.inject.Inject;
import org.apache.wicket.markup.html.panel.GenericPanel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.stereotype.Component;

class Address {
}
class Person implements Serializable {
  Address address;

  SerializableFieldInSerializableClassCheckSampleA a;
  static Address address2;
  transient Address address3;
}
enum SerializableFieldInSerializableClassCheckSampleA {
  B;
  Address address;
  Address[][] addressArray;
}

class Person2 implements Serializable {
  Address address;
  transient Address address2;
  private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {}
  private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {}
}
interface MyCustomInterface extends Serializable {}
class Person3 implements MyCustomInterface {
  Address address;
}
class Person4<T extends Serializable, S extends Address> implements MyCustomInterface {
  T t;
  S s;
}
class Person5 implements Serializable {
  int[][] matrix;
  Integer integer;
}

class SerializableFieldInSerializableClassCheckSampleB<T> {}

class Person6<E, F extends Serializable> implements Serializable {
  private SerializableFieldInSerializableClassCheckSampleB<Object> bs;
  private List<Person6> persons;
  private List things;
  private List<MyObject> objects;
  private List<? extends MyObject> otherObjects;
  private List<? extends Person6> otherPersons;
  private List<? extends E> otherThings;
  private List<? extends F> otherSerializableThings;
  private List<?> otherUnknown;
  private List<? super F> super1;
  private List<? super E> super2;

  public List<Person6> persons1;
  transient public List<Person6> persons2;
  private List<Person6> persons3 = new ArrayList<>();
  private List<Person6> persons4 = new MyNonSerializableList<>();
}

class Person6_1<T extends MySimpleInterface & Serializable> implements Serializable {
  T t;
}

class Person6_2<T extends Serializable & MySimpleInterface> implements Serializable {
  T t;
}

class Person7 implements Serializable {
  private Map<Object, Object> both;
  private Map<String, Object> right;
  private Map<Object, String> left;
  private Map<String, String> ok;

  private Map<String, List<String>> nestedOk;
  private Map<String, List<Object>> nestedLeft;

  private Map<String, String> nok1 = new MyNonSerializableMap<>();
  private MyNonSerializableMap<String, String> nok2;

  void foo() {
    ok = new MyNonSerializableMap<>();
    nok2 = new MyNonSerializableMap<>();
    ok = nok2;
    ok = null;
    ok = bar();
    ok = MyAbstractNonSerializableMap.foo();
    ok = new HashMap<>();
    if (ok.isEmpty()) {
      Object myVar = ok;
    }
  }

  Map bar() {
    return null;
  }
}

class Person8 implements Serializable {
  @Inject Address address;
  @jakarta.inject.Inject Address jakartaAddress;

  @EJB Address address2;

  @Inject Address address3;
  @jakarta.inject.Inject Address jakartaAddress4;

  @EJB Address address4;

  @Deprecated Address address5;
}

class Person9999 implements Serializable {
  Address address;
  @EJB Address address2;

  Address address3;
  @EJB Address address4;

  @Deprecated Address address5;

  @Inject
  public Person9999(Address address) {
    this.address = address;
  }

  @Inject
  public void setAddress3(Address address3) {
    this.address3 = address3;
  }
  @jakarta.inject.Inject
  public void jakartaSetAddress3(Address address3) {
    this.address3 = address3;
  }
}

class Person999 implements Serializable {
  Address address;

  @Inject
  public Person999(Address address) {
  }
}

class JakartaPerson999 implements Serializable {
  Address address;

  @jakarta.inject.Inject
  public JakartaPerson999(Address address) {
  }
}

class Person99 implements Serializable {
  Address address;

  @Inject
  public Person99(Address _address) {
    int i = 0;
    address = _address;
    i = 5;
  }
}

class JakartaPerson99 implements Serializable {
  Address address;

  @jakarta.inject.Inject
  public JakartaPerson99(Address _address) {
    int i = 0;
    address = _address;
    i = 5;
  }
}

class Person777 implements Serializable {
  Address address;
  Address address1;

  public Person777(Address _address, Address _address1) {
    int i = 0;
    address = _address;
    address1 = _address1;
    i = 5;
  }

  @Inject
  public Person777(Address _address) {
    int i = 0;
    address = _address;
    i = 5;
  }
}

class JakartaPerson777 implements Serializable {
  Address address;
  Address address1;

  public JakartaPerson777(Address _address, Address _address1) {
    int i = 0;
    address = _address;
    address1 = _address1;
    i = 5;
  }

  @jakarta.inject.Inject
  public JakartaPerson777(Address _address) {
    int i = 0;
    address = _address;
    i = 5;
  }
}

class IncompleteSerializableMethods1 implements Serializable {
  Address address;
  private void writeObject(java.io.ObjectOutputStream out) {}
  private void readObject(java.io.ObjectInputStream in) throws java.io.IOException {}
}

class IncompleteSerializableMethods2 implements Serializable {
  Address address;
  private void writeObject(java.io.ObjectOutputStream out) throws ClassCastException {} // wrong thrown type
  private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {}
}
class MyServlet extends javax.servlet.http.HttpServlet {
  private Map<String, String> nok1 = new MyNonSerializableMap<>();
}

class Person9 implements Serializable {
  private HashMap<Object, Object> both2;
  private ArrayList<Object> objects2;
  private ArrayList<String> lines = null;
}

class MyObject {

}

interface MySimpleInterface {

}

class MyNonSerializableList<E> implements List<E> {
  MyNonSerializableList() {}

  @Override
  public int size() {
    return 0;
  }

  @Override
  public boolean isEmpty() {
    return false;
  }

  @Override
  public boolean contains(Object o) {
    return false;
  }

  @Override
  public Iterator<E> iterator() {
    return null;
  }

  @Override
  public Object[] toArray() {
    return new Object[0];
  }

  @Override
  public <T> T[] toArray(T[] a) {
    return null;
  }

  @Override
  public boolean add(E e) {
    return false;
  }

  @Override
  public boolean remove(Object o) {
    return false;
  }

  @Override
  public boolean containsAll(Collection<?> c) {
    return false;
  }

  @Override
  public boolean addAll(Collection<? extends E> c) {
    return false;
  }

  @Override
  public boolean addAll(int index, Collection<? extends E> c) {
    return false;
  }

  @Override
  public boolean removeAll(Collection<?> c) {
    return false;
  }

  @Override
  public boolean retainAll(Collection<?> c) {
    return false;
  }

  @Override
  public void clear() {

  }

  @Override
  public E get(int index) {
    return null;
  }

  @Override
  public E set(int index, E element) {
    return null;
  }

  @Override
  public void add(int index, E element) {

  }

  @Override
  public E remove(int index) {
    return null;
  }

  @Override
  public int indexOf(Object o) {
    return 0;
  }

  @Override
  public int lastIndexOf(Object o) {
    return 0;
  }

  @Override
  public ListIterator<E> listIterator() {
    return null;
  }

  @Override
  public ListIterator<E> listIterator(int index) {
    return null;
  }

  @Override
  public List<E> subList(int fromIndex, int toIndex) {
    return null;
  }
}

class MyNonSerializableMap<K, V> implements Map<K, V> {
  MyNonSerializableMap() {}

  @Override
  public int size() {
    return 0;
  }

  @Override
  public boolean isEmpty() {
    return false;
  }

  @Override
  public boolean containsKey(Object key) {
    return false;
  }

  @Override
  public boolean containsValue(Object value) {
    return false;
  }

  @Override
  public V get(Object key) {
    return null;
  }

  @Override
  public V put(K key, V value) {
    return null;
  }

  @Override
  public V remove(Object key) {
    return null;
  }

  @Override
  public void putAll(Map<? extends K, ? extends V> m) {

  }

  @Override
  public void clear() {

  }

  @Override
  public Set<K> keySet() {
    return null;
  }

  @Override
  public Collection<V> values() {
    return null;
  }

  @Override
  public Set<Entry<K, V>> entrySet() {
    return null;
  }
}

class MyAbstractNonSerializableMap<K,V> extends MyNonSerializableMap<K,V> {
  static MyAbstractNonSerializableMap foo() {
    return null;
  }
}

class A implements java.io.Serializable {
  private NonSerializableInterface field = new SerializableImpl();
  private final NonSerializableInterface field1 = new SerializableImpl();
  private NonSerializableInterface field2;
  private NonSerializableInterface field3 = init();
  private NonSerializableInterface field4 = initWithSerializable();
  private final NonSerializableInterface field5 = initWithSerializable();
  private final NonSerializableInterface field6 = init();

  private NonSerializableInterface init() {
    throw new RuntimeException();
  }

  private SerializableImpl initWithSerializable() {
    throw new RuntimeException();
  }

  void mess() {
    field = null;
    field4 = null;
  }
}

class SerializableImpl implements NonSerializableInterface, java.io.Serializable {
  @Override public void doSomething() { }
}

interface NonSerializableInterface {
  void doSomething();
}

@Component
class MyBean {
}

class WicketComponentWithSpringBean extends GenericPanel<String> {

  @SpringBean
  private MyBean myBean;

  public WicketComponentWithSpringBean(String id) {
    super(id);
  }
}

class GuavaImmutable implements Serializable {
  ImmutableList<String> immutableList;
  ImmutableSet<String> immutableSet;
  ImmutableCollection<String> immutableCollection;
  ImmutableMap<String, String> immutableMap;
  ImmutableBiMap<String, String> immutableBiMap;
  ImmutableMultiset<String> immutableMultiset;

  ImmutableRangeMap<String, String> immutableRangeMap;
  ImmutableRangeSet<String> immutableRangeSet;
  ImmutableTable<String, String, String> immutableTable;
  ImmutableMultimap<String, String> immutableMultimap;
}

@Stateful
class ResourceAnnotationMakesClassSerializable implements Serializable
{
  @Resource
  private Object first;
  @javax.annotation.Resource
  private Object second;

  @jakarta.annotation.Resource
  private Object third;
}
