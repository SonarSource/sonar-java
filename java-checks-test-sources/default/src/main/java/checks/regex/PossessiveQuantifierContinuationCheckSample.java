package checks.regex;

import java.util.regex.Pattern;

import static java.util.regex.Pattern.compile;

public class PossessiveQuantifierContinuationCheckSample {

  public void f(Pattern pattern) {
    f(compile("a+abc"));
    f(compile("a+?abc"));
    f(compile("a++abc"));


    f(compile("\\d*+[02468]"));

    f(compile("(\\d)*+([02468])"));

    f(compile("\\d++(?:[eE][+-]?\\d++)?[fFdD]?"));
    f(compile("a*+\\s"));
    f(compile("[+-]?(?:NaN|Infinity|(?:\\d++(?:\\.\\d*+)?|\\.\\d++)(?:[eE][+-]?\\d++)?[fFdD]?|0[xX](?:\\p{XDigit}++(?:\\.\\p{XDigit}*+)?|\\.\\p{XDigit}++)[pP][+-]?\\d++[fFdD]?)"));
    f(compile("aa++bc"));
    f(compile("\\d*+(?<=[02468])"));
    f(compile("(xx++)+x"));

    f(compile("(bx++)+x"));

    f(compile("(?:xx++)+x"));

    f(compile("(xx++)x"));

    f(compile(".*+\\w"));

    f(compile(".*+\\w+"));

    f(compile("(a|b|c)*+(a|b)"));

    f(compile("(:[0-9])?+(:[0-9])?+"));
  }

}
