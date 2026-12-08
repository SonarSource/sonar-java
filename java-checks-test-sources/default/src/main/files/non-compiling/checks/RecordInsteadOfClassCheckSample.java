package checks;

import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

public class RecordInsteadOfClassCheckSample {
  public final class NotCompiling extends Unknown {
    private final int i;

    public NotCompiling(final int i) {
      this.i = i;
    }

    public int getI() {
      return i;
    }
  }

  public final class DefinitelyFinal {
    private final int i;

    public DefinitelyFinal(final int i) {
      this.i = i;
    }

    public int getI() {
      return i;
    }
  }

  @UnknownFrameworkAnnotation
  public final class UnknownAnnotatedClass {
    private final int i;

    public UnknownAnnotatedClass(final int i) {
      this.i = i;
    }

    public int getI() {
      return i;
    }
  }
}
