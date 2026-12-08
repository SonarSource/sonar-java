package checks;

import java.io.IOException;
import java.io.ObjectStreamException;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import javax.annotation.Nullable;

class GenericClass1<R extends Record> {
  private final int recursiveMethod(int x) {
    if (x <= 0) {
      return 0;
    } else {
      return x * recursiveMethod(x - 1);
    }
  }
}

class Utilities {
  private static String magicWord = "magic";
  private static String string = magicWord; // coverage
  private String otherWord = "other";

  public Utilities() {
  }
  
  private void register(final Class<?> clazz, final Object converter) {
    otherWord = "";
  }

  private String getMagicWord() {

    return magicWord;
  }
  private static String getMagicWordOK() {
    return magicWord;
  }

  public final String magicWord() {

    return magicWord;
  }

  public static final String magicWordOK() {
    return magicWord;
  }

  public final String getOtherWordFinal() {
    return this.otherWord;
  }
  private void setMagicWord(String value) {
    magicWord = value;
  }
  private static void setMagicWordOK(String value) {
    magicWord = value;
  }

  private String getClassName() {
    return getClass().getSimpleName();
  }

  private void checkClassLoader() throws IllegalArgumentException {
    if (getClass().getClassLoader() != null) {
      throw new IllegalArgumentException ("invalid address type");
    }
  }

  private String getOtherWord() {
    return otherWord;
  }

  private int getOtherWordLength() {
    return otherWord.length();
  }
  private String getOtherWord2() {
    return this.otherWord;
  }
  private String getOtherWord3() {
    return super.toString();
  }

  private void setOtherWord(String value) {
    otherWord = value;
    // coverage
    otherWord = value;
  }

  private int useOnlyArguments(int a, int b) {
    return a + b;
  }

  private String methodOnlyOnArgument(Object obj) {
    return (obj == null ? null : obj.toString());
  }

  private String attributeOnArgument(Utilities obj) {
    return obj.otherWord;
  }

  class Inner {
    public Inner(String a, String b) {
    }

    public final String getMagicWord() {
      return "a";
    }

    public String getOuterOtherWord() {
      return Utilities.this.getOtherWord();
    }
  }

  static class Nested {
    private String getAWord() {
      return "a";
    }
  }

  public void publicMethod() {
  }

  public int localAccessViasClass() {
    return Integer.valueOf(otherWord);
  }

  private Utilities.Inner createInner() {
    return new Utilities.Inner("", "");
  }

  private Utilities.Nested createNested() {
    return new Utilities.Nested();
  }

  private Map newMap() {
    return new HashMap();
  }

  private static final int BOOLEAN_TYPE = 1;

  private void writeAnyClass(final Class<?> clazz) {
    int primitiveType = 0;
    if (Boolean.TYPE.equals(clazz)) {
      primitiveType = BOOLEAN_TYPE;
    }
  }

  private <T> int sizeOfMap(Map<T, ?> map) {
    return map.size();
  }

  private void callMethodOfStaticClass() {
    new checks.Inner.FooBar().myHash();
  }
}

class UtilitiesExtension extends Utilities {
  public UtilitiesExtension() {
  }
  private void method() {
    publicMethod();
  }
}

class SerializableExclusions implements Serializable {
  private void writeObject(java.io.ObjectOutputStream out) throws IOException {}

  private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {}

  private void readObjectNoData() throws ObjectStreamException {}

  private void other() {}

  private void recursive() {
    recursive();
  }

  private void delegateOther() {
    other();
  }


  private void readResolve() throws ObjectStreamException {
    System.out.println("foo");
  }
}
class Inner {
  static class FooBar {
    enum MyEnum{
      FOO;
    }
    private void plop() {
      Object o = MyEnum.FOO;
    }
    int myHash() {
      return hashCode();
    }
  }

  static class FooBarQix {
    private int instanceVariable;

    public void instanceMethod() {}

    private void foo() {
      new Plopp(){
        void plop1(){
          instanceMethod();
        }
      };
    }

    private void init() {
      new Plopp(){
        void plop1(){
          instanceVariable = 0;
        }
      };
    }
  }
}

