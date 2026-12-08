package checks;

import java.util.Arrays;

class ArraysFillIncompatibleTypeCheckSample {

  void testUnresolved(UnknownType[] unknownArray, UnknownType unknownVal, String[] strArray, String[][] str2D, UnknownType[] unknownArray1D) {
    Arrays.fill(unknownArray, "value");
    Arrays.fill(unknownArray, unknownVal);
    Arrays.fill(strArray, unknownVal);
    Arrays.fill(str2D, unknownArray1D);
  }

}
