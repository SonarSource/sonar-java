package checks.security;

import java.util.StringJoiner;

class IntegerToHexStringCheckSample {
  public void foo(StringBuilder sb, byte b, int c) {
    sb.append(Integer.toHexString( b & 0xFF ));
    System.out.println(Integer.toHexString( b & 0xFF ));
    sb.append(Integer.toHexString( b ));
    sb.append(Integer.toHexString( c ));
    sb.append(Integer.toHexString( 12 ));
    System.out.print(Integer.toHexString( b & 0xFF ));
    System.out.print(Integer.toHexString( 0Xff & 23 ));
    System.out.print(Integer.toHexString( b & c ));

    StringJoiner joiner = new StringJoiner("");
    joiner.add(Integer.toHexString( b ));
    joiner.add(Integer.toHexString( c ));
  }

  public void bar(StringBuffer sb, byte b) {
    sb.append(Integer.toHexString( b & 0xFF ));
  }
}
