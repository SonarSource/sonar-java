package checks;

import java.util.Enumeration;
import java.util.Iterator;

class S1150_A implements S1150_Foo,
                   Enumeration,

                   Iterable {

  @Override public Iterator iterator() { return null; }
  @Override public boolean hasMoreElements() { return false; }
  @Override public Object nextElement() { return null; }
}

class S1150_B implements S1150_Foo {
  @Override public boolean hasMoreElements() { return false; }
  @Override public Object nextElement() { return null; }
}

class S1150_C {}

enum S1150_D implements Enumeration<Integer> {
  ;

  @Override public boolean hasMoreElements() { return false; }
  @Override public Integer nextElement() { return null; }
}

class S1150_E implements java.util.Enumeration {
  @Override public boolean hasMoreElements() { return false; }
  @Override public Object nextElement() { return null; }
}

class S1150_F implements java.util.function.Function<String, String> {
  @Override public String apply(String t) { return null; }
}

interface S1150_Foo extends Enumeration {}
