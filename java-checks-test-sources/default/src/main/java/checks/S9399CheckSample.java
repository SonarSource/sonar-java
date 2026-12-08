package checks;

class S9399CheckSample {

  private static final Object STATIC_LOCK = new Object();
  private static Object staticLock = new Object();
  private final Object instanceLock = new Object();
  private int count;
  private String name;
  private static int staticCount;

  void basicStaticLockOnInstanceField() {
    synchronized (STATIC_LOCK) {

      count++;
    }
  }

  void staticLockWithThisQualifiedAccess() {
    synchronized (STATIC_LOCK) {
      this.name = "value";
    }
  }

  void staticLockGuardingMultipleInstanceFields() {
    synchronized (STATIC_LOCK) {
      int x = count + name.length();
    }
  }

  void nonFinalStaticLock() {
    synchronized (staticLock) {
      count = 42;
    }
  }

  void classQualifiedStaticLock() {
    synchronized (S9399CheckSample.STATIC_LOCK) {
      count++;
    }
  }

  void staticLockOnStaticField() {
    synchronized (STATIC_LOCK) {
      staticCount++;
    }
  }

  void instanceLockOnInstanceField() {
    synchronized (instanceLock) {
      count++;
    }
  }

  void synchronizedOnThis() {
    synchronized (this) {
      count++;
    }
  }

  void staticLockWithLocalVariablesOnly() {
    synchronized (STATIC_LOCK) {
      int local = 0;
      local++;
    }
  }

  static void staticMethodWithStaticLock() {
    synchronized (STATIC_LOCK) {
      staticCount++;
    }
  }

  void staticLockAccessingOtherObjectField(S9399CheckSample other) {
    synchronized (STATIC_LOCK) {
      other.count = 10;
    }
  }

  void staticLockMixedStaticAndInstance() {
    synchronized (STATIC_LOCK) {
      staticCount++;
      count++;
    }
  }

  void staticLockWithMethodCallOnly() {
    synchronized (STATIC_LOCK) {
      toString();
    }
  }

  void staticLockWithFieldReadInCondition() {
    synchronized (STATIC_LOCK) {
      if (count > 0) {
        staticCount++;
      }
    }
  }

  void staticLockWithInstanceMethodCall() {
    synchronized (STATIC_LOCK) {
      helper();
    }
  }

  private void helper() {
    count++;
  }

  void staticLockWithNonIdentifierQualifier(S9399CheckSample other) {
    synchronized (STATIC_LOCK) {
      getOther().count++;
    }
  }

  private S9399CheckSample getOther() {
    return new S9399CheckSample();
  }

  void staticLockWithParenthesizedExpression() {
    synchronized ((STATIC_LOCK)) {
      count++;
    }
  }

  void staticLockWithCastQualifier(Object o) {
    synchronized (STATIC_LOCK) {
      ((S9399CheckSample) o).count++;
    }
  }

  class InnerClass {
    private int innerField;

    void innerStaticLockOnInnerField() {
      synchronized (STATIC_LOCK) {
        innerField++;
      }
    }
  }

  void staticLockWithInnerClassInstantiation() {
    synchronized (STATIC_LOCK) {
      InnerClass inner = new InnerClass();
    }
  }

  class InnerClassAccessingOuterField {
    void accessOuterField() {
      synchronized (STATIC_LOCK) {
        count++;
      }
    }

    void accessOuterFieldViaQualifiedThis() {
      synchronized (STATIC_LOCK) {
        S9399CheckSample.this.count++;
      }
    }
  }

  void staticLockWithLambdaAccessingField() {
    synchronized (STATIC_LOCK) {
      Runnable r = () -> count++;
    }
  }

  void staticLockWithAnonymousClassAccessingField() {
    synchronized (STATIC_LOCK) {
      Runnable r = new Runnable() {
        @Override
        public void run() {
          count++;
        }
      };
    }
  }

  void staticLockWithLambdaAndDirectAccess() {
    synchronized (STATIC_LOCK) {
      count++;
      Runnable r = () -> name = "value";
    }
  }

  void staticLockWithThisPassedToMethod() {
    synchronized (STATIC_LOCK) {
      consume(this);
    }
  }

