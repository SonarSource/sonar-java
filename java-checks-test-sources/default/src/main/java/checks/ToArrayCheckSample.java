package checks;

import java.util.Collection;
import java.util.List;
import java.util.Set;

class ToArrayCheckSample<T> {
  <E extends T> Object[] foo(List<String> listOfString, List<String> listOfNumber, Set rawSet, Collection<E> col) {
    String[] a1 = (String[]) listOfString.toArray();

    // fix@qf1 {{Pass "new String[0]" as argument}}


    Number[] a21 = (Number[])       listOfNumber.toArray();

    // fix@qf2 {{Pass "new Number[0]" as argument}}


    Number[] a22 = (Number[]) rawSet.toArray();

    // fix@qf3 {{Pass "new Number[0]" as argument}}

    // Only one edit, can not remove cast without compilation error
    Number[] a23 = (Number[]) col.toArray();

    // fix@qf4 {{Pass "new Number[0]" as argument}}



    Object[] a3 = listOfString.toArray();
    String[] a4 = listOfString.toArray(new String[0]);
    Object[] a5 = (Object[]) listOfString.toArray();
    E[] a6 = (E[]) col.toArray();
    Object o = (Object) listOfString.toArray();

    Number[] a7 = (Number[]) rawSet.toArray(new Number[0]);
    Number[] a8 = col.toArray(new Number[0]);

    return listOfString.toArray();
  }

  abstract class MySet<P> implements Set<P> {
    void callToArray() {
      String[] a1 = (String[]) toArray();
      String[] a2 = toArray(new String[0]);
    }
  }
}
