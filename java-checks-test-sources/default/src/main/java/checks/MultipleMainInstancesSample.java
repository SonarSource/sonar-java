public class MultipleMainInstancesSample {
  public static class NonCompliant {
    public static void main(String[] args) {

      System.out.println("Static main detected; shadowing instance main.");
    }

    void main() {
      System.out.println("Unreachable entry point due to static precedence.");
    }
  }

  public static class Compliant {
    public static class LegacyApplication {

      public static void main(String[] args) {
        System.out.println("Running standard static entry point.");
      }
    }

    static class Application {

      void main() {
        System.out.println("Running modern instance main entry point.");
      }
    }
  }

  public static enum NonCompliantEnum {
    INSTANCE;

    public static void main(String[] args) {
      System.out.println("Static main in enum detected; shadowing instance main.");
    }

    void main() {
      System.out.println("Unreachable entry point in enum due to static precedence.");
    }
  }

  public static interface NonCompliantInterface {
    static void main(String[] args) {
      System.out.println("Static main in interface detected; shadowing instance main.");
    }

    default void main() {

      System.out.println("Unreachable entry point in interface due to static precedence.");
    }
  }

  public static record NonCompliantRecord(String data) {
    public static void main(String[] args) {
      System.out.println("Static main in record detected; shadowing instance main.");
    }

    void main() {
      System.out.println("Unreachable entry point in record due to static precedence.");
    }
  }

  public static class CompliantChildPrecedence {
    class Parent {
      void main() {
        System.out.println("Parent instance main method.");
      }
    }

    class Child extends Parent {
      void main(String[] args) {
        System.out.println("Static main in child class detected; shadowing instance main.");
      }
    }
  }

  public static class NonCompliantParentPrecedence {
    class Parent {
      void main(String[] args) {
        System.out.println("Parent instance main method.");
      }
    }

    class Child extends Parent {
      void main() {
        System.out.println("Parent main method takes precedence over child main; this method will not be the entry point.");
      }
    }
  }

  public static class CompliantWithOverloads {
    class Parent {
      void main() {
        System.out.println("Parent instance main method.");
      }
    }

    class Child extends Parent {
      @Override
      void main() {
        System.out.println("Child instance main method overriding parent main.");
      }
    }
  }

  public static class TwoMainsInParentOneOverriddenInChild {
    class Parent {
      void main() {
        System.out.println("Parent void main method.");
      }

      void main(String[] args) {
        System.out.println("Parent String args main method.");
      }
    }

    class Child extends Parent {
      @Override
      void main() {
        System.out.println("Child instance main method overriding parent main.");
      }
    }
  }

  public static class TwoMainsInParentTwoOverriddenInChild {
    class Parent {
      void main() {
        System.out.println("Parent void main method.");
      }

      void main(String[] args) {
        System.out.println("Parent String args main method.");
      }
    }

    class Child extends Parent {
      @Override
      void main() {
        System.out.println("Child instance main method overriding parent main.");
      }

      @Override
      void main(String[] args) {
        System.out.println("Child String args main method overriding parent main.");
      }
    }
  }

  public static class ChainedOverrides {
    class GrandParent {
      void main() {
        System.out.println("Parent void main method.");
      }
    }

    class Parent extends GrandParent {
    }

    class CompliantChildPriority extends Parent {
      void main(String[] args) {
        System.out.println("Child main method detected; shadowing grandparent main.");
      }
    }

    class CompliantChildOverride extends Parent {
      @Override
      void main() {
        System.out.println("Child instance main method overriding grandparent main.");
      }
    }
  }
}

// test implicit class
void main() {
  System.out.println("Hello World!");
}

static public void main(String[] args) {
  System.out.println("Hello World!");
}
