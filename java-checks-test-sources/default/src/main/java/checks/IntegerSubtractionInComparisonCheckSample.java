package checks;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

class IntegerSubtractionInComparisonCheckSample {

  static class TimestampedEvent implements Comparable<TimestampedEvent> {
    private long timestamp;

    @Override
    public int compareTo(TimestampedEvent other) {
      return (int) (this.timestamp - other.timestamp);

    }
  }

  static class IntHolder implements Comparable<IntHolder> {
    private int value;

    @Override
    public int compareTo(IntHolder other) {
      return this.value - other.value;
    }
  }

  static class BoxedIntHolder implements Comparable<BoxedIntHolder> {
    private Integer value;

    @Override
    public int compareTo(BoxedIntHolder other) {
      return this.value - other.value;
    }
  }

  static class BoxedLongHolder implements Comparable<BoxedLongHolder> {
    private Long value;

    @Override
    public int compareTo(BoxedLongHolder other) {
      return (int) (this.value - other.value);
    }
  }

  static class MixedOperands implements Comparable<MixedOperands> {
    private long longValue;
    private int intValue;

    @Override
    public int compareTo(MixedOperands other) {
      return (int) (this.longValue - other.intValue);
    }
  }

  static class IndexArithmetic implements Comparable<IndexArithmetic> {
    private int[] parts;

    @Override
    public int compareTo(IndexArithmetic other) {
      for (int i = 0; i < parts.length - 1; i++) {
        int cmp = Integer.compare(this.parts[i], other.parts[i]);
        if (cmp != 0) {
          return cmp;
        }
      }
      return 0;
    }
  }

  static class IntermediateDiff implements Comparable<IntermediateDiff> {
    private int age;

    @Override
    public int compareTo(IntermediateDiff other) {
      int diff = this.age - other.age;
      if (diff != 0) {
        return Integer.compare(this.age, other.age);
      }
      return 0;
    }
  }

  static class HashCodeCompare implements Comparable<HashCodeCompare> {
    @Override
    public int compareTo(HashCodeCompare other) {
      return this.hashCode() - other.hashCode();
    }
  }

  static class NonIntCastCompareTo implements Comparable<NonIntCastCompareTo> {
    private int value;

    @Override
    public int compareTo(NonIntCastCompareTo other) {
      return (int) (short) (this.value - other.value);
    }
  }

  static class AgeComparator implements Comparator<IntHolder> {
    @Override
    public int compare(IntHolder left, IntHolder right) {
      return left.value - right.value;
    }
  }

  static class LongArrayComparator implements Comparator<long[]> {
    @Override
    public int compare(long[] a, long[] b) {
      return (int) (a[0] - b[0]);
    }
  }

  static final Comparator<Number> COMPARATOR_UNBOXED_INT_CAST = new Comparator<Number>() {
    @Override
    public int compare(Number n1, Number n2) {
      return (int) (n1.longValue() - n2.longValue());
    }
  };

  static final Comparator<Long> COMPARATOR_BOXED_INT_CAST = new Comparator<Long>() {
    @Override
    public int compare(Long n1, Long n2) {
      return (int) (n1 - n2);
    }
  };

  static final Comparator<File> COMPARATOR_FILE_INT_CAST = new Comparator<File>() {
    @Override
    public int compare(File lhs, File rhs) {
      return (int) (rhs.lastModified() - lhs.lastModified());
    }
  };

  void lambdaSubtraction(List<IntHolder> list, List<TimestampedEvent> events) {
    list.sort((a, b) -> a.value - b.value);
    events.sort((left, right) -> (int) (left.timestamp - right.timestamp));
    list.sort((a, b) -> {
      return a.value - b.value;
    });
  }

  static class CorrectLongCompareTo implements Comparable<CorrectLongCompareTo> {
    private long timestamp;

    @Override
    public int compareTo(CorrectLongCompareTo other) {
      return Long.compare(this.timestamp, other.timestamp);
    }
  }

  static class CorrectIntCompareTo implements Comparable<CorrectIntCompareTo> {
    private int value;

