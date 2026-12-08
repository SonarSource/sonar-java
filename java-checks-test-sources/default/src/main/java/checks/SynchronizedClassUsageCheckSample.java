package checks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.Vector;

public class SynchronizedClassUsageCheckSample {

  public SynchronizedClassUsageCheckSample() {}

  interface IA {


    Vector f3(Vector a);
  }

  class A implements IA {
    List a = new Vector();



    Vector a1 = new Vector();




    Hashtable a2 = new Hashtable();

    Map a3 = new Hashtable();
    Hashtable a4 = foo();
    HashMap a5 = new HashMap();
    ArrayList a6 = new ArrayList();
    Vector<Integer> a7;


    StringBuffer a8 = new StringBuffer();


    java.util.Stack a9 = new java.util.Stack();

    List l = null;
    List<Object> listeners = getVector();

    A(Vector v) {
      a = v;
      new antlr.collections.impl.Vector().capacity();
    }

    private static Hashtable foo() {
      return null;
    }

    private void f() {
      System.out.println(Vector.class);
      a.addAll(new java.util.Vector());
      java.util.Vector<Integer> result = null;
      List result2 = new java.util.Vector<Integer>();
    }

    private Vector getVector() {

      return new Vector();
    }

    public Vector a10;

    public java.util.Stack f2() {
      return null;
    }

    public void f(Vector a) {

    }

    @Override
    public Vector f3(Vector a) {
      Vector b = new Vector();
      Hashtable ht;

      class Anonymous implements IA{
        @Override
        public Vector f3(Vector a) {
          Vector b = new Vector();
          Hashtable ht;
          return null;
        }
      }

      Vector b2 = new Vector();
      return b;
    }
    public void f(Integer i) {
    }
  }

  interface AInterface {

    Vector a(Vector a);
  }

  enum AEnum implements AInterface {
    A,B,C;

    Vector a;

    Vector b() {
      return null;
    }

    @Override
    public Vector a(Vector a) {
      return null;
    }
  }

  class B {
    class Stack {}
    B() {}
    void foo(Stack stack) {
    }
  }

  class MyVector<T> extends Vector<T> {
  }

  class InferedTypeFromLambda {
    void foo(Vector<Vector<String>> v) {
      Collections.sort(v, (s1, s2) -> -1);
      Collections.sort(v, (Vector<String> s1, Vector<String> s2) -> -1);
      Collections.sort(v, (Vector<String> s1, Vector<String> s2) -> {


        Vector<String> x = s1;
        return -1;
      });
    }
  }
  class InvokeStringBufferMethod {
    String fComponents[] = new String[]{"Hello"};

    public String toString() {


      StringBuffer buf = new StringBuffer();

      for (int i = 0; i < fComponents.length; i++) {
        buf.append(fComponents[i]);
      }

      return buf.toString();
    }
  }
}


