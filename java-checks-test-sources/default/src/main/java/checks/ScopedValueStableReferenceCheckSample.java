package checks;

import java.util.Objects;
import org.apache.commons.lang3.tuple.Pair;

class ScopedValueStableReferenceCheckSample {

  private static final ScopedValue<String> VALUE = ScopedValue.newInstance();

  public void where() {
    ScopedValue.where(ScopedValue.newInstance(), "inaccessible").run(() -> {

      // Cannot reference the scoped value here, as it has no name.
    });
  }

  public void chainedWhere() {
    ScopedValue<String> scopedValue = ScopedValue.newInstance();
    ScopedValue.where(scopedValue, "accessible").where(ScopedValue.newInstance(), "inaccessible").run(() -> {

    });
  }

  public void nestedArgument() {
    ScopedValue.where(Objects.requireNonNull(ScopedValue.newInstance()), "scopedValue").run(() -> {});

    ScopedValue.where((ScopedValue.newInstance()), "scopedValue").run(() -> {});

    ScopedValue.where(Pair.of(ScopedValue.newInstance(), 0).getLeft(), "scopedValue").run(() -> {});

    ScopedValue<String> scopedValue;
    ScopedValue.where(Pair.of((scopedValue = ScopedValue.newInstance()), ScopedValue.newInstance()).getLeft(), "scopedValue").run(scopedValue::get);

  }

  public String readFieldInWhere() {
    return ScopedValue.where(VALUE, "field value").call(VALUE::get);
  }

  public String readLocalVarInWhere() {
    ScopedValue<String> value = ScopedValue.newInstance();
    return ScopedValue.where(value, "local value").call(value::get);
  }

  public String assignLocalVarInWhere() {
    ScopedValue<String> value;
    String result = ScopedValue.where((value = ScopedValue.newInstance()), "local value").call(value::get);
    result = ScopedValue.where((value = ((ScopedValue.newInstance()))), "local value").call(value::get);
    return result;
  }

}