    @Override
    public int compareTo(CorrectIntCompareTo other) {
      return Integer.compare(this.value, other.value);
    }
  }

  static class CorrectBoxedLongCompareTo implements Comparable<CorrectBoxedLongCompareTo> {
    private Long value;

    @Override
    public int compareTo(CorrectBoxedLongCompareTo other) {
      return value.compareTo(other.value);
    }
  }

  static class IntegerRelational implements Comparable<IntegerRelational> {
    private int value;

    @Override
    public int compareTo(IntegerRelational other) {
      if (this.value < other.value) {
        return -1;
      }
      return this.value > other.value ? 1 : 0;
    }
  }

  static class FloatingPointCompareTo implements Comparable<FloatingPointCompareTo> {
    private double latitude;

    @Override
    public int compareTo(FloatingPointCompareTo other) {
      return (int) (this.latitude - other.latitude);
    }
  }

  static class ByteCompareTo implements Comparable<ByteCompareTo> {
    private byte value;

    @Override
    public int compareTo(ByteCompareTo other) {
      return this.value - other.value;
    }
  }

  static class ShortCompareTo implements Comparable<ShortCompareTo> {
    private short value;

    @Override
    public int compareTo(ShortCompareTo other) {
      return this.value - other.value;
    }
  }

  static class CharCompareTo implements Comparable<CharCompareTo> {
    private char value;

    @Override
    public int compareTo(CharCompareTo other) {
      return this.value - other.value;
    }
  }

  static class BoxedShortCompareTo implements Comparable<BoxedShortCompareTo> {
    private Short value;

    @Override
    public int compareTo(BoxedShortCompareTo other) {
      return this.value - other.value;
    }
  }

  static class ArrayLengthComparator implements Comparator<int[]> {
    @Override
    public int compare(int[] left, int[] right) {
      return left.length - right.length;
    }
  }

  static class StringLengthComparator implements Comparator<String> {
    @Override
    public int compare(String left, String right) {
      return left.length() - right.length();
    }
  }

  static class CollectionSizeComparator implements Comparator<List<Object>> {
    @Override
    public int compare(List<Object> left, List<Object> right) {
      return left.size() - right.size();
    }
  }

  static class MapSizeComparator implements Comparator<Map<Object, Object>> {
    @Override
    public int compare(Map<Object, Object> left, Map<Object, Object> right) {
      return left.size() - right.size();
    }
  }

  enum Suit {
    CLUBS, DIAMONDS, HEARTS, SPADES
  }

  static class OrdinalComparator implements Comparator<Suit> {
    @Override
    public int compare(Suit left, Suit right) {
      return left.ordinal() - right.ordinal();
    }
  }

  static class BitCountComparator implements Comparator<Integer> {
    @Override
    public int compare(Integer left, Integer right) {
      return Integer.bitCount(left) - Integer.bitCount(right);
    }
  }

  static class LongBitCountComparator implements Comparator<Long> {
    @Override
    public int compare(Long left, Long right) {
      return Long.bitCount(left) - Long.bitCount(right);
    }
  }

  static class MaskedByteComparator implements Comparator<byte[]> {
    @Override
    public int compare(byte[] left, byte[] right) {
      int a = left[0] & 0xff;
      int b = right[0] & 0xff;
      return a - b;
    }
  }

  static class DirectMaskedByteComparator implements Comparator<byte[]> {
    @Override
    public int compare(byte[] left, byte[] right) {
      return (left[0] & 0xff) - (right[0] & 0xff);
    }
  }

  static class IndirectLengthComparator implements Comparator<String> {
    @Override
    public int compare(String left, String right) {
      int len1 = left.length();
      int len2 = right.length();
      return len1 - len2;
    }
  }

  static class LiteralConstantComparator implements Comparator<Object> {
    @Override
    public int compare(Object left, Object right) {
      return 0 - 1;
    }
  }

  static class MixedBoundedAndUnboundedComparator implements Comparable<MixedBoundedAndUnboundedComparator> {
    private int value;

    @Override
    public int compareTo(MixedBoundedAndUnboundedComparator other) {

      return this.value - other.getClass().getName().length();
    }
  }