class Plopp {
  Plopp(){}
  void plop1(){}
}

class SuperClass {
  public int bar;
}

class EnclosingInstance extends SuperClass {

  interface I { boolean gul(); }

  private int foo;

  private void foo1() {
    new I() {
      @Override
      public boolean gul() {
        return EnclosingInstance.this.foo == 0;
      }
    };
  }

  private void foo2() {
    new I() {
      @Override
      public boolean gul() {
        return EnclosingInstance.super.bar == 0;
      }
    };
  }

  private void foo3() {
    new I() {
      @Override
      public boolean gul() {
        return EnclosingInstance.this.foo == 0;
      }
    };
  }

  private void foo4() {
    new I() {
      @Override
      public boolean gul() {
        return EnclosingInstance.super.bar == 0;
      }
    };
  }
}

class ParentClass {
  int value;

  public int getMagicNumber() {
    return value;
  }
}

final class ChildClass extends ParentClass {
  @Override
  public int getMagicNumber() { // OK, overrides parent method
    return 42;
  }
}

final class FinalClass {
  static int magicNumber = 42;

  public int getMagicNumber() {

    // fix@qf_public_in_final {{Make static}}

    return magicNumber;
  }

  int getMagicNumber2() {

    // fix@qf_public_in_final2 {{Make static}}

    return magicNumber;
  }

  synchronized int getMagicNumber3() {

    // fix@qf_public_in_final3 {{Make static}}

    return magicNumber;
  }

  public static int getMagicNumberOK() {
    return magicNumber;
  }
}

enum SomeEnum {
  A,
  B,
  C;

  final SomeEnum getOne() {
    return A;
  }
}

class StaticMethodCheckSampleQuickFix {
  private static String magicWord = "magic";

  private String getMagicWord() {

    // fix@qf_private {{Make static}}

    return magicWord;
  }

  @Nullable
  private String getMagicWord2() {

    // fix@qf_private2 {{Make static}}

    return magicWord;
  }

  public final String magicWord() {

    // fix@qf_public_final {{Make static}}

    return magicWord;
  }

  private synchronized String magicWordSynchronized() {

    // fix@qf_private_synchronized {{Make static}}

    return magicWord;
  }

  // Order is not following the convention: add it before the first modifier that should come after static
  synchronized private String magicWordSynchronized2() {

    // fix@qf_private_synchronized2 {{Make static}}

    return magicWord;
  }

  private @Nullable synchronized String magicWordSynchronized3() {

    // fix@qf_private_synchronized3 {{Make static}}

    return magicWord;
  }
}

class ReturnTypeCheck {
  static class SingleTypeVar<T> {
    private List<T> requiresTypeVar() {
      return List.of();
    }

    private List<String> doesNotRequireTypeVar() {
      return List.of();
    }

    private static List<String> staticDoesNotRequireTypeVar() {
      return List.of();
    }

    private <U> List<U> requiresAnotherTypeVar() {
      return List.of();
    }

    private <T> List<T> requiresAnotherTypeVarShadowed() {
      return List.of();
    }
  }

  static class TwoTypeVar<T1, T2> {
    private List<T1> oneUsed1() {
      return List.of();
    }

    private <U> Map<T1, U> oneUsed2() {
      return Map.of();
    }

    private static <T1, U> Map<T1, U> bothShadowed() {
      return Map.of();
    }

    private List<String> noneUsed() {
      return List.of();
    }

    private static List<String> staticNoneUsed() {
      return List.of();
    }
  }

  static class Nested<T> {
    private List<List<T>> requiresNestedTypeVar() {
      return List.of();
    }
  }
}

// Note `final` on the class indicating that main methods will not be overridden.
// Without it, the check would apply only to private methods.
final public class StaticMethodCheckSample {
  void main() {
    System.out.println("StaticMethodCheckSample no arg main");
  }

  void main(String[] args) {
    System.out.println("StaticMethodCheckSample main with args");
  }

  void main(int i) {
    System.out.println("i = " + i);
  }
}
