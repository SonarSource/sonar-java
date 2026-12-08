package checks;

import java.util.List;
import java.util.Map;
import java.util.Optional;

interface InnerClassInInterfaceCheckSample {

  void doSomething();

  class DefaultImpl implements InnerClassInInterfaceCheckSample {

    @Override
    public void doSomething() {
    }
  }

  class Empty {}


  static class ExplicitlyStatic {}


  abstract class AbstractHelper {}

  interface NestedContract {
    void process();
  }

  enum Status {
    ACTIVE, INACTIVE
  }

  record Payload(String data, int size) {}

  @interface Marker {}

  interface InnerInterface {
    class InnerInNested {}

  }
}

interface ExtendedInterface extends Comparable<ExtendedInterface> {
  class Helper {

    public int compare(ExtendedInterface a, ExtendedInterface b) {
      return 0;
    }
  }

  class First {}

  class Second {}

}

interface WithHelperTypes {

  Result compute(Request request) throws ComputationException;

  Optional<Wrapped> wrapped();

  void consume(List<Map<String, Element>> elements);

  void consumeQualified(WithHelperTypes.Qualified qualified);

  default Defaulted defaulted() {
    return new Defaulted();
  }

  static Created create() {
    return new Created();
  }

  class Result {}

  class Request {}

  class ComputationException extends Exception {}

  class Wrapped {}

  class Element {}

  class Qualified {}

  class Defaulted {}

  class Created {}

  class Unused {}


  class UsedInBodyOnly {}

  default void useInBody() {
    UsedInBodyOnly local = new UsedInBodyOnly();
  }

  class ParameterName {}

  void named(String ParameterName);
}

interface WithNameCollisionsInSignatures {

  java.util.Optional<String> qualifiedForeignType();

  <Element> Element typeParameter();

  class Optional {}


  class Element {}

}

interface WithImplementationsUsedInSignatures {

  WithImplementationsUsedInSignatures copy(Nested other);

  Generic<String> generic();

  Qualified qualified();

  class Nested implements WithImplementationsUsedInSignatures {

    @Override
    public WithImplementationsUsedInSignatures copy(Nested other) {
      return this;
    }
    @Override
    public Generic<String> generic() {
      return null;
    }
    @Override
    public Qualified qualified() {
      return null;
    }
  }

  class Generic<T> implements WithImplementationsUsedInSignatures, Comparable<Generic<T>> {

    @Override
    public WithImplementationsUsedInSignatures copy(Nested other) {
      return this;
    }
    @Override
    public Generic<String> generic() {
      return null;
    }
    @Override
    public Qualified qualified() {
      return null;
    }
    @Override
    public int compareTo(Generic<T> o) {
      return 0;
    }
  }

  class Qualified implements checks.WithImplementationsUsedInSignatures {

    @Override
    public WithImplementationsUsedInSignatures copy(Nested other) {
      return this;
    }
    @Override
    public Generic<String> generic() {
      return null;
    }
    @Override
    public Qualified qualified() {
      return null;
    }
  }
}

interface ComparableUser {

  Helper helper();

  class Helper implements Comparable<ComparableUser> {
    @Override
    public int compareTo(ComparableUser o) {
      return 0;
    }
  }
}

interface WithBuilder {

  String name();

  class Builder {
    private String name;

    public Builder name(String name) {
      this.name = name;
      return this;
    }
  }

  class WithBuilderBuilder {}
}

class TopLevelClass {
  class InnerClass {}

  interface InnerInterface {}
}

enum TopLevelEnum {
  VALUE;
  class Helper {}
}

interface WithDefaultMethod {
  default Runnable createAction() {
    return new Runnable() {
      @Override
      public void run() {
      }
    };
  }
}

@interface AnnotationWithClass {
  class Helper {}
}

interface WithNestedClassHierarchy {
  class Outer {

    class Inner {}
  }
}

interface WithGenericHelperTypes {

  GenericResult<String> compute(GenericRequest<Integer> request);

  void consume(List<GenericElement<String>> elements);

  class GenericResult<T> {}

  class GenericRequest<T> {}

  class GenericElement<T> {}

  class GenericUnused<T> {}

}
