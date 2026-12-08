package checks;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class A {
  void fun() {
    Function<String, String> method = x -> unknown(x);
    Supplier<Unknown> constructor1 = () -> new Unknown();
    Supplier<Unknown> constructor2 = () -> new AnyClass.Unknown();

    Arrays.asList(new A()).stream().filter(a -> a.coolerThan(0, a));

  }

  void biConsumer(BiConsumer consumer) {
  }

  void runnable(Runnable runnable) {
  }






  public interface Query extends Unwrappable {
    Collection<String> keys();
    default String get(String name) {
    }

    default Map<String, String> keyValues() {
      return keys().stream().collect(Collectors.toMap(key -> key, key -> get(key)));
    }

    default void process(String s1, String s2, int i){}
    default void fun2(){
      IntStream.range(1, 5).forEach(i -> { process("foo", "bar", i); });
      biConsumer((xParam, y) -> unknown(xParam , y));
      biConsumer((x, y) -> unknown(y , x));
      biConsumer((x, y) -> unknown(y));
      biConsumer((x,y) -> new ClassTree(x, y));
      biConsumer((x,y) -> new ClassTree(y, x));
      biConsumer((x,y) -> new ClassTree(x, y) {
        //can get some capture
      });
      runnable(() -> unknown());
    }
  }

  void nullChecks(List<String> strings, String s2) {
    strings.stream().filter(s -> (s) == null);
  }

  void append(StringBuilder sb, List<Object> list) {
    list.forEach(item -> sb.append("\n").foo.append(item));
    list.forEach(item -> this.append(item));
  }
}

class B {
  String str;
  String toUpperCase() { return str.toUpperCase(); }
}

class C extends B {
  B b1;
  static B b2;
  final B b3 = new B();

  public void foo() {
    java.util.function.Supplier<String> s0 = () -> b1.toUpperCase();
    java.util.function.Supplier<String> s1 = () -> b2.toUpperCase();
    java.util.function.Supplier<String> s2 = () -> b3.toUpperCase();
    java.util.function.Supplier<String> s3 = () -> this.toUpperCase();
    java.util.function.Supplier<String> s4 = () -> super.toUpperCase();
  }

  void bar() {
    b1 = new C();
    b1.str = "hello";

    java.util.function.Supplier<String> s = () -> (this.b1).toUpperCase();

    System.out.println(s.get()); // HELLO
    b1 = new C();
    b1.str = "world";
    System.out.println(s.get()); // WORLD
  }
}

class AmbiguousMethods {

  public static void main(String[] args) {
    Function<Ambiguous, String> f = a -> a.f();

    Function<NotAmbiguous1, String> f2 = ambig -> ambig.f();
    Function<NotAmbiguous2, String> f3 = a -> a.f(a);  // FN, could be replaced by NotAmbiguous2::f

    Function<Ambiguous, String> f4 = a -> a.unknown();
    Function<Unknown, String> f4 = a -> a.unknown();
    Function<AmbiguousChild, String> f5 = a -> a.f();

    Function<String, String> f6 = x -> unknown(x);
    Function<String, String> f6 = x -> unknown1.unknown2(x);
  }
}

class Ambiguous {

  String f() {
    return "";
  }

  static String f(Ambiguous a) {
    return "";
  }

}

class AmbiguousChild extends Ambiguous {
}

class NotAmbiguous1 {
  String f() {
    return "";
  }
}

class NotAmbiguous2 {
  static String f(NotAmbiguous2 a) {
    return "";
  }
}

class CastCheck {

  void test(Object param) {

    bar4((object) -> (TestXXXXXX) object);
    bar4(TestXXXXXX.class::cast);

    bar4((o) -> (TestXXXXXX<ABC>) o);

    bar5((object) -> (TestA[]) object);
  }

}




