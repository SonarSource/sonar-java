package checks;

import java.util.Arrays;

class ArraysFillIncompatibleTypeCheckSample {

  interface InterfaceA {}
  interface InterfaceB {}
  static class NonFinalBase {}
  static class UnrelatedClass {}

  void compliantExamples(String[] textBuffer, Integer[] numbers, Number[] numBuffer, Object[] objBuffer,
      CharSequence charSeq, Object objVal, java.util.List<String>[] listArray, java.util.List<Integer> intList,
      short s, int i, Long[] longs, Long longObj, Short shortObj, boolean flag, boolean outer,
      InterfaceA[] ifaceAArray, InterfaceB ifaceB, InterfaceB[] ifaceBArray, InterfaceA[][] ifaceA2D,
      NonFinalBase nonFinalBase, NonFinalBase[] nonFinalBaseArray, NonFinalBase[][] nonFinalBase2D) {
    Arrays.fill(textBuffer, "default");
    Arrays.fill(textBuffer, 0, 5, "default");
    Arrays.fill(textBuffer, null);
    Arrays.fill(null, "x");
    Arrays.fill(numbers, 0);
    Arrays.fill(numBuffer, 42);
    Arrays.fill(objBuffer, 42);
    Arrays.fill(objBuffer, "string");
    Arrays.fill(textBuffer, true ? "a" : "b");

    // Supertype filling value (may be compatible instance at runtime)
    Arrays.fill(textBuffer, charSeq);
    Arrays.fill(numbers, objVal);

    // Differently-parameterized generic types (erased to raw List at runtime)
    Arrays.fill(listArray, intList);

    // Numeric ternary promotion
    Arrays.fill(numbers, true ? s : i);
    Arrays.fill(longs, flag ? 0 : longObj);
    Arrays.fill(numbers, flag ? shortObj : i);

    // Overlapping interfaces and non-final classes
    Arrays.fill(ifaceAArray, ifaceB);
    Arrays.fill(nonFinalBaseArray, ifaceB);
    Arrays.fill(ifaceAArray, nonFinalBase);
    Arrays.fill(ifaceA2D, ifaceBArray);
    Arrays.fill(nonFinalBase2D, ifaceBArray);

    // Nested reference and primitive ternaries
    Arrays.fill(textBuffer, flag ? (outer ? "a" : "b") : "c");
    Arrays.fill(numbers, flag ? (outer ? s : i) : 42);

    int[] primitiveInts = new int[5];
    Arrays.fill(primitiveInts, 10);
    Arrays.fill(primitiveInts, 0, 2, 10);
  }

  void noncompliantExamples(String[] textBuffer, Integer[] numbers, Number[] numBuffer,
      boolean flag, boolean outer, boolean inner, InterfaceA[] ifaceAArray, InterfaceB ifaceB,
      InterfaceB[] ifaceBArray, NonFinalBase[] nonFinalBaseArray, UnrelatedClass unrelatedVal, String[][] str2D,
      int[] intArray) {
    Arrays.fill(textBuffer, 42);

    Arrays.fill(textBuffer, 0, 5, 42);

    Arrays.fill(numbers, "default");

    Arrays.fill(numbers, 2.0d);

    Arrays.fill(numBuffer, "text");

    Arrays.fill(textBuffer, true ? "a" : 123);

    Arrays.fill(textBuffer, true ? 456 : "b");

    Arrays.fill(textBuffer, true ? 123 : 456);

    Arrays.fill(textBuffer, ifaceB);

    Arrays.fill(ifaceAArray, "string");

    Arrays.fill(nonFinalBaseArray, unrelatedVal);

    Arrays.fill(str2D, ifaceBArray);

    Arrays.fill(str2D, "hello");

    Arrays.fill(textBuffer, ifaceBArray);

    Arrays.fill(str2D, intArray);

    Arrays.fill(textBuffer, flag ? (outer ? 42 : "ok") : "ok");

    Arrays.fill(textBuffer, flag ? "ok" : (inner ? 42 : "ok"));

  }

  <T> void generics(T[] array, T value, String[] stringArray, T[][] array2D, T[] valueArray) {
    Arrays.fill(array, value);
    Arrays.fill(array, "test");
    Arrays.fill(stringArray, value);
    Arrays.fill(array2D, valueArray);
  }

  void primitive2D(int[][] a, String[] v) {
    Arrays.fill(a, v);

  }
}
