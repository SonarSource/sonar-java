package checks;

public class StringIsEmptyCheckSample {
  public boolean sample(String s, String t) {
    boolean b;

    // test `length() == 0` and equivalent code

    b = s.length() == 0;
    // fix@qf1 {{Replace with "isEmpty()"}}


    b = s.length() <= 0;
    // fix@qf2 {{Replace with "isEmpty()"}}


    b = s.length() < 1;
    // fix@qf3 {{Replace with "isEmpty()"}}


    // test `length() != 0` and equivalent code
    b = s.length() != 0;
    // fix@qf4 {{Replace with "isEmpty()"}}



    b = s.length() > 0;
    // fix@qf5 {{Replace with "isEmpty()"}}



    b = s.length() >= 1;
    // fix@qf6 {{Replace with "isEmpty()"}}



    // reversed order

    b = 0 == s.length();
    // fix@qf7 {{Replace with "isEmpty()"}}



    b = 0 >= s.length();
    // fix@qf8 {{Replace with "isEmpty()"}}



    b = 1 > s.length();
    // fix@qf9 {{Replace with "isEmpty()"}}



    b = 0 != s.length();
    // fix@qf10 {{Replace with "isEmpty()"}}



    b = 0 < s.length();
    // fix@qf11 {{Replace with "isEmpty()"}}



    b = 1 <= s.length();
    // fix@qf12 {{Replace with "isEmpty()"}}



    // extra parentheses
    b = (s.length()) == 0;
    // fix@qf13 {{Replace with "isEmpty()"}}



    // chained method calls
    b = s.toUpperCase().length() == 0;
    // fix@qf14 {{Replace with "isEmpty()"}}


    // problem in a nested expression
    b = "abc".equals(s) || s.length() == 0;
    // fix@qf15 {{Replace with "isEmpty()"}}


    // zero written in a non-decimal base
    b = s.length() == 0x0;
    // fix@qf16 {{Replace with "isEmpty()"}}


    b = s.length() == 0X0;
    // fix@qf17 {{Replace with "isEmpty()"}}


    b = s.length() == 00;
    // fix@qf18 {{Replace with "isEmpty()"}}


    b = s.length() == 0b0;
    // fix@qf19 {{Replace with "isEmpty()"}}


    b = s.length() == 0B0;
    // fix@qf20 {{Replace with "isEmpty()"}}


    b = 0x0 != s.length();
    // fix@qf21 {{Replace with "isEmpty()"}}



    b = s.length() == 0x1;
    b = s.length() == 01;
    b = s.length() == 0b1;

    b = s.length() == 1;
    b = s.length() > 3;
    b = s.length() <= 10;
    b = 2 < s.length();

    b = s.trim().length() >= 8;

    b = s.length() == t.length();

    b = s.isEmpty();
    b = !s.isEmpty();

    b = 1 < 0;


    return b;
  }
}
