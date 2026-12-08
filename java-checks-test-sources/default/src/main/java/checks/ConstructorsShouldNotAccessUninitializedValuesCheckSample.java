package checks;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

public class ConstructorsShouldNotAccessUninitializedValuesCheckSample {

  record SimpleUser(String name) {
    SimpleUser {
      if (name().isBlank()) {

        throw new IllegalArgumentException();
      }
    }
  }

  record ThisAccess(String name) {
    ThisAccess {
      if (this.name().isBlank()) {

        throw new IllegalArgumentException();
      }
    }
  }

  record QualifiedThisAccess(String name) {
    QualifiedThisAccess {
      if (QualifiedThisAccess.this.name().isBlank()) {

        throw new IllegalArgumentException();
      }
    }
  }

  record MultipleComponents(String first, String last, int age) {
    MultipleComponents {
      if (first().isEmpty()) {

        throw new IllegalArgumentException();
      }
      if (this.last().isEmpty()) {

        throw new IllegalArgumentException();
      }
      if (age() < 0) {

        throw new IllegalArgumentException();
      }
    }
  }

  record CompliantDirectAccess(String name, int age) {
    CompliantDirectAccess {
      if (name.isBlank() || age < 0) {
        throw new IllegalArgumentException();
      }
    }
  }

  record ExplicitAccessor(List<String> items) {
    ExplicitAccessor {
      if (items().isEmpty()) {

        throw new IllegalArgumentException();
      }
    }

    @Override
    public List<String> items() {
      return List.copyOf(items);
    }
  }

  record CanonicalConstructor(String name) {
    CanonicalConstructor(String name) {
      if (name().isBlank()) {

        throw new IllegalArgumentException();
      }
      this.name = name;
      if (name().isBlank()) {
        throw new IllegalArgumentException();
      }
    }
  }

  record CanonicalMultipleComponents(String name, int age) {
    CanonicalMultipleComponents(String name, int age) {
      this.name = name.toLowerCase(Locale.ROOT);
      if (name().isBlank() || age() < 0) {

        throw new IllegalArgumentException();
      }
      this.age = age;
      if (age() > 150) {
        throw new IllegalArgumentException();
      }
    }
  }

  record CanonicalAccessorInAssignment(String name) {
    CanonicalAccessorInAssignment(String name) {
      this.name = name().trim();

    }
  }

  record CanonicalParenthesizedAssignment(String name) {
    CanonicalParenthesizedAssignment(String name) {
      (this).name = name;
      if (name().isBlank()) {
        throw new IllegalArgumentException();
      }
    }
  }

  record CanonicalBranches(String name) {
    CanonicalBranches(String name) {
      if (name == null) {
        this.name = "";
      } else {
        this.name = name.trim();
      }
      if (name().isEmpty()) {
        throw new IllegalArgumentException();
      }
    }
  }

  static class Holder {
    String value;
  }

  record CanonicalOtherAssignments(String name) {
    CanonicalOtherAssignments(String name) {
      String trimmed;
      trimmed = name.trim();
      Holder holder = new Holder();
      holder.value = trimmed;
      if (name().isEmpty()) {

        throw new IllegalArgumentException();
      }
      this.name = trimmed;
    }
  }

  record CanonicalLocalClassAssignment(String name) {
    CanonicalLocalClassAssignment(String name) {
      class Temporary {
        String name;

        Temporary() {
          this.name = "temporary";
        }
      }
      Runnable lambda = () -> new Temporary();
      if (name().isEmpty()) {

        throw new IllegalArgumentException();
      }
      this.name = name;
    }
  }

  record FlexibleConstructorBody(String name) {
    FlexibleConstructorBody(String name, int ignored) {
      Objects.requireNonNull(name);
      this(name);
      if (name().isBlank()) {
        throw new IllegalArgumentException();
      }
    }
  }

  record GenericRecord<T>(T value) {
    GenericRecord {
      if (value() == null) {

        throw new IllegalArgumentException();
      }
    }
  }

  record CanonicalBranchAssignment(String name) {
    CanonicalBranchAssignment(String name) {
      if (name == null) {
        this.name = "";
      } else {
        String copy = name(); // FN, the textually first assignment of "name" is in the other branch
        this.name = name.trim();
      }
    }
  }

  record DelegatingConstructor(String name) {
    DelegatingConstructor(String name, boolean flag) {
      this(name);
      if (name().isBlank()) {
        throw new IllegalArgumentException();
      }
    }
  }

  record OtherMethodCall(String name) {
    OtherMethodCall {
      helper();
      validate(name);
      name("suffix");
    }

    void helper() {
    }

    String name(String suffix) {
      return name + suffix;
    }

    static void validate(String s) {
    }
  }

  record AccessOnOtherInstance(String name) {
    AccessOnOtherInstance {
      AccessOnOtherInstance other = new AccessOnOtherInstance("other");
      if (other.name().isBlank()) {
        throw new IllegalArgumentException();
      }
    }
  }

  record OuterRecord(String outerName) {
    OuterRecord {
      if (outerName().isBlank()) {

        throw new IllegalArgumentException();
      }
    }

    record InnerRecord(String innerName) {
      InnerRecord {
        if (innerName().isBlank()) {

          throw new IllegalArgumentException();
        }
      }
    }
  }

  record DeferredCalls(String name) {
    DeferredCalls {
      class LocalClass {
        void localMethod() {
          name();
        }
      }
      Runnable lambda = () -> name();
      Object anonymous = new Object() {
        String value() {
          return name();
        }
      };
      Supplier<String> reference = this::name;
    }
  }

  record WithCastAndParens(String name) {
    WithCastAndParens {
      if (((WithCastAndParens) (this)).name().isBlank()) {

        throw new IllegalArgumentException();
      }
    }
  }

  record InNewClassArgument(String name) {
    InNewClassArgument {
      throw new IllegalArgumentException("bad name: " + name());

    }
  }

  record NoComponents() {
    NoComponents {

    }
  }
}
