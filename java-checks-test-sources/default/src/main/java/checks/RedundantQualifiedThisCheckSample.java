package checks;

import java.util.function.Supplier;

public class RedundantQualifiedThisCheckSample {

  private final String id = "id";
  private int counter;

  String redundantInMethod() {
    return RedundantQualifiedThisCheckSample.this.id;

    // fix@qf1 {{Remove the redundant qualifier}}

  }

  void redundantOnMethodCall() {
    RedundantQualifiedThisCheckSample.this.increment();

    // fix@qf2 {{Remove the redundant qualifier}}

  }

  RedundantQualifiedThisCheckSample redundantWithoutMemberAccess() {
    return RedundantQualifiedThisCheckSample.this;

    // fix@qf3 {{Remove the redundant qualifier}}

  }

  Supplier<String> redundantInLambda() {
    return () -> RedundantQualifiedThisCheckSample.this.id;

    // fix@qf4 {{Remove the redundant qualifier}}

  }

  Supplier<Supplier<String>> redundantInNestedLambda() {
    return () -> () -> RedundantQualifiedThisCheckSample.this.id;

    // fix@qf5 {{Remove the redundant qualifier}}

  }

  void increment() {
    counter++;
  }

  String compliantExplicitThis() {
    return this.id;
  }

  String compliantImplicitThis() {
    return id;
  }

  class Inner {
    private final String id = "inner";

    String outerQualifierIsRequired() {
      return RedundantQualifiedThisCheckSample.this.id;
    }

    String ownQualifierIsRedundant() {
      return Inner.this.id;

      // fix@qf6 {{Remove the redundant qualifier}}

    }

    Supplier<String> outerQualifierIsRequiredInLambda() {
      return () -> RedundantQualifiedThisCheckSample.this.id;
    }

    Supplier<String> ownQualifierIsRedundantInLambda() {
      return () -> Inner.this.id;

      // fix@qf7 {{Remove the redundant qualifier}}

    }

    class Innermost {
      String enclosingQualifiersAreRequired() {
        return RedundantQualifiedThisCheckSample.this.id + Inner.this.id;
      }

      String ownQualifierIsRedundant() {
        return Innermost.this.toString();

        // fix@qf8 {{Remove the redundant qualifier}}

      }
    }
  }

  Supplier<String> anonymousClassNeedsQualifier() {
    return new Supplier<String>() {
      @Override
      public String get() {
        return RedundantQualifiedThisCheckSample.this.id;
      }
    };
  }

  Supplier<String> lambdaInAnonymousClassNeedsQualifier() {
    return new Supplier<String>() {
      @Override
      public String get() {
        Supplier<String> nested = () -> RedundantQualifiedThisCheckSample.this.id;
        return nested.get();
      }
    };
  }

  String localClassNeedsQualifier() {
    class Local {
      String get() {
        return RedundantQualifiedThisCheckSample.this.id;
      }
    }
    return new Local().get();
  }

  String localClassOwnQualifierIsRedundant() {
    class Local {
      String get() {
        return Local.this.toString();

        // fix@qf9 {{Remove the redundant qualifier}}

      }
    }
    return new Local().get();
  }

  static class StaticNested {
    private final String id = "nested";

    String ownQualifierIsRedundant() {
      return StaticNested.this.id;

      // fix@qf10 {{Remove the redundant qualifier}}

    }

    Supplier<String> ownQualifierIsRedundantInLambda() {
      return () -> StaticNested.this.id;

      // fix@qf11 {{Remove the redundant qualifier}}

    }
  }

  enum Status {
    OPEN;

    String ownQualifierIsRedundant() {
      return Status.this.name();

      // fix@qf12 {{Remove the redundant qualifier}}

    }
  }

  record Point(int x, int y) {
    int ownQualifierIsRedundant() {
      return Point.this.x;

      // fix@qf13 {{Remove the redundant qualifier}}

    }
  }
}

