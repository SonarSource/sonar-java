package checks;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Period;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.checkerframework.checker.nullness.qual.Nullable;

class S2201_IgnoredReturnValueCheckSample {
  List<String> list;
  HashSet<String> set;
  Map<Object, Object> map;
  HashMap<Object, Object> hashmap;
  void voidMethod() {}
  int intMethod() { return 0; }
  void foo() {
    int a = intMethod();
    intMethod();
    voidMethod();
    new S2201_IgnoredReturnValueCheckSample().intMethod();
    new S2201_IgnoredReturnValueCheckSample().voidMethod();
    Integer.valueOf("1").byteValue();
    "plop".replace('p', 'b');

    new RuntimeException("plop").getStackTrace()[0].getClassName();
    a++;
    list.stream().filter(s -> s.length() > 4).map(String::length).forEach(i -> {System.out.println(i);});

    DayOfWeek.of(5);
    Duration.ofDays(5);
    Instant.now();
    LocalDate.now();
    LocalDateTime.now();
    LocalTime.now();
    Month.of(11).minus(12);
    MonthDay.now().withMonth(11);
    OffsetDateTime.now().minusDays(2);
    OffsetTime.now();
    Period.ofDays(2);
    Year.now();
    YearMonth.now();
    ZonedDateTime.now();
    BigInteger.valueOf(12L).add(BigInteger.valueOf(12563159));
    BigDecimal.valueOf(12L).add(BigDecimal.valueOf(12563159));

    Optional<String> o = Optional.empty();
    o.map(String::toString);
    com.google.common.base.Optional<String> o2 = com.google.common.base.Optional.absent();
    o2.transform(@Nullable String::toString);

    String s = "s";
    s.intern();

    Character c = Character.valueOf('c');
    c.toChars(0, new char[42], 21);
    s.getBytes(java.nio.charset.Charset.forName("UTF-8"));

    list.size();
    list.iterator();
    list.contains(new Object());
    list.toArray();

    set.containsAll(Collections.singletonList(new Object()));
    set.isEmpty();

    map.get("yolo");
    map.getOrDefault("yolo", "yes");
    map.size();
    map.isEmpty();
    hashmap.values();
    hashmap.keySet();
    hashmap.entrySet();
    hashmap.containsValue(new Object());
    hashmap.containsKey(new Object());

    Object[] arr = new Object[42];

    set.add("hello");
    list.toArray(arr);
    map.put(new Object(), null);
  }

  private boolean textIsInteger(String textToCheck) {

    try {
      Integer.parseInt(textToCheck, 10); // OK
      textToCheck.getBytes(java.nio.charset.Charset.forName("UTF-8"));
      return true;
    } catch (NumberFormatException ignored) {
      return false;
    } catch (Exception e) {
      // do nothing
    }
    try {
      Integer.parseInt(textToCheck, 10);
      textToCheck.getBytes(java.nio.charset.Charset.forName("UTF-8"));
      return true;
    } finally {
      // do something
    }
  }

  private void putIfAbsentTest() {
    final java.util.concurrent.ConcurrentMap<String, String> map1 = new java.util.concurrent.ConcurrentHashMap<>();
    map1.putIfAbsent("val", "val");
  }

  void streamTerminals() {
    Stream.of("a", "b", "c").toArray();
    Stream.of("a", "b", "c").reduce((a,b) -> a+b);
    Stream.of("a", "b", "c").collect(Collectors.joining());
    Stream.of("a", "b", "c").collect(Collectors.toList());
    Stream.of("a", "b", "c").collect(Collectors.toCollection(ArrayList::new));
    Stream.of("a", "b", "c").collect(Collectors.toCollection(() -> new ArrayList<>()));
    Stream.of("a", "b", "c").collect(Collectors.toMap(s -> s, s -> s, (s1,s2) -> s1+s2, HashMap::new));
    Stream.of("a", "b", "c").collect(ArrayList::new, List::add, List::addAll);
    Stream.of("a", "b", "c").min(Comparator.naturalOrder());
    Stream.of("a", "b", "c").max(Comparator.naturalOrder());
    Stream.of("a", "b", "c").count();
    Stream.of("a", "b", "c").anyMatch(s -> s.length() > 1);
    Stream.of("a", "b", "c").allMatch(String::isEmpty);
    Stream.of("a", "b", "c").noneMatch(String::isBlank);
    Stream.of("a", "b", "c").findFirst();
    Stream.of("a", "b", "c").findAny();
    Stream.of("a", "b", "c").toList();

    // We don't look inside anonymous classes or lambdas with a block body because getting the return value out of them
    // would be annoying and I don't expect this usage to come up much
    Stream.of("a", "b", "c").collect(Collectors.toCollection(() -> { return new ArrayList<>(); })); // FN
    Stream.of("a", "b", "c").collect(Collectors.toCollection(new Supplier<>() { // FN
      @Override
      public Collection<String> get() {
        return new ArrayList<>();
      }
    }));

    List < String > myList = new ArrayList<>();
    Stream.of("a", "b", "c").collect(Collectors.toCollection(() -> myList));

    Map<String, String> myMap = new HashMap<>();
    Stream.of("a", "b", "c").collect(Collectors.toMap(s -> s, s -> s, (s1, s2) -> s1+s2, () -> myMap));

    Stream.of("a", "b", "c").collect(() -> myList, List::add, List::addAll);

    Stream.of("a", "b", "c").collect(this::makeList, List::add, List::addAll); // FN because we don't follow methods to check whether they return a new or existing collection

    Collector collector = Collectors.toCollection(() -> myList);
    Stream.of("a", "b", "c").collect(collector);
  }

  List<String> makeList() {
    return new ArrayList<>();
  }

  void validateValue(Object o){
    Optional.ofNullable(o).orElseThrow();
  }
}
