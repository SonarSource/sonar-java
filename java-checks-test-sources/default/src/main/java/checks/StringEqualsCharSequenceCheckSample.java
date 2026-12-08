package checks;

import java.nio.CharBuffer;
import java.util.List;

class StringEqualsCharSequenceCheckSample {

  boolean test(String str, StringBuilder sb, StringBuffer sbuf, CharSequence cs, CharBuffer cb, String otherStr, Object obj) {
    boolean b1 = str.equals(sb);

    // fix@qf1 {{Replace with "contentEquals()"}}


    boolean b2 = str.equals(sbuf);

    // fix@qf2 {{Replace with "contentEquals()"}}


    boolean b3 = str.equals(cs);

    // fix@qf3 {{Replace with "contentEquals()"}}


    boolean b4 = str.equals(cb);

    // fix@qf4 {{Replace with "contentEquals()"}}


    boolean b5 = "literal".equals(sb);

    // fix@qf5 {{Replace with "contentEquals()"}}


    boolean c1 = str.equals(otherStr);
    boolean c2 = str.contentEquals(sb);
    boolean c3 = str.contentEquals(sbuf);
    boolean c4 = str.contentEquals(cs);
    boolean c5 = str.contentEquals(cb);
    boolean c6 = str.equals(obj);
    boolean c7 = str.equals(null);
    boolean c8 = cs.equals(str);
    boolean c9 = sb.equals(str);
    boolean c10 = obj.equals(sb);

    return b1 && b2 && b3 && b4 && b5 && c1 && c2 && c3 && c4 && c5 && c6 && c7 && c8 && c9 && c10;
  }

  <T extends String> boolean testGenericString(String str, T genericStr) {
    return str.equals(genericStr);
  }

  <T extends CharSequence> boolean testGenericCharSequence(String str, T genericCs) {
    return str.equals(genericCs);

    // fix@qfGeneric {{Replace with "contentEquals()"}}

  }

  boolean testWildcard(String str, List<? extends String> stringList, List<? extends CharSequence> csList) {
    boolean w1 = str.equals(stringList.get(0));
    boolean w2 = str.equals(csList.get(0));

    // fix@qfWildcard {{Replace with "contentEquals()"}}

    return w1 && w2;
  }

  <T extends String> boolean testReceiverGenericString(T genericStr, StringBuilder sb, CharSequence cs) {
    boolean r1 = genericStr.equals(sb);

    // fix@qfRecGen1 {{Replace with "contentEquals()"}}


    boolean r2 = genericStr.equals(cs);

    // fix@qfRecGen2 {{Replace with "contentEquals()"}}


    return r1 && r2;
  }

  boolean testReceiverWildcard(List<? extends String> stringList, StringBuilder sb) {
    return stringList.get(0).equals(sb);

    // fix@qfRecWildcard {{Replace with "contentEquals()"}}

  }

  static class CustomCharSequence implements CharSequence {
    @Override public int length() { return 0; }
    @Override public char charAt(int index) { return 'a'; }
    @Override public CharSequence subSequence(int start, int end) { return ""; }
  }

  boolean testCustom(String str, CustomCharSequence custom) {
    return str.equals(custom);

    // fix@qfCustom {{Replace with "contentEquals()"}}

  }
}
