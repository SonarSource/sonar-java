package checks;

import java.util.Collections;
import java.util.List;

public class AssertOnBooleanVariableCheckSample {
  void foo(AssertOnBooleanVariableCheckSample a, boolean b, List<Object> myList) {
    assert myList.remove(myList.get(0));

    assert myList.remove(myList.remove(1));


    assert myList.add(new Object());
    assert myList.retainAll(Collections.singleton(new Object()));
    assert deleteStuff();
    assert stuffToRemove();
    assert updateIfValid(false);
    assert setValue();

    assert bar() > 1 ? doNothing() : deleteStuff();


    assert bar() == 0;
    assert new AssertOnBooleanVariableCheckSample() {
      @Override
      boolean deleteStuff() {
        // do nothing
        return false;
      }
    }.bar() != 14;

    boolean removed = myList.remove(myList.get(0));
    assert removed;

    int i = 0;
    assert (removed = b);
    assert i++ == 14;
  }

  int bar() {
    return 1;
  }

  boolean setValue() { return false; }
  boolean doNothing() { return false; }
  boolean deleteStuff() { return false; }
  boolean stuffToRemove() { return false; }
  boolean updateIfValid(boolean b) { return false; }
}
