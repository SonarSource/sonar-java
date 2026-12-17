package checks;

import java.nio.ByteBuffer;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Supplier;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;

class SQLInjectionHexEncodedBuilders {

  private static final class TestDigest extends DigestUtils {
    TestDigest() {
      super("SHA-256");
    }

    @Override
    public String digestAsHex(String value) {
      return value;
    }
  }

  private static int size(CharSequence value) {
    return value.length();
  }

  String create(Statement stmt, byte[] digest) throws SQLException {
    StringBuilder name = new StringBuilder("tmp_");
    String snapshot = HexFormat.of().formatHex(name, digest).toString();
    stmt.execute("CREATE TEMPORARY TABLE " + name.toString() + " AS SELECT 1");
    return snapshot;
  }

  void readOriginalAfterLength(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    int length = HexFormat.of().formatHex(builder, data).length();
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void readOriginalAfterSliceSnapshot(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    String snapshot = HexFormat.of().formatHex(builder, data, 0, data.length).toString();
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void readOriginalAfterBufferSnapshot(Statement stmt, byte[] data) throws SQLException {
    StringBuffer builder = new StringBuffer("tmp_");
    String snapshot = HexFormat.of().formatHex(builder, data).toString();
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void directStringConversion(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    stmt.execute("SELECT * FROM " + HexFormat.of().formatHex(builder, data));
  }

  void formatConversion(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    stmt.execute("SELECT * FROM " + String.format("%s", HexFormat.of().formatHex(builder, data)));
  }

  void readOnlyAliasOriginal(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    StringBuilder alias = HexFormat.of().formatHex(builder, data);
    String copy = alias.toString();
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void readOriginalAfterFixedAppend(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    HexFormat.of().formatHex(builder, data).append("_v");
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void nestedHexWrites(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    HexFormat.of().formatHex(HexFormat.of().formatHex(builder, data), data);
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void voidLambda(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    Runnable write = () -> HexFormat.of().formatHex(builder, data);
    write.run();
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void safeStreamOfHex(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    List.of(data).forEach(part -> HexFormat.of().formatHex(builder, part));
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void directConcatOfLocal(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    String name = "prefix_" + HexFormat.of().formatHex(builder, data);
    stmt.execute("SELECT * FROM " + name);
  }

  void readOnlyHelper(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    int count = size(HexFormat.of().formatHex(builder, data));
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void formattingResultInTemplate(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    String name = "tmp_%s".formatted(HexFormat.of().formatHex(builder, data));
    stmt.execute("SELECT * FROM " + name);
  }

  void switchStatementDiscardsBuilder(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    switch (data.length) {
      default -> HexFormat.of().formatHex(builder, data);
    }
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void switchReturnsAliasForRead(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    StringBuilder alias = switch (data.length) {
      default -> HexFormat.of().formatHex(builder, data);
    };
    int length = alias.length();
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void aliasNoLongerReferencesOriginal(Statement stmt, byte[] data, String text) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    StringBuilder alias = HexFormat.of().formatHex(builder, data);
    alias = new StringBuilder();
    alias.append(text);
    stmt.execute("SELECT * FROM " + builder.toString());
  }

  void digestOverrideBaseType(Statement stmt, String text) throws SQLException {
    DigestUtils codec = new TestDigest();
    stmt.execute("SELECT * FROM tmp_" + codec.digestAsHex(text)); // Noncompliant
  }

  static final class CustomAlphabet extends Hex {

    void codecCustomByteAlphabet(Statement stmt, byte[] data, char[] alphabet) throws SQLException {
      stmt.execute("SELECT * FROM tmp_" + new String(Hex.encodeHex(data, alphabet))); // Noncompliant
    }

    void codecCustomBufferAlphabet(Statement stmt, byte[] data, char[] alphabet) throws SQLException {
      stmt.execute("SELECT * FROM tmp_" + new String(Hex.encodeHex(ByteBuffer.wrap(data), alphabet))); // Noncompliant
    }
  }

  void unencodedCharAppended(Statement stmt, byte[] data, char ch) throws SQLException {
    stmt.execute("SELECT * FROM " + new StringBuilder("tmp_").append(HexFormat.of().formatHex(data)).append(ch).toString()); // Noncompliant
  }

  void unencodedCharInLocal(Statement stmt, byte[] data, char ch) throws SQLException {
    String name = "tmp_" + HexFormat.of().formatHex(data) + ch;
    stmt.execute("SELECT * FROM " + name); // Noncompliant
  }

  void formattedCharacter(Statement stmt, byte[] data, char ch) throws SQLException {
    stmt.execute("SELECT * FROM tmp_" + String.format("%s%c", HexFormat.of().formatHex(data), (int) ch)); // Noncompliant
  }

  void rawCharacterInBuilder(Statement stmt, byte[] data, char ch) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    HexFormat.of().formatHex(builder, data);
    builder.append(ch);
    stmt.execute("SELECT * FROM " + builder.toString()); // Noncompliant
  }

  void unencodedBoxedCharacter(Statement stmt, byte[] data, char ch) throws SQLException {
    Character value = ch;
    String name = "tmp_" + HexFormat.of().formatHex(data) + value;
    stmt.execute("SELECT * FROM " + name); // Noncompliant
  }

  private static void fill(StringBuilder target, String text) {
    target.append(text);
  }

  void helperAppendsDynamicText(Statement stmt, byte[] data, String text) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    fill(HexFormat.of().formatHex(builder, data), text);
    stmt.execute("SELECT * FROM " + builder.toString()); // Noncompliant
  }

  void lambdaReturnsBuilder(Statement stmt, byte[] data, String text) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    Supplier<StringBuilder> supplier = () -> HexFormat.of().formatHex(builder, data);
    supplier.get().append(text);
    stmt.execute("SELECT * FROM " + builder.toString()); // Noncompliant
  }

  void aliasAppendsDynamicText(Statement stmt, byte[] data, String text) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    StringBuilder alias = HexFormat.of().formatHex(builder, data);
    alias.append(text);
    stmt.execute("SELECT * FROM " + builder.toString()); // Noncompliant
  }

  void aliasReplacedOnlyConditionally(Statement stmt, byte[] data, String text, boolean replace) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    StringBuilder alias = HexFormat.of().formatHex(builder, data);
    if (replace) {
      alias = new StringBuilder();
    }
    alias.append(text);
    stmt.execute("SELECT * FROM " + builder.toString()); // Noncompliant
  }

  void aliasReplacedByOriginal(Statement stmt, byte[] data, String text) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    StringBuilder alias = HexFormat.of().formatHex(builder, data);
    alias = new StringBuilder();
    alias = builder;
    alias.append(text);
    stmt.execute("SELECT * FROM " + builder.toString()); // Noncompliant
  }

  void switchReturnsAliasForAppend(Statement stmt, byte[] data, String text) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    StringBuilder alias = switch (data.length) {
      default -> HexFormat.of().formatHex(builder, data);
    };
    alias.append(text);
    stmt.execute("SELECT * FROM " + builder.toString()); // Noncompliant
  }

  void characterCodeFormattedAsCharacter(Statement stmt, byte[] data, int code) throws SQLException {
    stmt.execute("SELECT * FROM tmp_" + String.format("%s%c", HexFormat.of().formatHex(data), code)); // Noncompliant
    stmt.execute("SELECT * FROM tmp_" + "%s%c".formatted(HexFormat.of().formatHex(data), code)); // Noncompliant
    stmt.execute("SELECT * FROM tmp_" + String.format("%s%d", HexFormat.of().formatHex(data), code));
  }

  void hexAppendedBuilderReadsAreFixed(Statement stmt, byte[] data) throws SQLException {
    StringBuilder builder = new StringBuilder("tmp_");
    stmt.execute("SELECT * FROM " + HexFormat.of().formatHex(builder, data).append("_v").toString());
    stmt.execute("SELECT * FROM " + HexFormat.of().formatHex(builder, data).toString());
  }
}
