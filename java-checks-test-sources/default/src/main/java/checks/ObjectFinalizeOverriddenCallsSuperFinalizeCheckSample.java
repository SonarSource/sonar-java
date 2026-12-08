package checks;

class S1114_Case_1 extends S1114_Class3 {
  @Override
  protected void finalize() throws Throwable {
    System.out.println("foo");
    super.finalize();
  }
}

class S1114_Case_2 extends S1114_Class3 {
  @Override
  protected void finalize() throws Throwable {
    super.finalize();

    System.out.println("foo");
  }
}

class S1114_Case_3 extends S1114_Class3 {
  @Override
  protected void finalize() throws Throwable {

    new S1114_MyObject().finalize();
    System.out.println("foo");
  }
}

class S1114_Case_4 extends S1114_Class3 {
  @Override
  protected void finalize() throws Throwable {
    S1114_MyObject object = new S1114_MyObject();
    object.finalize();
    System.out.println("foo");
  }
}

class S1114_Case_5 extends S1114_Class3 {
  @Override
  protected void finalize() throws Throwable {
    finalize();
    System.out.println("foo");
  }
}

class S1114_Case_6 extends S1114_Class3 {
  @Override
  protected void finalize() throws Throwable {
  }
}

class S1114_Case_7 extends S1114_Class3 {
  @Override
  protected void finalize() throws Throwable {
    System.out.println("foo");
    super.foo();
  }

  @Override
  protected void foo() throws Throwable {
  }
}

class S1114_Case_8 extends S1114_Class3 {
  boolean test;

  protected void finalize() throws Throwable {
    if (test) {
      super.finalize();
    } else {
      super.finalize();
    }
  }
}

class S1114_Case_9 extends S1114_Class3 {
  protected void finalize() throws Throwable {
    try {
      // ...
    } finally {
      super.finalize();
    }

    int a;
  }
}

class S1114_Case_10 extends S1114_Class3 {
  protected void finalize() throws Throwable {
    try {
      // ...
    } finally {
      super.finalize();
      System.out.println();
    }
  }
}

class S1114_Case_11 extends S1114_Class3 {
  protected void finalize() throws Throwable {
    try {
      // ...
    } catch (Exception e) {
      super.finalize();
    }
  }

  public void finalize(Object pf, int mode) {
  }
}

class S1114_Class3 extends S1114_Class1 {
  public void finalize(Object object) {
  }
}

class S1114_Class2 extends S1114_Class1 {
  @Override
  protected void finalize() throws Throwable {
  }
}

abstract class S1114_Class4 extends S1114_Class1 {
  @Override
  abstract protected void finalize() throws Throwable;
}

class S1114_Class1 {
  @Override
  protected void finalize() throws Throwable {
  }

  protected void foo() throws Throwable {
  }
}

class S1114_MyObject {

  @Override
  protected void finalize() throws Throwable {
    super.finalize();
  }
}

class CutControlFlowInnerClass extends S1114_Class1 {
  @Override
  protected void finalize() throws Throwable {
    class InnerClass {
      void foo() throws Throwable {
        super.finalize();
      }
    }
  }
}

class CutControlFlowLambda extends S1114_Class1 {
  @Override
  protected void finalize() throws Throwable {

    ThrowingRunnable r = () -> super.finalize();
    foo();
  }

  @FunctionalInterface
  private static interface ThrowingRunnable {
      public void run() throws Throwable;
  }
}

class ScanAlsoInnerClasses extends S1114_Class1 {
  @Override
  protected void finalize() throws Throwable {
    class InnerClassCompliant extends S1114_Class1 {
      @Override
      public void finalize() throws Throwable {
        super.finalize();
      }
    }

    class InnerClassNonCompliant extends S1114_Class1 {
      @Override
      public void finalize() throws Throwable {
        foo();
      }
    }
  }

  protected void bar() throws Throwable {
    class InnerClassCompliant extends S1114_Class1 {
      @Override
      public void finalize() throws Throwable {
        super.finalize();
      }
    }

    class InnerClassNonCompliant extends S1114_Class1  {
      @Override
      public void finalize() throws Throwable {
        foo();
      }
    }
  }
  
  class InnerClassCompliant extends S1114_Class1 {
    @Override
    public void finalize() throws Throwable {
      super.finalize();
    }
  }

  class InnerClassNonCompliant extends S1114_Class1 {
    @Override
    public void finalize() throws Throwable {
      foo();
    }
  }
}
