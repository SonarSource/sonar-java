package checks;

public class SingleIfInsteadOfPatternMatchGuardCheckSample {

  // fix@qf4 {{Merge this "if" statement with the enclosing pattern match guard.}}




  void test(Foo foo){
    switch (foo){
      case Foo(var x) when x < 0 || x > 10 -> {
        if (x % 2 == 0) {
          System.out.println("even");
        }
      }
      default -> {}
    }
  }

  record Foo (int x) {}

  // fix@qf3 {{Merge this "if" statement with the enclosing pattern match guard.}}


  void conditionsShouldBeMerged(Object o) {
    switch (o) {
      case String s when s.startsWith("a") -> {

        if (s.length() == 2) {
          System.out.println("two");
        }
      }
      default -> {
      }
    }
  }
  // fix@qf1 {{Replace this "if" statement with a pattern match guard.}}


  void quickFix(Object o) {
    switch (o) {
      case null -> {
        if (true) {
          System.out.println("null");
        }
      }
      case String s -> {

        if (s.length() == 2) {}
      }
      default -> {
        if (o instanceof Integer) {
          System.out.println("many");
        }
      }
    }
  }

  // fix@qf2 {{Replace this "if" statement with a pattern match guard.}}


  void quickFix2(Object o) {
    switch (o) {
      case String s -> {

        if (s.length() == 2) System.out.println("two");
      }
      default -> System.out.println("many");
    }
  }


  void coverage(Object o, int i) {
    switch (i) {
      case 1 -> System.out.println("one");
      default -> System.out.println("many");
    }
    switch (o) {
      case Long l when l == 1 -> System.out.println("long");
      case Double _ -> System.out.println("double");
      case String _ -> System.out.println("string");
      default -> System.out.println("many");
    }
  }

  void foo(Object o) {
    switch (o) {
      case Long l -> {
        if (l == 3) {
          System.out.println("three");
        } else {
          System.out.println("many");
        }
      }
      case Double d -> {
        if (d == 3) {
          System.out.println("three");
        } else if (d == 4) {
          System.out.println("many");
        }
      }
      case String s when s.length() == 1 -> System.out.println("one");
      case Character c -> {
        switch (c) {
          case 'a' -> System.out.println("a");
          case 'b' -> System.out.println("b");
          default -> System.out.println("many");
        }
      }
      case Integer _ -> {
      }
      case String s -> {
        if (s.length() == 2) {
          System.out.println("two");
        }
      }
      default -> System.out.println("many");
    }
  }

  void standardSwitch(Integer i) {
    switch (i) {
      case 1, 2, 3:
        if (i < 3) {
          System.out.println("one, two");
        }
        break;

      case 0:
    }
  }

  void compliant(int i, Object o) {
    switch (i) {
      case 1 -> {
      }
      case 2, 3 -> {
      }
    }
  }

}
