package checks;

import java.util.List;

public class RemoveTypeFromUnusedPatternCheckSample {
  record Guest(String name, String email, String phoneNumber) {
  }

  record Bar(String a, int b){}
  record Foo(String a, Bar b){}

  void nonCompliantExamples(Object o) {
    if (o instanceof Guest(String name, String _, String phoneNumber)) {
    }

    if(o instanceof Foo(String _, Bar b)){

      //                fix@qf1 {{Remove unused type}}

      if(b instanceof Bar(String a, int _)){}
    }

    if(o instanceof Foo(String s, Bar(String _, int b))) {
    }

    String s1 = switch (o) {
      case Guest(String name, String _, String phoneNumber) -> "Hello " + name + "!";
      default -> "Hello!";
    };

    String s2 = switch (o) {
      case Bar(String s, int _) when s.isEmpty() -> "";

      //                 fix@qf1 {{Remove unused type}}

      default -> "Hello!";
    };

    String s3 = switch (o) {
      case Foo(String s, Bar b) when b instanceof Bar(String v, int _) -> "";
      default -> "Hello!";
    };



    String s4 = switch (o) {
      case Foo(String s, Bar(String _, int b)) -> "";
      default -> "Hello!";
    };
  }

  record Primitives(double a, float b, int c, long d, float e, boolean g){}
  record ClassTypes(Object simple, List<Integer> parametrize, int[] array, List<List<Integer>> nested, List<?> wildcard){}
  record ParametrizeClass<A>(List<A> a){}

  void nonCompliantDifferentTypes(Object o){
    if(o instanceof Primitives(double _, float a, int b, long c, float d, boolean f)){}

    if(o instanceof Primitives(double a, float _, int b, long c, float d, boolean f)){}

    if(o instanceof Primitives(double a, float b, int _, long c, float d, boolean f)){}

    if(o instanceof Primitives(double a, float b, int c, long _, float d, boolean f)){}

    if(o instanceof Primitives(double a, float b, int c, long d, float _, boolean f)){}

    if(o instanceof Primitives(double a, float b, int c, long d, float e, boolean _)){}

    if(o instanceof ClassTypes(Object _, List<Integer> parametrize, int[] array, List<List<Integer>> nested, List<?> wildcard)){}

    if(o instanceof ClassTypes(Object simple, List<Integer> _, int[] array, List<List<Integer>> nested, List<?> wildcard)){}

    if(o instanceof ClassTypes(Object simple, List<Integer> parametrize, int[] _, List<List<Integer>> nested, List<?> wildcard)){}

    if(o instanceof ClassTypes(Object simple, List<Integer> parametrize, int[] array, List<List<Integer>> _, List<?> wildcard)){}

    if(o instanceof ClassTypes(Object simple, List<Integer> parametrize, int[] array, List<List<Integer>> nested, List<?> _)){}

    if(o instanceof ParametrizeClass(var _)){}

  }

  void compliantExamples(Object o) {
    if (o instanceof Guest(String name, _, _)) {
    }

    if(o instanceof Foo(_, Bar b)){
      if(b instanceof Bar(String a, _)){}
    }

    if(o instanceof Foo(String s, Bar(_, int b))) {
    }


    String s1 = switch (o) {
      case Guest(String name, _, _) -> "Hello " + name + "!";
      default -> "Hello!";
    };

    String s2 = switch (o) {
      case Foo(String s, Bar(_, int b)) -> "";
      default -> "Hello!";
    };
  }

}
