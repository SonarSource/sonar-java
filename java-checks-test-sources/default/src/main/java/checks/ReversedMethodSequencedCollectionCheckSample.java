package checks;

import java.util.List;
import java.util.ListIterator;

public class ReversedMethodSequencedCollectionCheckSample {

  void printLastToFirst(List<String> list, ListIterator<String> listIterator) {
    for (var it = list.listIterator(list.size()); it.hasPrevious(); ) {

      // instead of manually iterating the list in reverse.}}
      var element = it.previous();
    }

    // for each statement
    for (var element : list) {

    }

    int size = list.size();
    for (var it = list.listIterator(size); it.hasPrevious(); ) {
      var element = it.previous();
    }

    // for each statement
    for (var element : list.reversed()) {
    }

  }

  void coverage(List<String> list, ListIterator<String> iterator) {
    boolean isTrue = false;
    for (var it = list.listIterator(list.size()); isTrue; ) {
      var element = it.previous();
    }

    for (var it = list.listIterator(list.size()); getBoolean(); ) {
      var element = it.previous();
    }

    for (; iterator.hasPrevious(); ) {
      var element = iterator.previous();
    }

    for (int a; iterator.hasPrevious(); ) {
      var element = iterator.previous();
    }

    int c = 0;
    for (c++; iterator.hasPrevious(); ) {
      var element = iterator.previous();
    }

    for (int a = getInt(); iterator.hasPrevious(); ) {
      var element = iterator.previous();
    }

    for (int a = 1; iterator.hasPrevious(); ) {
      var element = iterator.previous();
    }

    for (var it = list.listIterator(getInt()); it.hasPrevious(); ) {
      var element = it.previous();
    }

    for (var it = list.listIterator(5); it.hasPrevious(); ) {
      var element = it.previous();
    }

    for (var it = list.listIterator(list.size()); it.hasPrevious(); ) {
    }

    for (var it = list.listIterator(list.size()); it.hasPrevious(); ) {
      it.previous();
      it.previous();
    }

    for (var it = list.listIterator(list.size()); ; ) {
      var element = it.previous();
    }
  }

  boolean getBoolean() {
    return false;
  }

  int getInt() {
    return 0;
  }
}
