package checks;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.IntBinaryOperator;
import java.util.stream.Stream;

class InvalidComparatorMethodReferenceCheckSample {

  void noncompliant(List<Integer> list, Integer[] array, Stream<Integer> stream) {
    list.sort(Math::min);

    list.sort(Math::max);

    list.sort(Integer::min);

    list.sort(Integer::max);

    list.sort(StrictMath::min);

    list.sort(StrictMath::max);

    list.sort(java.lang.Math::min);


    stream.sorted(Integer::max);

    stream.sorted(Math::min);


    Collections.sort(list, Math::min);

    Arrays.sort(array, Math::min);


    Comparator<Integer> c1 = Math::min;

    Comparator<Integer> c2 = Integer::max;


    list.sort(Integer::sum);

    list.sort(Math::addExact);

    list.sort(Math::multiplyExact);

    list.sort(StrictMath::addExact);

    list.sort(StrictMath::multiplyExact);

  }

  void compliant(List<Integer> list, Stream<Integer> stream) {
    list.sort(Comparator.naturalOrder());
    list.sort(Comparator.reverseOrder());
    list.sort(Integer::compare);
    list.sort((a, b) -> Integer.compare(a, b));

    stream.sorted(Comparator.naturalOrder());
    stream.sorted(Integer::compare);

    BinaryOperator<Integer> operator = Math::min;
    IntBinaryOperator intOperator = Math::min;
    BinaryOperator<Integer> maxOp = Integer::max;
    BinaryOperator<Integer> sumOp = Integer::sum;
    IntBinaryOperator addOp = Math::addExact;

    CustomExtremum custom = new CustomExtremum();
    list.sort(custom::min);
  }

  static class CustomExtremum {
    int min(int a, int b) {
      return a - b;
    }
  }
}
