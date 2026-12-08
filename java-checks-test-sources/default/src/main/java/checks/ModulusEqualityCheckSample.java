package checks;

import java.util.Collection;
import java.util.List;
import java.util.Queue;

class ModulusEqualityCheckSample {

  boolean b;

  void myMethod(int x, int y, Integer z) {
     b = x % 2 == 1;

     b = x % 2 == -1;
     b = 2 % x == 1;
     b = 1 == x % 2;
     b = z.intValue() % 2 == 1;
     b = x % 2 == y;
     b = x % 2 == 0;
     b = x % 2 != 1;
     int i = 5;
     b = i % 2 == 1;
  }

  void myOtherMethod(Collection c, List l, String s, int[] a, Queue<String> q) {
    boolean b;
    b = c.size() % 2 == 1;
    b = s.length() % 2 == 1;
    b = a.length % 2 == 1;
    b = q.size() % 2 == 1;
    b = 2 % l.size() == 1;

    b = a.hashCode() % 2 == 1;
    b = c.hashCode() % 2 == 1;
    b = s.indexOf("") % 2 == -1;
  }
}
