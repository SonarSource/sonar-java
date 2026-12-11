import java.util.ArrayList;
import java.util.stream.IntStream;

class RawCasts<T1, T2> {
  interface DataType<T> {
  }

  interface SelectField<T> {
  }

  interface Field<T> extends SelectField<T> {
  }

  interface Row2<A, B> {
  }

  static class Tools {
    static <T> Field<T> field(T value) {
      return null;
    }

    static <T> Field<T> field(Object value, Field<T> field) {
      return null;
    }

    static <T> Field<T> field(Object value, Class<T> type) {
      return null;
    }

    static <T> Field<T> field(Object value, DataType<T> type) {
      return null;
    }
  }

  static <A, B> Row2<A, B> row(A first, B second) {
    return null;
  }

  static <A, B> Row2<A, B> row(SelectField<A> first, SelectField<B> second) {
    return null;
  }

  DataType<?> dataType(int index) {
    return null;
  }

  Object between(T1 first, T2 second) {
    return between(row(Tools.field(first, (DataType) dataType(0)), Tools.field(second, (DataType) dataType(1))));
  }

  Object between(Field first, Field second) {
    return null;
  }

  Object between(Row2 row) {
    return null;
  }

  void redundantCasts(ArrayList<String> strings) {
    Object fromObject = (Object) strings;
  }

  <U> RawCasts<U, T2> rawCastOfThis() {
    return (RawCasts) this;
  }

  static <T> Field<T> inline(Object value, DataType<T> type) {
    return null;
  }

  static <T> Field<T> inline(Object value, Class<T> type) {
    return null;
  }

  static <T> Field<T> inline(Object value, Field<T> type) {
    return null;
  }

  static Field<Byte> boxedArgument(byte value, DataType<Byte> type) {
    return inline((Object) value, type);
  }

  long[] widenedInLambda(int[] values) {
    return IntStream.of(values).mapToLong(i -> (long) i).toArray();
  }
}
