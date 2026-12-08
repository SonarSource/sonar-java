package checks;

public class StringIsBlankCheckSample {
  public boolean sample(String s, StringBuilder sb) {
    boolean b;

    // test `strip().length() == 0` and equivalent code

    b = s.strip().length() == 0;
    // fix@qf1 {{Replace with "isBlank()"}}


    b = s.strip().length() <= 0;
    // fix@qf2 {{Replace with "isBlank()"}}


    b = s.strip().length() < 1;
    // fix@qf3 {{Replace with "isBlank()"}}


    // test `strip().length() != 0` and equivalent code

    b = s.strip().length() != 0;
    // fix@qf4 {{Replace with "isBlank()"}}



    b = s.strip().length() > 0;
    // fix@qf5 {{Replace with "isBlank()"}}



    b = s.strip().length() >= 1;
    // fix@qf6 {{Replace with "isBlank()"}}



    // reversed order

    b = 0 == s.strip().length();
    // fix@qf7 {{Replace with "isBlank()"}}



    b = 0 != s.strip().length();
    // fix@qf8 {{Replace with "isBlank()"}}



    // extra parentheses

    b = (s.strip().length()) == 0;
    // fix@qf9 {{Replace with "isBlank()"}}



    // the `strip()` call is not directly chained, so only emptiness can be simplified
    b = (s.strip()).length() == 0;
    // fix@qf10 {{Replace with "isEmpty()"}}


    // chained method calls

    b = s.toUpperCase().strip().length() == 0;
    // fix@qf11 {{Replace with "isBlank()"}}


    b = sb.toString().strip().length() == 0;
    // fix@qf12 {{Replace with "isBlank()"}}


    // `trim()` does not remove the same characters as `isBlank()` considers white space,
    // so the message and the quick fix spell out what changes

    b = s.trim().length() == 0;
    // fix@qf13 {{Replace with "isBlank()" (Unicode whitespace is treated as blank, control characters as non-blank)}}


    b = s.trim().length() > 0;
    // fix@qf14 {{Replace with "isBlank()" (Unicode whitespace is treated as blank, control characters as non-blank)}}



    b = 0 == s.trim().length();
    // fix@qf15 {{Replace with "isBlank()" (Unicode whitespace is treated as blank, control characters as non-blank)}}



    b = s.toLowerCase().trim().length() == 0;
    // fix@qf16 {{Replace with "isBlank()" (Unicode whitespace is treated as blank, control characters as non-blank)}}


    b = s.trim().length() == 1;
    b = s.trim().length() >= 8;

    b = s.strip().length() == 1;
    b = s.strip().length() > 3;
    b = s.strip().length() >= 8;
    b = s.strip().length() == sb.length();

    b = s.isBlank();
    b = !s.isBlank();

    return b;
  }
}
