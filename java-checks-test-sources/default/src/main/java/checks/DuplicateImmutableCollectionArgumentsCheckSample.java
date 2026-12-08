package checks;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import static java.util.Map.entry;

class DuplicateImmutableCollectionArgumentsCheckSample {

  private static final String CONST_A = "keyA";
  private static final String CONST_B = "keyB";
  private static final String CONST_A_ALIAS = "keyA";

  private static final int INT_A = 1;
  private static final int INT_B = 2;
  private static final int INT_A_ALIAS = 1;

  private static final char CHAR_A = 'a';
  private static final char CHAR_A_ALIAS = CHAR_A;
  private static final char CHAR_FROM_INT = 97;
  private static final int INT_FROM_CHAR = 'a';

  enum Color {
    RED, GREEN, BLUE
  }

  private static final Color RED_ALIAS = Color.RED;

  void testMapOf() {
    Map<String, Integer> empty = Map.of();
    Map<String, Integer> single = Map.of("a", 1);
    Map<String, Integer> distinct = Map.of("a", 1, "b", 2, "c", 3);

    Map<String, Integer> duplicateLiteral = Map.of(
      "timeout", 30,
      "retries", 3,
      "timeout", 60
    );

    Map<String, Integer> multipleDuplicates = Map.of(
      "k1", 1,
      "k2", 2,
      "k1", 3,
      "k2", 4,
      "k1", 5
    );

    Map<String, Integer> duplicateConstants = Map.of(
      CONST_A, 1,
      CONST_B, 2,
      CONST_A_ALIAS, 3
    );

    Map<String, Integer> duplicateConstAndLiteral = Map.of(
      CONST_A, 1,
      CONST_B, 2,
      "keyA", 3
    );

    Map<Integer, String> duplicateIntKeys = Map.of(
      1, "one",
      2, "two",
      1, "uno"
    );

    Map<Integer, String> duplicateAliasedInts = Map.of(
      INT_A, "one",
      INT_B, "two",
      INT_A_ALIAS, "uno"
    );

    Map<Integer, String> duplicateIntAndConst = Map.of(
      INT_A, "one",
      INT_B, "two",
      1, "uno"
    );

    Map<Boolean, String> duplicateBoolKeys = Map.of(
      true, "yes",
      false, "no",
      true, "oui"
    );

    Map<String, Integer> parenthesizedKeys = Map.of(
      ("key"), 1,
      "other", 2,
      "key", 3
    );
  }

  void testMapOfVariables(String varKey1, String varKey2) {
    Map<String, Integer> distinctVars = Map.of(varKey1, 1, varKey2, 2);
    Map<String, Integer> sameVar = Map.of(
      varKey1, 1,
      varKey2, 2,
      varKey1, 3
    );
  }

  void testMapOfEntries() {
    Map<String, String> empty = Map.ofEntries();
    Map<String, String> single = Map.ofEntries(Map.entry("a", "b"));
    Map<String, String> distinct = Map.ofEntries(
      Map.entry("k1", "v1"),
      Map.entry("k2", "v2"),
      entry("k3", "v3")
    );

    Map<String, String> duplicateEntries = Map.ofEntries(
      Map.entry("host", "localhost"),
      Map.entry("port", "8080"),
      Map.entry("host", "remotehost")
    );

    Map<String, String> duplicateStaticImport = Map.ofEntries(
      entry("user", "admin"),
      entry("user", "guest")
    );

    Map.Entry<String, String> entryVariable = Map.entry("dynamic", "val");
    Map<String, String> entryVarMap = Map.ofEntries(entryVariable);
  }

  void testSetOf() {
    Set<String> empty = Set.of();
    Set<String> single = Set.of("a");
    Set<String> distinct = Set.of("a", "b", "c");

    Set<String> duplicateStrings = Set.of(
      "read",
      "write",
      "read"
    );

    Set<String> duplicateConcat = Set.of(
      "ab",
      "cd",
      "a" + "b"
    );

    Set<Integer> duplicateNumbers = Set.of(
      10,
      20,
      10
    );

    Set<String> duplicateConsts = Set.of(
      CONST_A,
      CONST_B,
      CONST_A
    );

    Set<Color> duplicateEnums = Set.of(
      Color.RED,
      Color.GREEN,
      Color.RED
    );

    Set<Color> duplicateAliasedEnums = Set.of(
      Color.RED,
      Color.BLUE,
      RED_ALIAS
    );

    Set<String> multipleSetDuplicates = Set.of(
      "x",
      "x",
      "x"
    );
  }

  void testCharAndIntAreDistinct() {
    Set.of('a', 97);
    Set.of(97, 'a');
    Set.of((CHAR_A), (97));
    Set.of(97, CHAR_A_ALIAS);
    Set.of(CHAR_FROM_INT, 97);
    Set.of('a', INT_FROM_CHAR);
    Map.of('a', "first", 97, "second");
    Map.of(97, "first", 'a', "second");
    Map.of(CHAR_A, "first", 97, "second");
    Map.of(97, "first", CHAR_A_ALIAS, "second");
    Map.ofEntries(entry('a', "first"), entry(97, "second"));
    Map.ofEntries(entry(97, "first"), entry('a', "second"));
    Map.ofEntries(entry(CHAR_A, "first"), entry(97, "second"));
    Map.ofEntries(entry(97, "first"), entry(CHAR_A_ALIAS, "second"));
  }

  void testDuplicateChars() {
    Set.of(
      'a',

      'a'

    );
    Set.of(
      CHAR_A_ALIAS,

      'a'

    );
    Set.of(
      CHAR_FROM_INT,

      'a'

    );
    Map.of(
      'a', "first",

      CHAR_A, "second"

    );
    Map.ofEntries(
      entry(CHAR_A, "first"),

      entry('a', "second")

    );
  }

  void testPromotedChars() {
    Set.of(
      +'a',

      97

    );
    Set.of(
      INT_FROM_CHAR,

      97

    );
    Set.of(
      CHAR_A + 0,

      97

    );
  }

  void testSetOfVariables(String v1, String v2) {
    Set<String> distinctVars = Set.of(v1, v2);
    Set<String> duplicateVars = Set.of(
      v1,
      v2,
      v1
    );
  }

  void testNonDeterministicExpressionsAreCompliant() {
    Set<Object> newObjects = Set.of(new Object(), new Object());
    Set<String> methodCalls = Set.of(generateId(), generateId());
    Set<UUID> randomUuids = Set.of(UUID.randomUUID(), UUID.randomUUID());
  }

  void testListOfPermitsDuplicates() {
    List<String> list = List.of("dup", "dup", "dup");
  }

  static class CyclicDeclarations {
    int a;
    int b;
    int self;

    void setA() {
      a = b;
    }

    void setB() {
      b = a;
    }

    void setSelf() {
      self = self;
    }

    void testCyclic() {
      Map<Integer, String> map = Map.of(a, "a", b, "b");
      Set<Integer> set = Set.of(self, 1);
    }
  }

  private String generateId() {
    return UUID.randomUUID().toString();
  }
}
