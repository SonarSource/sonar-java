package checks;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CollectorsToListCheckSequencedSample {

  void noncompliant() {
    List<String> list = Stream.of("A", "B", "C")
      .collect(Collectors.toList());


    list.getFirst();
  }

  void compliant() {
    List<String> addFirst = Stream.of("B", "C", "D")
      .collect(Collectors.toList());

    addFirst.addFirst("A");

    List<String> addLast = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    addLast.addLast("D");

    List<String> removeFirst = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    removeFirst.removeFirst();

    List<String> removeLast = Stream.of("A", "B", "C")
      .collect(Collectors.toList());

    removeLast.removeLast();
  }
}
