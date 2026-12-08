package checks;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.List;

public class ShortArrayInitializerCheckSample {

  private static final String[] SAFE_METHODS = new String[] {"GET", "HEAD", "OPTIONS"};

  // fix@qf1 {{Remove the redundant array creation}}


  private static final int[] EMPTY = new int[] {};


  private final char[] separators = new char[] {',', ';'};


  private static final int[][] GRID = new int[][] {{1, 2}, {3, 4}};

  // fix@qf2 {{Remove the redundant array creation}}


  private static final List[] RAW_LISTS = new List[] {};


  private static final String[] NO_INITIALIZER = new String[3];

  private static final String[] SHORTHAND = {"GET", "HEAD"};

  int[] retryDelaysMillis() {
    int[] delays = new int[] {100, 500, 2_000};

    // fix@qf3 {{Remove the redundant array creation}}

    return delays;
  }

  void multipleDeclarators() {
    int[] first = new int[] {1},

      second = new int[] {2};

  }

  void alreadyShorthand() {
    int[] delays = {100, 500};
    String[] methods = {"GET"};
  }

  void sizedCreation() {
    int[] delays = new int[3];
    int[][] grid = new int[2][2];
    int[][] partial = new int[2][];
  }

  void assignmentToExistingVariable() {
    int[] delays;
    delays = new int[] {1, 2};
    delays = new int[0];
  }

  void methodArgument() {
    accepts(new String[] {"GET"});
    acceptsVarargs(new String[] {"GET"});
  }

  String[] returnStatement() {
    return new String[] {"GET"};
  }

  void inferredType() {
    var methods = new String[] {"GET"};
    var grid = new int[][] {{1}};
  }

  void widerDeclaredType() {
    Object[] values = new String[] {"a"};
    Object single = new String[] {"a"};
  }

  void nestedExplicitCreation() {
    int[][] grid = {new int[] {1, 2}, new int[] {3}};
  }

  void annotatedCreatedType() {
    String[] names = new @Marker String[] {"GET"};
    String[] dimensions = new String @Marker [] {"GET"};
    int[][] grid = new int[] @Marker [] {{1}};
  }

  @Methods(value = {"GET", "HEAD"})
  void annotationShorthand() {
  }

  void accepts(String[] methods) {
  }

  void acceptsVarargs(String... methods) {
  }

  @interface Methods {
    String[] value();
  }

  @Target(ElementType.TYPE_USE)
  @interface Marker {
  }
}
