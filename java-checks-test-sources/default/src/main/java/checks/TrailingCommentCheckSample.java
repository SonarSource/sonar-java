package checks;

class TrailingCommentCheckSample {
  int i = 0,
    j = 0, // Noncompliant {{Move this trailing comment on the previous empty line.}}
    k = 0;

  // This is compliant
  int a = 0; //    Compliant
  int b = 0; /*    Compliant   */
  int c = 0; // Noncompliant {{Move this trailing comment on the previous empty line.}}
  int d = 0;

  int e = /* Compliant */ 0;
  int f = 0; // NOSONAR
  int g = 0; // NOPMD
  int h = 0; // CHECKSTYLE:OFF
  int l = 0; // checkstyle:off
  int m = 0; // checkstyle:off explanation
  String s = "Hello" + "World"; //$NON-NLS-1$ //$NON-NLS-2$

  /**
   * Size of the buffer in bytes.
   */
  private static final int BUFFER_SIZE = 1024 * 1024 * 5; // 5 MB

  /** Size of the smaller buffer in bytes. */
  private static final int SMALL_BUFFER_SIZE = 1024 * 1024; /* 1 MB */

  /// Size of the larger buffer in bytes.
  /// Used for large inputs.
  private static final int LARGE_BUFFER_SIZE =
    1024 * 1024 * 10; // 10 MB

  /** Size of the default buffer in bytes. */
  private static final int DEFAULT_BUFFER_SIZE =
    1024; // 1 KB

  /** Sizes of the input and output buffers in bytes. */
  private static final int INPUT_BUFFER_SIZE = 1024,
    OUTPUT_BUFFER_SIZE = 2048; // 2 KB

  /** Size of the buffer in bytes. */

  private static final int BUFFER_AFTER_BLANK_LINE = 1024; // Noncompliant {{Move this trailing comment on the previous empty line.}}

  /* Size of the buffer in bytes. */
  private static final int BUFFER_AFTER_BLOCK_COMMENT = 1024; // Noncompliant {{Move this trailing comment on the previous empty line.}}

  // Size of the buffer in bytes.
  private static final int BUFFER_AFTER_LINE_COMMENT = 1024; // Noncompliant {{Move this trailing comment on the previous empty line.}}

  /** Clears pending work. */ void clear() {
    foo(); // Noncompliant {{Move this trailing comment on the previous empty line.}}
  }

  /** Processes pending work. */
  void process() { foo(); // Noncompliant {{Move this trailing comment on the previous empty line.}}
  }

  /** Checks pending work. */
  void check(
    int count) { // Check requests
    foo();
  }

  void foo() {
    int[] m = new int[2];
    if (i == 0) {
      m[0] = 1;
    }
  }
}

/** Provides work to process. */
interface DocumentedTrailingCommentDeclarations { // Implemented by work providers
  /** Returns the next item. */
  Object next(); // May return null

  void reset(); // Noncompliant {{Move this trailing comment on the previous empty line.}}
}
