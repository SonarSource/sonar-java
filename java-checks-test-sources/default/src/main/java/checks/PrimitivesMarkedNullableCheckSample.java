package checks;

import javax.annotation.CheckForNull;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@interface AnotherAnnotation {
}

@CheckForNull
@interface MyCheckForNull {
}

abstract class PrimitivesMarkedNullableCheckSample {

  @CheckForNull

  abstract int getInt0();


  abstract int getInt1();

  @AnotherAnnotation
  abstract int getInt2();

  @Nullable
  protected abstract boolean isBool();

  // fix@qf1 {{Remove "@Nullable"}}


  @javax.annotation.CheckForNull
  public double getDouble0() { return 0.0; }

  // fix@qf2 {{Remove "@CheckForNull"}}


  @javax.annotation.Nullable
  public double getDouble1() { return 0.0; }

  @org.jspecify.annotations.Nullable
  public double getDouble1_jspecify() { return 0.0; }

  public @org.jspecify.annotations.Nullable double getDouble2_jspecify() { return 0.0; }

  public double getDouble2() { return 0.0; }

  @MyCheckForNull
  public double getDouble2_1() { return 0.0; }

  @Nonnull
  public double getDouble2_2() { return 0.0; }

  @javax.annotation.Nullable
  public Double getDouble3() { return 0.0; }

  @Nullable
  public Double getDouble4() { return 0.0; }

  @Nullable
  public Object getObj0() { return null; }

  @CheckForNull
  public Object getObj1() { return null; }

  public Object getObj2() { return null; }

  protected abstract @Nullable boolean isBool2();

  // fix@qf3 {{Remove "@Nullable"}}


  @CheckForNull
  Object containsAnonymousClass() {
    return new PrimitivesMarkedNullableCheckSampleParent() {
      int getInt0() {
        return 0;
      }
    };
  }

}

abstract class PrimitivesMarkedNullableCheckSampleChild extends PrimitivesMarkedNullableCheckSampleParent {

  abstract int getInt0();

}
