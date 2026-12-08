package checks;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

class S9411CheckSample {

  String suffix = "_suffix";

  void noncompliant(List<String> list) {
    for (int i = 0; i < list.size(); i++) {

      list.set(i, list.get(i).toUpperCase());
    }
  }

  void noncompliantStaticMethod(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, transform(list.get(i)));
    }
  }

  void noncompliantTrim(List<String> names) {
    for (int i = 0; i < names.size(); i++) {
      names.set(i, names.get(i).trim());
    }
  }

  void noncompliantPrefixIncrement(List<String> list) {
    for (int i = 0; i < list.size(); ++i) {
      list.set(i, list.get(i) + suffix);
    }
  }

  void noncompliantArrayList(ArrayList<String> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i).toLowerCase());
    }
  }

  void compliantReplaceAll(List<String> list) {
    list.replaceAll(String::toUpperCase);
  }

  void compliantNoGet(List<String> list, String defaultValue) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, defaultValue);
    }
  }

  void compliantConditionalSet(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      if (list.get(i).isEmpty()) {
        list.set(i, "default");
      }
    }
  }

  void compliantExtraStatement(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      System.out.println(list.get(i));
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantNotStartingAtZero(List<String> list) {
    for (int i = 1; i < list.size(); i++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantPartialIteration(List<String> list) {
    for (int i = 0; i < list.size() - 1; i++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantDifferentSetIndex(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(0, list.get(i).toUpperCase());
    }
  }

  void compliantDifferentListForSet(List<String> list, List<String> other) {
    for (int i = 0; i < list.size(); i++) {
      other.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantDifferentListForGet(List<String> list, List<String> other) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, other.get(i).toUpperCase());
    }
  }

  void compliantForEach(List<String> list) {
    for (String s : list) {
      System.out.println(s.toUpperCase());
    }
  }

  void compliantArray(String[] arr) {
    for (int i = 0; i < arr.length; i++) {
      arr[i] = arr[i].toUpperCase();
    }
  }

  void compliantWithBreak(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i).toUpperCase());
      break;
    }
  }

  void compliantWithContinue(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      if (list.get(i) == null) continue;
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantWithReturn(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i).toUpperCase());
      return;
    }
  }

  void compliantCounterModified(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i).toUpperCase());
      i++;
    }
  }

  void compliantMultipleInitializers() {
    List<String> list = new ArrayList<>();
    for (int i = 0, j = 0; i < list.size(); i++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantMultipleUpdates(List<String> list) {
    int j = 0;
    for (int i = 0; i < list.size(); i++, j++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantListIterator(List<String> list) {
    ListIterator<String> it = list.listIterator();
    while (it.hasNext()) {
      it.set(it.next().toUpperCase());
    }
  }

  void compliantIndexUsedInArithmetic(List<Integer> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i) + i);
    }
  }

  void compliantIndexUsedInAnotherGet(List<Integer> list, List<Integer> weights) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i) * weights.get(i));
    }
  }

  void compliantNonMatchingGetIndex(List<Integer> list) {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i) + list.get(i - 1));
    }
  }

  void noncompliantGreaterThan(List<String> list) {
    for (int i = 0; list.size() > i; i++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantNoCondition(List<String> list) {
    for (int i = 0; ; i++) {
      if (i >= list.size()) break;
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantNonListSizeCall(List<String> list) {
    int n = list.size();
    for (int i = 0; i < n; i++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantChainedReceiver(List<String> list) {
    for (int i = 0; i < getList().size(); i++) {
      getList().set(i, getList().get(i).toUpperCase());
    }
  }

  void noncompliantBodyNotBlock(List<String> list) {
    for (int i = 0; i < list.size(); i++)
      list.set(i, list.get(i).trim());
  }

  void compliantBodyNotBlockNoGet(List<String> list, String val) {
    for (int i = 0; i < list.size(); i++)
      list.set(i, val);
  }

  void compliantBodyDeclaration(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      String s = list.get(i).toUpperCase();
    }
  }

  void compliantSetNotOnList(List<String> list) {
    for (int i = 0; i < list.size(); i++) {
      set(i, list.get(i).toUpperCase());
    }
  }

  void compliantIncrementNotMatching(List<String> list) {
    int j = 0;
    for (int i = 0; i < list.size(); j++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  void compliantCheckedException(List<String> list) throws URISyntaxException {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, new URI(list.get(i)).toString());
    }
  }

  void compliantMethodThrowsCheckedException(List<String> list) throws IOException {
    for (int i = 0; i < list.size(); i++) {
      list.set(i, parseWithException(list.get(i)));
    }
  }

  void compliantNonEffectivelyFinalVariable(List<String> list) {
    String prefix = "a";
    prefix = "b";
    for (int i = 0; i < list.size(); i++) {
      list.set(i, prefix + list.get(i));
    }
  }

  void compliantModifiedLocalInValue(List<String> list) {
    int count = 0;
    for (int i = 0; i < list.size(); i++) {
      list.set(i, list.get(i) + count++);
    }
  }

  void compliantCounterDeclaredOutsideLoop(List<String> list) {
    int i;
    for (i = 0; i < list.size(); i++) {
      list.set(i, list.get(i).toUpperCase());
    }
  }

  private List<String> getList() {
    return new ArrayList<>();
  }

  private void set(int i, String val) {
  }

  private static String transform(String s) {
    return s.trim().toLowerCase();
  }

  private static String parseWithException(String s) throws IOException {
    return s.trim();
  }
}
