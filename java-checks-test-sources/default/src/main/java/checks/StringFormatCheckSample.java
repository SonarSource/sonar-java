package checks;

import java.util.Formattable;
import java.util.Locale;

class StringFormatCheckSample {

  String simple(Object value) {
    return String.format("%s", value);
  }

  String path(String directory, String filename) {
    return String.format("%s/%s", directory, filename);
  }

  String label(String key, Object value) {
    return String.format("%s: %s", key, value);
  }

  String wrapped(String value) {
    return String.format("prefix-%s-suffix", value);
  }

  String localized(Object value) {
    return String.format(Locale.ROOT, "%s", value);
  }

  String escapedPercent(String value) {
    return String.format("100%%: %s", value);
  }

  String numeric(double amount) {
    return String.format("%.2f", amount);
  }

  String padded(int value) {
    return String.format("0x%08X", value);
  }

  String aligned(String name) {
    return String.format("%-20s", name);
  }

  String date(long timestamp) {
    return String.format("%tF", timestamp);
  }

  String dynamic(String format, Object value) {
    return String.format(format, value);
  }

  String composed(String prefix, Object value) {
    return String.format(prefix + "%s", value);
  }

  String extra(Object value, Object unused) {
    return String.format("%s", value, unused);
  }

  String missing() {
    return String.format("%s");
  }

  String indexed(Object value) {
    return String.format("%1$s", value);
  }

  String literalPercent() {
    return String.format("100%%");
  }

  String array(Object[] values) {
    return String.format("%s", values);
  }

  String stringArray(String[] values) {
    return String.format("%s", values);
  }

  String charArray(char[] values) {
    return String.format("%s", values);
  }

  String intArray(int[] values) {
    return String.format("%s", values);
  }

  String emptyFormat() {
    return String.format("");
  }

  String noPlaceholders() {
    return String.format("hello");
  }

  String trailingPercent() {
    return String.format("value%");
  }

  String localizedConcat(String a, String b) {
    return String.format(Locale.ROOT, "%s/%s", a, b);
  }

  String multipleEscapedPercents(String value) {
    return String.format("%%:%s:%%", value);
  }

  String threeArguments(String a, String b, String c) {
    return String.format("%s-%s-%s", a, b, c);
  }

  String localizedNoArgs() {
    return String.format(Locale.ROOT, "hello");
  }

  String localizedArray(Object[] values) {
    return String.format(Locale.ROOT, "%s", values);
  }

  String localizedMissing() {
    return String.format(Locale.ROOT, "%s");
  }

  String localizedExtra(Object value, Object unused) {
    return String.format(Locale.ROOT, "%s", value, unused);
  }

  String localizedNumeric(double value) {
    return String.format(Locale.ROOT, "%.2f", value);
  }

  String localizedTrailingPercent() {
    return String.format(Locale.ROOT, "value%");
  }

  String localizedFormattable(Formattable value) {
    return String.format(Locale.ROOT, "%s", value);
  }

  String localizedFormattableConcat(String prefix, Formattable value) {
    return String.format(Locale.ROOT, "%s/%s", prefix, value);
  }

  String nonLocalizedFormattable(Formattable value) {
    return String.format("%s", value);
  }

  String nonLocalizedFormattableConcat(String prefix, Formattable value) {
    return String.format("%s/%s", prefix, value);
  }

  String escapeSequenceInFormat(int value) {
    return String.format("\045s", value);
  }

  String longFormatString(String a, String b) {
    return String.format("long prefix %s/%s", a, b);
  }

  String inBraces(String value) {
    return String.format("{%s}", value);
  }

  String inParentheses(String value) {
    return String.format("(%s)", value);
  }

  String inSquareBrackets(String value) {
    return String.format("[%s]", value);
  }

  String inSingleQuotes(String value) {
    return String.format("'%s'", value);
  }

  String inDoubleQuotes(String value) {
    return String.format("\"%s\"", value);
  }

  String inBackticks(String value) {
    return String.format("`%s`", value);
  }

  String escapedPercentInBrackets(String value) {
    return String.format("[%%s] %s", value);
  }

  String escapedPercentInQuotes(String value) {
    return String.format("'%%s' %s", value);
  }

  String apostropheInFormat(String owner, String item) {
    return String.format("%s's %s", owner, item);
  }

  String itsFormat(String value) {
    return String.format("it's %s", value);
  }

  String unmatchedClosingBracket(String value) {
    return String.format(")%s", value);
  }

  String escapedPercentInBackticks(String value) {
    return String.format("`%%s` %s", value);
  }

  String nestedBrackets(String value) {
    return String.format("({%s})", value);
  }

  String backtickNoPlaceholder(String value) {
    return String.format("`x` %s", value);
  }

  String betweenQuotedSpans(String value) {
    return String.format("'x' %s 'y'", value);
  }

  String betweenBacktickSpans(String value) {
    return String.format("`x` %s `y`", value);
  }
}
