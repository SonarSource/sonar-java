package checks.jspecify.nullmarked;

import java.util.List;
import javax.annotation.meta.When;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.springframework.beans.factory.annotation.Value;

@NullMarked
class RedundantNullabilityAnnotationsCheckRedundantClass {

  public void methodNonNullParam(@NonNull Object o) {
    // ...
  }

}

// NullMarked at the package level
class RedundantNullabilityAnnotationsCheckSample {

  @org.jspecify.annotations.NonNull
  @Value("${my.property_jspecify}")
  private String myProperty_jspecify;

  private String myProperty_jspecify_okay;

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

  static class UnMarkedInnerClass {

    public void methodOkay(Object o) {
      // ...
    }

  }

  enum INNER_TEST_COVERAGE {
    ABACUS,
    BABA,
    CIRCUS
  }

}

@NullMarked
class RedundantNullabilityAnnotationsCheckSampleB {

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

  @NullMarked
  static class InnerClass {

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


// NullMarked at the package level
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

// NullMarked at the package level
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

// NullMarked at the package level
interface RedundantNullabilityAnnotationsCheckSampleInterface {

  public void methodNonNullParam(@jakarta.annotation.Nonnull Object o);

  public void methodNonNullParamTyped(List<@NonNull Object> o);

  @javax.annotation.Nonnull
  public Integer methodNonNullReturn(Object o);

  public void methodOkay(Object o);

  @NullMarked
  static interface InnerClass {

    public void methodOkay(Object o);

  }

  @NullMarked
  static interface InnerRecord {

    public void methodOkay(Object o);

  }

  @NullMarked
  static @interface Annotation {
  }

  @NullMarked
  enum InnerEnum {
    A,
    B;

    public void f(@NonNull String s) {
      // Do something
    }
  }

}

enum TEST_COVERAGE {
  ABACUS,
  BABA,
  CIRCUS
}
