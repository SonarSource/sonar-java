package checks;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

class BigDecimalDoubleConstructorCheckSample {
  MathContext mc;
  BigDecimal bd1 = new BigDecimal("1");
  BigDecimal bd1_1 = new BigDecimal("2", mc);
  BigDecimal bd1_2 = new BigDecimal(new BigInteger("10"), mc);
  BigDecimal bd1_3 = new BigDecimal(1);
  BigDecimal bd2 = new BigDecimal(2.0);

  // fix@qf1 {{Replace with BigDecimal.valueOf}}

  BigDecimal bd4 = new BigDecimal(2.0, mc);

  // fix@qf1_2 {{Replace with BigDecimal("2.0",}}

  BigDecimal bd43 = new BigDecimal(123.0, mc);

  // fix@qf1_3 {{Replace with BigDecimal("123.0",}}


  BigDecimal bd5 = new BigDecimal(2.0f);
  BigDecimal bd6 = new BigDecimal(2.0f, mc);

  // fix@qf1_4 {{Replace with BigDecimal("2.0",}}


  BigDecimal bd6_2 = new BigDecimal(2.0d, mc);

  // fix@qf1_5 {{Replace with BigDecimal("2.0",}}


  BigDecimal bd6_3 = new BigDecimal(2.0F, mc);

  // fix@qf1_6 {{Replace with BigDecimal("2.0",}}


  BigDecimal bd6_4 = new BigDecimal(2.0D, mc);

  // fix@qf1_7 {{Replace with BigDecimal("2.0",}}


  BigDecimal bd3 = BigDecimal.valueOf(2.0);

  Double d = 0.1;
  BigDecimal bd7 = new BigDecimal(d);
  BigDecimal bd8 = new BigDecimal((Double) 0.1);
  BigDecimal bd8_3 = new BigDecimal(d, mc);


  double d2 = 0.1;
  BigDecimal bd7_2 = new BigDecimal(d2);
  BigDecimal bd8_2 = new BigDecimal((double) 0.1);

  Float f = 0.1f;
  BigDecimal bd9 = new BigDecimal(f);
  BigDecimal bd10 = new BigDecimal((Float) 0.1f);

  float f2 = 0.1f;
  BigDecimal bd9_2 = new BigDecimal(f2);
  BigDecimal bd10_2 = new BigDecimal((float) 0.1);

  // fix@qf2 {{Replace with BigDecimal.valueOf}}


  Object myDoubleObject = 23.5d;
  BigDecimal bd11 = new BigDecimal((Double) myDoubleObject);

  Object myIntObject = 12;
  BigDecimal bd12 = new BigDecimal((Integer) myIntObject);
  BigDecimal bd13 = new BigDecimal((Integer) 1);
}
