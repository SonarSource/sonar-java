package checks;

import java.util.Enumeration;

class ForLoopIncrementAndUpdateCheckSample {

  Object foo() {
    int i = 0, j = 0, k = 0, l = 0;
    A a = new A(), p, h = new A();
    int[] m = new int[1000];

    for (i = 0; i< 10; j++, m[0]++) {

      i++;

    }
    for (i = 0; i< 10; j++) {
      if (blah()) {
        i++;
      } else {
        i += 14;
      }
    }

    for (i = 0; i< 10; i++, j++) {}
    for (i = 0; i< 10; i++) {}
    for (i = 0; k< 10 && l<10 ; l++) {}
    for (i = 0; k< 10 && l<10 ; i++, j++, l++) {}
    for (i = 0; k< 10 ; i++, j++, l++) {}
    for (i = 0; k< 10 && l<10; i++, j++) {

      l -= 42;
      k++;

    }
    for (i = 0; k< 10 && l<10; i++, j++) {

      l--;

      k++;

    }
    for (i = 0; i< 10; i+= 2) {}
    for (i = 0; i< 10; a.myField+= 2) {}
    for (i = 0; i< 10; a.myField++) {}
    for (i = 0; a.myField < 10; a.myField++) {}
    for (i = 0; a.myField < 10; j++) {
      (a.myField)++;
    }

    for (i = 0; j < 10 && l < 10 && i < 50; k++) {
      m[0]++;
      m[l++] = 0;
      if (blah()) {
        i++;
      }
    }

    for(i = 0; i<10; foo()) {}
    for (; !a.foo(); l++) {}
    for (; blah(); l++) {}
    for (; (p = h.next()) != null; h = p) {}
    for (; new A().foo(); l++) {}

    for (Enumeration serverIds = a.next().keys(); serverIds.hasMoreElements();) {}
    for (ExecutionState current = state; !current.equals(this); current = current.parentState) {}
    for (Integer integer = 0; integer.longValue() < 100L ; integer += 1) {}
    for (int inc = 2; ; inc++) {
      if (someCondition(inc)) {
        return something;
      }
    }
  }

  private boolean blah() { return true; }
  private boolean someCondition(int i) { return true; }

  Object something;
  ExecutionState state;

  class ExecutionState {
    ExecutionState parentState;
  }

  class A {
    int myField;
    boolean foo() { return true; }
    A next() { return null; }
    Enumeration keys() { return null; }
  }
}
