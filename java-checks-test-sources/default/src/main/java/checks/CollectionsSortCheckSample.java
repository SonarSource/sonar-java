package checks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

class CollectionsSortCheckSample {

  void noncompliant(List<String> myList, Comparator<String> myComparator) {
    Collections.sort(myList);

    // fix@qf1 {{Replace with "List.sort()"}}

    Collections.sort(myList, Comparator.naturalOrder());

    // fix@qf2 {{Replace with "List.sort()"}}

    Collections.sort(myList, myComparator);

    // fix@qf3 {{Replace with "List.sort()"}}

  }

  void noncompliantSubtypes() {
    ArrayList<String> arrayList = new ArrayList<>();
    Collections.sort(arrayList);


    LinkedList<Integer> linkedList = new LinkedList<>();
    Collections.sort(linkedList);

  }

  void noncompliantMethodReturn() {
    Collections.sort(getList());

  }

  void noncompliantComplexExpression(boolean flag, List<String> a, List<String> b) {
    Collections.sort(flag ? a : b);

    // fix@qf4 {{Replace with "List.sort()"}}

  }

  void noncompliantFullyQualified(List<String> myList) {
    java.util.Collections.sort(myList);
  }

  void compliant(List<String> myList, Comparator<String> comparator) {
    myList.sort(null);
    myList.sort(comparator);
    Collections.shuffle(myList);
    Collections.reverse(myList);
    Collections.unmodifiableList(myList);
    int[] array = {3, 1, 2};
    Arrays.sort(array);
  }

  void compliantCustomClass(List<String> list) {
    MyCollections.sort(list);
  }

  private List<String> getList() {
    return new ArrayList<>();
  }

  static class MyCollections {
    static <T> void sort(List<T> list) {
    }
  }
}
