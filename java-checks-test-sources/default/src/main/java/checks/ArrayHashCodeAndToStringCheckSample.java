package checks;

import java.util.Arrays;

class ArrayHashCodeAndToStringCheckSample {

  Foo foo;

  void method(String[] args, String string) {
    String argStr = args.toString();

    int argHash = args.hashCode();
    Class class1 = args.getClass();
    String str = string.toString();
    int hash = string.hashCode();
  }

  void testQuickfixes(String[] args) {
    String argStr = args.toString();

    // fix@qfToString {{Use "Arrays.toString(array)" instead}}


    int argHash = args.hashCode();

    // fix@qfHashCode {{Use "Arrays.hashCode(array)" instead}}


    argStr = Arrays.toString(args);
    argHash = Arrays.hashCode(args);

    int[][] array = new int[42][42];
    array[0].toString();

    // fix@qfToString1 {{Use "Arrays.toString(array)" instead}}


    this.foo.bar.myArray.toString();

    // fix@qfToString2 {{Use "Arrays.toString(array)" instead}}

  }

  class Foo {
    Bar bar;
  }

  class Bar {
    int[] myArray = new int[42];
  }
}