  void staticLockWithSuperCall() {
    synchronized (STATIC_LOCK) {
      super.toString();
    }
  }

  void staticLockWithLambdaPassedToForEach(java.util.List<Integer> list) {
    synchronized (STATIC_LOCK) {
      list.forEach(x -> count += x);
    }
  }

  void staticLockWithLambdaPassedToRemoveIf(java.util.List<Integer> list) {
    synchronized (STATIC_LOCK) {
      list.removeIf(x -> x == count);
    }
  }

  void staticLockWithLocalClassAccessingField() {
    synchronized (STATIC_LOCK) {
      class R implements Runnable {
        public void run() {
          count++;
        }
      }
    }
  }

  void staticLockWithLocalClassAndDirectAccess() {
    synchronized (STATIC_LOCK) {
      count++;
      class R implements Runnable {
        public void run() {
          name = "value";
        }
      }
    }
  }

  private S9399_Holder holder;

  void staticLockWithQualifiedNewExpression() {
    synchronized (STATIC_LOCK) {
      holder.new InnerHolder();
    }
  }

  private static void consume(Object o) {}
}

class S9399_SeparateClass {
  private static final Object LOCK = new Object();
  private int value;

  void compliantWithLocalVariable() {
    synchronized (LOCK) {
      int temp = 5;
      System.out.println(temp);
    }
  }

  void noncompliantBasic() {
    synchronized (LOCK) {
      value = 10;
    }
  }
}

class S9399_ClassLiteralLock {
  private int count;
  private static int staticCount;

  void classLiteralLockOnInstanceField() {
    synchronized (S9399_ClassLiteralLock.class) {

      count++;
    }
  }

  void classLiteralLockOnStaticField() {
    synchronized (S9399_ClassLiteralLock.class) {
      staticCount++;
    }
  }
}

class S9399_ExternalLockHolder {
  static final Object SHARED_LOCK = new Object();
}

class S9399_ExternalLockUser {
  private int value;

  void externalStaticLockOnInstanceField() {
    synchronized (S9399_ExternalLockHolder.SHARED_LOCK) {
      value++;
    }
  }
}

class S9399_BaseClass {
  protected int baseField;
}

class S9399_SubClass extends S9399_BaseClass {
  private static final Object LOCK = new Object();

  void accessInheritedField() {
    synchronized (LOCK) {
      baseField++;
    }
  }

  void accessInheritedFieldViaSuperKeyword() {
    synchronized (LOCK) {
      super.baseField++;
    }
  }
}

class S9399_MethodCallLock {
  private int count;

  void synchronizedOnMethodCall() {
    synchronized (getObject()) {
      count++;
    }
  }

  private Object getObject() {
    return new Object();
  }
}

enum S9399_EnumWithLock {
  INSTANCE;

  private static final Object LOCK = new Object();
  private int count;

  void lockedMethod() {
    synchronized (LOCK) {
      count++;
    }
  }
}

class S9399_OuterWithInnerLock {
  static class Inner {
    static final Object INNER_LOCK = new Object();
  }

  private int value;

  void nestedMemberSelectLock() {
    synchronized (S9399_OuterWithInnerLock.Inner.INNER_LOCK) {
      value++;
    }
  }

  void nestedMemberSelectLockOnStaticField() {
    synchronized (Inner.INNER_LOCK) {
      staticField++;
    }
  }

  private static int staticField;
}

class S9399_DeeplyNestedClass {
  private static final Object LOCK = new Object();

  class Level1 {
    class Level2 {
      private int deepField;

      void deepNesting() {
        synchronized (LOCK) {
          deepField++;
        }
      }

      void accessOuterField() {
        synchronized (LOCK) {
          outerField++;
        }
      }
    }

    private int level1Field;

    void level1Access() {
      synchronized (LOCK) {
        level1Field++;
      }
    }
  }

  private int outerField;
}

interface S9399_InterfaceWithDefault {
  Object LOCK = new Object();

  default void defaultMethod() {
    synchronized (LOCK) {
      System.out.println("locked");
    }
  }
}

class S9399_Holder {
  class InnerHolder {
  }
}
