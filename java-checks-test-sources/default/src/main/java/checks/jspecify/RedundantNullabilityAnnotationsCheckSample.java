package checks.jspecify;

import java.util.List;
import javax.annotation.meta.When;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;

@NullMarked
class RedundantNullabilityAnnotationsCheckSampleB {

  @org.jspecify.annotations.NonNull
  @Value("${my.property_jspecify}")
  private String myProperty_jspecify;

  public void methodNonNullParam(@javax.annotation.Nonnull(when= When.ALWAYS) Object o) {
    // ...
  }

  @javax.annotation.Nonnull(when= When.ALWAYS)
  public Integer methodNonNullReturn(Object o) {
    return 0;
  }

  public void methodOkay(Object o) {
    // ...
  }

  @Nullable
  public Boolean methodBooleanNullable(@Nullable Object o) {
    return false;
  }

  @org.jspecify.annotations.Nullable
  public Boolean methodBooleanJNullable(@org.jspecify.annotations.Nullable Object o) {
    return false;
  }

  @NullMarked
  static class InnerClass {

    public void methodOkay(Object o) {
      // ...
    }

  }

  @NullUnmarked
  static class InnerClassUnmarked {

    public void methodOkay(Object o) {
      // ...
    }

  }

}

@NullMarked
class RedundantNullabilityAnnotationsCheckSampleC {

  public void methodNonNullParam(@jakarta.annotation.Nonnull Object o) {
    // ...
  }

  @javax.annotation.Nonnull
  public Integer methodNonNullReturn(Object o) {
    return 0;
  }

  public void methodOkay(Object o) {
    // ...
  }

  @NullMarked
  static class InnerClass {

    public void methodOkay(Object o) {
      // ...
    }

  }

}

class RedundantNullabilityAnnotationsCheckSampleNoAnnotation {

  public void methodNonNullParam(@NonNull Object o) {
    // ...
  }

  public void methodNonNullParamTyped(List<@NonNull Object> o) {
    // ..
  }

  @NonNull
  public Integer methodNonNullReturn(Object o) {
    return 0;
  }

  public void methodOkay(Object o) {
    // ...
  }

  @NullMarked
  static class InnerClass {

    public void methodOkay(Object o) {
      // ...
    }

  }

}

@NullMarked
class RedundantNullabilityAnnotationsCheckSample {

  @Nullable
  private String myProperty_jspecify_okay;

  public void methodNonNullParamNullable(@Nullable Object o) {
    // ...
  }

  public void methodNonNullParam(@NonNull Object o) {
    // ...
  }

  public void methodNonNullParamTyped(List<@NonNull Object> o) {
    // ..
  }

  @Nullable
  public Integer methodNullableReturn(Object o) {
    return 0;
  }

  @NonNull
  public Integer methodNonNullReturn(Object o) {
    return 0;
  }

  public void methodOkay(Object o) {
    // ...
  }

  @NullMarked
  static class InnerClass {

    public void methodOkay(Object o) {
      // ...
    }

  }

}

@NullMarked
class RedundantNullabilityAnnotationsCheckSampleMix {

  public void methodNonNullParam(@jakarta.annotation.Nonnull Object o) {
    // ...
  }

  @javax.annotation.Nonnull
  public Integer methodNonNullReturn(Object o) {
    return 0;
  }

  public void methodOkay(Object o) {
    // ...
  }

  @NullMarked
  static class InnerClass {

    public void methodOkay(Object o) {
      // ...
    }

  }

}

@NullMarked
record RedundantNullabilityAnnotationsCheckSampleRecord(Integer id) {

  public void methodNonNullParam(@jakarta.annotation.Nonnull Object o) {
    // ...
  }

  public void methodNonNullParamTyped(List<@NonNull Object> o) {
    // ..
  }

  @javax.annotation.Nonnull
  public Integer methodNonNullReturn(Object o) {
    return 0;
  }

  public void methodOkay(Object o) {
    // ...
  }

  @NullMarked
  static class InnerClass {

    public void methodOkay(Object o) {
      // ...
    }

  }

}

@NullMarked
interface RedundantNullabilityAnnotationsCheckSampleInterface {

  public void methodNonNullParam(@jakarta.annotation.Nonnull Object o);

  public void methodNonNullParamTyped(List<@NonNull Object> o);

  @javax.annotation.Nonnull
  public Integer methodNonNullReturn(Object o);

  public void methodOkay(Object o);

  @org.jspecify.annotations.NonNull
  static interface InnerClass {

    public void methodOkay(Object o);

  }

  @NullMarked
  static interface InnerRecord {

    public void methodOkay(Object o);

  }

}

enum TEST_COVERAGE {
  ABACUS,
  BABA,
  CIRCUS
}

@NullMarked
class InnerClassTests {
  @NullUnmarked
  class InnerNullmarked {
    @NullMarked
    class Inner {
      @NonNull Object o;
      @Nullable Object o2;
    }
  }

  @NullMarked
  class InnerNullUnmarked {
    @NullUnmarked
    class Inner {
      @NonNull Object o;
      public void methodNonNullParamTyped(List<@Nullable Object> o) {
        // ..
      }
    }
  }

  @NullUnmarked
  class InnerRedundantNullMarked {
    @NullMarked
    class Inner {
      @NullMarked
      class InnerInner {}
    }
  }

  @NullMarked
  class InnerRedundantNullUnmarked {
    @NullUnmarked
    class Inner {
      @NullUnmarked // FN
      class InnerInner {}
    }
  }
}

@NullUnmarked
class InnerClassTestsTwo {
  @NullUnmarked // FN
  class InnerNullmarked {
    @NullMarked
    class Inner {
      @NonNull Object o;
      @Nullable Object o2;
    }
  }
}
