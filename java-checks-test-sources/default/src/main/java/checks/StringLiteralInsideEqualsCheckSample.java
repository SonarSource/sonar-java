package checks;

public class StringLiteralInsideEqualsCheckSample {

  public String foo(String param, String foo, String bar) {
    foo.equals("qux");

    "foo".equals(bar);
    foo.equals("bar".length());
    foo.equalsIgnoreCase("");

    foo("","","")
    .equals
    ("");

    //coverage
    "foo".equals("bar");
    param.compareTo("");
    equals("");
    Covrg cov = new Covrg();
    cov.equals(0);
    cov.equals(bar, 0);
    return "";
  }

  private boolean equals(String s) {
    return false;
  }
  class Covrg {
    public boolean equals(int i) { return true; }
    public boolean equals(String s, int i) { return true; }
  }
}

class StringLiteralInsideEqualsCheckSampleQF{
  void goo(String foooo) {
    foooo.equals("bar");

    // fix@qf1 {{Move "bar" on the left side of .equals}}




    foooo.equals("probably too long to put in context menu");

    // fix@qf2 {{Move "probably "... on the left side of .equals}}



    foooo.equalsIgnoreCase("");

    // fix@qf3 {{Move "" on the left side of .equals}}



    foo()
    .bar().
    equals
    ("");

    // fix@qf4 {{Move "" on the left side of .equals}}



  }

  boolean doesNotHaveWings(String s, boolean isMammal, boolean exp) {
    return (isMammal && s != null && s.equals("bat")) ? false : exp;

    // fix@qf5 {{Move "bat" on the left side of .equals}}


  }

  Fooo foo() {
    return new Fooo();
  }

  class Fooo{
    public String bar() {
      return "";
    }
  }

}
