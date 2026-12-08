package checks;

class IdenticalCasesInSwitchCheckSample {
  void foo(){
    switch (1) {
      case 1:

        System.out.println("plop");
        System.out.println("plop");
        break;
      case 2:
        System.out.println("bar");
        break;
      case 3:

      case 4:
        System.out.println("plop");
        System.out.println("plop");
        break;
      case 5:

        System.out.println("plop");
        System.out.println("plop");
        break;
    }

    switch (1) {
      case 1:
        f(1);
        break;
      case 2:
        f(2);
        break;
    }

    switch (1) {
      case 1:

        trivial();
      case 2:

        trivial();
    }

    switch (1) {
      case 1:

        trivial();
        break;
      case 2:

        trivial();
        break;
      case 3:
        trivial();
        break;
    }

    switch (1) {
      case 1:
        trivial();
      case 2:
        trivial();
      case 3:
      default:
    }

    switch (1) {
      case 1:
        trivial();
        break;
      case 2:
        trivial();
        break;
      case 3:
      default:
    }

    switch (1) {
      case 1:
        f();
        nonTrivial();
      case 2:
        f();
        nonTrivial();
      case 3:
    }

    switch (1) {
      case 1:
        f(1);
        break;
    }

    switch (1) {
      case 1:
        f(1);
        System.out.println(1);
        break;
      case 2:
        f(1);
        System.out.println(1);
        break;
    }

    switch (1) {
      case 1:
        f(1);
        System.out.println(1);
        break;
      case 2:
        f(1);
        System.out.println(1);
        break;
      case 3:
        break;
    }

    switch (1) {
      case 1:
        trivial();
        break;
      case 2:
        trivial();
        break;
      default:
        trivial();
        break;
    }
  }

  void ifStatement() {
    if (true) {
      System.out.println("foo");
    } else if (true) {
      // skip empty blocks
    } else if (true) {
      // skip empty blocks
    } else if (true) {
      System.out.println("bar");
    } else if (true) {
      System.out.println("foo");
    } else {
      System.out.println("foo");
    }

    if (true) {

      System.out.println("foo");
      System.out.println("foo");
    } else if (true) {
      // skip empty blocks
    } else if (true) {
      // skip empty blocks
    } else if (true) {
      System.out.println("bar");
    } else if (true) {

      System.out.println("foo");
      System.out.println("foo");
    } else {

      System.out.println("foo");
      System.out.println("foo");
    }
    if (true) {
      f();
    }

    if (true) f();
    else if (true) f();
    else g();

    if (true) f();
    else f();

    if (true) f();

    else if (true) f();

    if (true) {

      f();
      f();
    }
    else if (true) {

      f();
      f();
    }
    else if (true) {

      g();
      g();
    }
    else if (true) {

      g();
      g();
    }
    else ;
  }

  private void g() {
  }

  private void nonTrivial() {
  }

  private void trivial() {
  }

  private void f() {
  }

  private void f(int i) {
  }

  static class Parent {};
  static class A extends Parent {};
  static class B extends Parent {};

  // Edge case involving variables introduced with `instanceof`.
  // See: https://community.sonarsource.com/t/fp-java-s1871-branch-code-block-is-the-same/130645
  void variablesBoundInInstanceOf() {
    Parent p1 = new A();
    Parent p2 = new B();
    if(Math.random() < 0.5) {
      p1 = new B();
      p2 = new A();
    }

    // No problem when `a` refers to different variables.
    Parent p = null;
    if (p1 instanceof A a) {
      p = a;
    }
    else if (p2 instanceof A a) {
      p = a;
    }

    // Variables have different names and identities.
    if (p1 instanceof A a1) {
      p = a1;
    }
    else if (p2 instanceof A a2) {
      p = a2;
    }
  }
}
