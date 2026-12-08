package checks;

import com.google.api.client.http.HttpResponse;
import com.google.common.primitives.Bytes;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

class StringPrimitiveConstructorCheckSample {

  void bar(char[] chars, String str) {
    String empty = new String();

    String nonempty = new String("Hello world");
    nonempty = new String(chars);
    Double myDouble = new Double(1.1);

    Integer integer = new Integer(1);

    Boolean bool = new Boolean(true);

    Character myChar = new Character('c');

    Long myLong = new Long(1L);

    byte b = 0;
    Byte myByte = new Byte(b);

    Short myShort = new Short((short) 0);

    Float myFloat = new Float(1.0f);

    BigInteger bigInteger0 = new BigInteger(str);
    BigInteger bigInteger1 = new BigInteger("1");
    BigInteger bigInteger2 = new BigInteger("9223372036854775807");
    BigInteger bigInteger3 = new BigInteger("9223372036854775808");
    BigInteger bigInteger4 = new BigInteger("-9223372036854775808");
    BigInteger bigInteger5 = new BigInteger("-9223372036854775809");
    BigInteger bigInteger6 = new BigInteger("error");
    BigDecimal doubleBigDecimal = new BigDecimal(1.1);
    BigDecimal stringBigDecimal = new BigDecimal("1.1");

    BigInteger bigDecimalWithABody = new BigInteger("1") {
      @Override
      public String toString() {
        return "'" + super.toString() + "'";
      }
    };
  }

  void foo() {
    String empty = "";
    String nonempty = "Hello world";
    Double myDouble = Double.valueOf(1.1);
    Integer integer = Integer.valueOf(1);
    Boolean bool = Boolean.valueOf(true);
    BigInteger bigInteger1 = BigInteger.valueOf(1);
    BigInteger bigInteger2 = BigInteger.valueOf(9223372036854775807L);
    BigInteger bigInteger3 = BigInteger.valueOf(-9223372036854775808L);
    BigDecimal doubleBigDecimal = BigDecimal.valueOf(1.1);
    Short myShort = (short) 0;
  }

  /**
   * When semantics is not available, the type of the argument of the constructor will be unknown.
   * We have to be careful to avoid false positives in that case.
   */
  String fromHtttp(HttpResponse response) throws IOException {
    return new String(response.getContent().readAllBytes());
  }

  /**
   * When semantics is not available, the type of the argument of the constructor will be unknown.
   * We have to be careful to avoid false positives in that case.
   */
  public String formGuava(int i1, int i2) {
    return new String(Bytes.toArray(List.of(i1, i2)));
  }
}

class QuickFixes {

  String empty = new String();

  // fix@qf1 {{Replace this "String" constructor with an empty string ""}}


  String nonempty = new String("Hello world");

  // fix@qf2 {{Replace this "String" constructor with the string literal passed as parameter}}


  Double myDouble = new Double(1.1);

  // fix@qf3 {{Replace this "Double" constructor with the double literal passed as parameter}}


  Integer integer = new Integer(1);

  // fix@qf4 {{Replace this "Integer" constructor with the int literal passed as parameter}}


  Boolean bool = new Boolean(true);

  // fix@qf5 {{Replace this "Boolean" constructor with the boolean literal passed as parameter}}


  Character myChar = new Character('c');

  // fix@qf6 {{Replace this "Character" constructor with the char literal passed as parameter}}


  Long myLong = new Long(1L);

  // fix@qf7 {{Replace this "Long" constructor with the long literal passed as parameter}}


  byte b = 0;
  Byte myByte = new Byte(b);

  // fix@qf8 {{Replace this "Byte" constructor with the byte literal passed as parameter}}


  Short myShort = new Short((short) 0);

  // fix@qf9 {{Replace this "Short" constructor with the short literal passed as parameter}}


  Float myFloat = new Float(1.0f);

  // fix@qf10 {{Replace this "Float" constructor with the float literal passed as parameter}}


  BigInteger bigInteger1 = new BigInteger("1");

  // fix@qf11 {{Replace this "BigInteger" constructor with "BigInteger.valueOf()" static method}}


  BigInteger bigInteger2 = new BigInteger("9223372036854775807");

  // fix@qf12 {{Replace this "BigInteger" constructor with "BigInteger.valueOf()" static method}}

}