  static class MixedUnboundedAndBoundedComparator implements Comparator<String> {
    @Override
    public int compare(String left, String right) {

      return left.length() - right.hashCode();
    }
  }

  static class BoundedButUnsafeComparator implements Comparator<byte[]> {
    @Override
    public int compare(byte[] left, byte[] right) {
      int a = left[0] & 0xff;

      return a - Integer.MIN_VALUE;
    }
  }

  static class SignBitLiteralComparator implements Comparator<String> {
    @Override
    public int compare(String left, String right) {
      // 0x80000000 is the int literal for Integer.MIN_VALUE; left.length() is bounded but this still overflows.

      return left.length() - 0x80000000;
    }
  }

  static class MaskedByUnresolvedMaskComparator implements Comparator<Integer> {
    @Override
    public int compare(Integer left, Integer right) {
      int mask = computeMask(left);
      // mask does not resolve to a constant, so the mask range - and therefore this subtraction - is unknown.

      return (left & mask) - 0;
    }

    private static int computeMask(int seed) {
      return seed > 0 ? 0xff : 0x0f;
    }
  }

  static class DeeplyChainedLocalsComparator implements Comparator<String> {
    @Override
    public int compare(String left, String right) {
      int a = left.length();
      int b = a;
      int c = b;
      int d = c;
      int e = d;
      int f = e;
      int g = f;
      int h = g;
      // The single-write resolution depth cap keeps this conservative: h is not traced all the way back to
      // left.length(), so it is treated as unbounded even though it provably isn't.

      return h - right.length();
    }
  }

  static class IncrementedCounterComparator implements Comparator<String[]> {
    @Override
    public int compare(String[] left, String[] right) {
      int leftCount = 0;
      for (String s : left) {
        leftCount++;
      }
      int rightCount = 0;
      for (String s : right) {
        rightCount++;
      }
      // leftCount and rightCount are mutated with ++, not a single assignment, so they are not resolved to a
      // bounded range even though both loops only ever increment their counter.

      return leftCount - rightCount;
    }
  }

  static class UnknownRangeComparator implements Comparable<UnknownRangeComparator> {
    @Override
    public int compareTo(UnknownRangeComparator other) {
      return this.hashCode() - other.hashCode();
    }
  }

  int subtract(int a, int b) {
    return a - b;
  }

  static class DoubleUtils {
    int compare(int a, int b) {
      return a - b;
    }
  }

  static class NonComparableTest {
    private final long value = 0;

    public int compareTo(NonComparableTest other) {
      return (int) (this.value - other.value);
    }
  }

  static final Object COMPARATOR_LIKE_INT_CAST = new Object() {
    public int compare(Long n1, Long n2) {
      return (int) (n1 - n2);
    }
  };

  static class LookAlikeMethods {
    double compareTo(Object other) {
      return other.hashCode() - 1;
    }

    int compareTo(Object a, Object b) {
      return a.hashCode() - b.hashCode();
    }

    int compare(IntHolder a) {
      return a.value - 1;
    }
  }

  static class NestedLambda implements Comparable<NestedLambda> {
    private int value;

    @Override
    public int compareTo(NestedLambda other) {
      IntSupplier difference = () -> this.value - other.value;
      return Integer.compare(difference.getAsInt(), 0);
    }
  }

  static class LocalClassInCompareTo implements Comparable<LocalClassInCompareTo> {
    private int value;

    @Override
    public int compareTo(LocalClassInCompareTo other) {
      class Difference {
        int between(int a, int b) {
          return a - b;
        }
      }
      return Integer.compare(new Difference().between(this.value, other.value), 0);
    }
  }

  interface CustomComparable<T> {
    int compareTo(T other);
  }

  abstract static class AbstractIntComparator implements Comparator<Integer> {
    @Override
    public abstract int compare(Integer a, Integer b);
  }

  void lambdaCorrect(List<IntHolder> list, List<TimestampedEvent> events) {
    list.sort((a, b) -> Integer.compare(a.value, b.value));
    events.sort((left, right) -> Long.compare(left.timestamp, right.timestamp));
  }

}
