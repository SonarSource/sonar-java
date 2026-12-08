package checks;

public class StringIndexOfRangesCheckSample {

  int foo(){

    String hello = "Hello, world!";
    int index = 0;

    index += hello.indexOf('o', 11, 7);

    index += hello.indexOf('o', 7, 11);
    index += hello.indexOf('o', -1, 11);

    index += hello.indexOf('o', 0, 11);

    index += hello.indexOf("o", 11, 7);

    index += hello.indexOf("llo", 7, 11);
    index += hello.indexOf("world", -1, 11);

    index += hello.indexOf("!", 0, 11);

    index += hello.indexOf("!", 0, hello.length());

    index += "Hi".indexOf('i', 2, 3);

    index += "Hi".indexOf('i', 0, 3);


    var i = 2;
    index += "Hi".indexOf('i', i, 2);
    index += "Hi".indexOf('i', 0, i);

    index += hello.indexOf('o', 0, hello.length() + 1);

    index += hello.indexOf('o', 0, 1 + hello.length());

    index += hello.indexOf('o', 0, hello.length() + 1 - 5 + 2 + 3);
    index += hello.indexOf('o', 0, 1 + hello.length() + 1 - 2 + 5*4);
    index += hello.indexOf('o', 0, hello.length() + i);

    index += hello.indexOf('o', 0, hello.length() - 1);
    index += hello.indexOf('o', 0, hello.length() + 1 - 2*2);
    index += hello.indexOf('o', 0, -hello.length() + 215);
    index += hello.indexOf('o', 0, 215 - hello.length());
    index += hello.indexOf('o', 215 - hello.length(), 0);
    index += hello.indexOf('o', 0, hello.length() * hello.length());

    index += hello.indexOf('o', hello.length() - 2, hello.length() - 5);

    index += hello.indexOf('o', hello.length() - 5, hello.length() - 2);

    index += hello.indexOf('o', hello.length(), hello.length() - 2);


    index += hello.indexOf('o', hello.length() - 2, hello.hashCode() - 5);
    index += hello.indexOf('o', 0, hello.hashCode() + 1);

    index += makeAString().indexOf('o', 0, makeAString().length() + 1);

    var hi = "Hi!";
    index += hello.indexOf('o', 1, hi.length() + 2);
    index += hello.indexOf('o', 0, 1 + hi.length());

    index += hello.indexOf('o', 1, "Abc".length() + 2);

    return index;
  }

  private String someString = "abcdefg";

  String makeAString(){
    someString = someString.substring(1);
    return someString;
  }

}
