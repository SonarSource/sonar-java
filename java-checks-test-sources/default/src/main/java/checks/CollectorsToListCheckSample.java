package checks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.val;

public class CollectorsToListCheckSample {

  void lombok_val() {
    // Lombok val is not supported, in this case the symbolType of the collect method invocation is unknown
    val unknownSymbolStream = Stream.of("A", "B", "C").collect(Collectors.toList());
  }

  static class ListWrapper {
    List<String> strings;
  }

  ListWrapper listWrapper = new ListWrapper();

  void noncompliant() {
    List<String> list1 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());


    // Not modifying the list
    list1.contains("B");

    List<String> list2 = Stream.of("A", "B", "C")
      .collect(Collectors.toUnmodifiableList());


    Stream.of("A", "B", "C")
      .collect(Collectors.toList());


    Stream.of("A", "B", "C")
      .collect(Collectors.toUnmodifiableList());


    List<List<String>> listOfLists = new ArrayList<>();
    // list1 appears in a call to List.add, but it is not the receiver, so it should not be interpreted as mutable:
    listOfLists.add(list1);

    listWrapper.strings = Stream.of("A", "B", "C").collect(Collectors.toList());
    // listWrapper.strings appears in a call to List.add, but it is not the receiver, so it should not be interpreted as mutable:
    listOfLists.add(listWrapper.strings);
  }

  void compliant_collections_methods() {
    var myMutableList = Stream.of("A", "B", "C")
      .collect(Collectors.toList());
    Collections.shuffle(myMutableList);

    var myMutableList2 = Stream.of("A", "B")
      .collect(Collectors.toList());
    Collections.rotate(myMutableList2, 2);

    var myMutableList3 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());
    Collections.addAll(myMutableList3, "D", "E");

    var myMutableList4 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());
    Collections.replaceAll(myMutableList4, "B", "D");

    var myMutableList5 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());
    Collections.reverse(myMutableList5);
  }

  void noncompliant_collections_methods() {
    var myMutableList = Stream.of("A", "B", "C")
      .collect(Collectors.toList());
    Collections.max(myMutableList);
    Collections.frequency(myMutableList, "A");
    Collections.synchronizedList(myMutableList);
    Collections.unmodifiableList(myMutableList);
  }

  private List<String> memberList;
  private List<String> memberListAccessedWithThis;
  List<String>[] arr;
  ListWrapper listWrapper2 = new ListWrapper();


  void compliant() {
    List<String> list1 = Stream.of("A", "B", "C").toList();

    List<String> list2 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    list2.add("X");

    List<String> list3 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    list3.retainAll(Arrays.asList("C", "D"));

    memberList = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    this.memberListAccessedWithThis = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    arr[0] = Stream.of("A", "B", "C").collect(Collectors.toList());

    listWrapper2.strings = Stream.of("A", "B", "C").collect(Collectors.toList());

    List<String> list4 = Stream.of("A", "B", "C")
      .collect(Collectors.toCollection(ArrayList::new));

    List<String> list5 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    list5.removeIf(s -> true);

    List<String> list6 = Stream.of("B", "C", "D")
      .collect(Collectors.toList());

    list6.add(0, "A");

    List<String> list7 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    list7.add("D");

    List<String> list8 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    list8.remove(0);

    List<String> list9 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    list9.remove("C");
  }

  void addX() {
    memberList.add("X");
    this.memberListAccessedWithThis.add("X");
    arr[0].add("X");
    listWrapper2.strings.add("X");
  }

  void FNs() {
    Collector<String, ?, List<String>> collector = Collectors.toUnmodifiableList();
    List<String> list1 = Stream.of("A", "B", "C").collect(collector); // FN because we don't track the collector through variables
  }

  private List<String> memberList2;

  List<String> FPs() {
    List<String> list1 = Stream.of("A", "B", "C")
      .collect(Collectors.toList());
    addX(list1);

    addX(Stream.of("A", "B", "C").collect(Collectors.toList()));

    memberList2 = Stream.of("A", "B", "C").collect(Collectors.toList());

    return Stream.of("A", "B", "C").collect(Collectors.toList());
  }

  void useFPs() {
    FPs().add("X");
  }

  void addX(List<String> string) {
    memberList.add("X");
  }

  void addX2() {
    getMemberList2().add("X"); // We don't detect this modification on memberList2 because we don't follow through the getter
  }

  List<String> getMemberList2() {
    return memberList2;
  }

  // Test that we don't throw an exception when List.add is called without a receiver
  private static class MyList extends ArrayList<String> {
    void addX() {
      add("X");
    }
  }

  Collection<CharSequence> upcast(Stream<String> stream) {
    return stream.collect(Collectors.toList());
  }

  Collection<CharSequence> noUpcast(Stream<CharSequence> stream) {
    return stream.collect(Collectors.toList());
  }

  Collection<CharSequence> upcastInlineStream() {
    return Stream.of(1, 2)
      .map(String::valueOf)
      .collect(Collectors.toList());
  }

  Collection rawReceiver() {
    return Stream.of(1, 2)
      .map(String::valueOf)
      .collect(Collectors.toList());
  }

  Object rawReceiverAndArgument(Stream stream) {
    return stream.collect(Collectors.toList());
  }
}
