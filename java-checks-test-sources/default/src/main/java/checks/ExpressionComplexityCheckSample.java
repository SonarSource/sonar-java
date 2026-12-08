package checks;

import java.util.function.Supplier;

class ExpressionComplexityCheckSample {
  int a = false ? (true ? (false ? 1 : 0) : 0) : 1;
  int b = false ? (true ? (false ? (true ? 1 : 0) : 0) : 0) : 1;


  boolean c = true || false || true || false || false;
  boolean d = true && false && true && false && true && true;

  boolean e = true | false | true | false;

  void f() {
    if ((true ? 0 : 1) == 0 || false || true && false && true || false) {
    }
  }

  void g() {
    new ExpressionComplexityCheckSample() {
      boolean a = true && true;
      boolean b = true && true;
      boolean c = true && true;
      boolean d = true && true;
      boolean e = true && true;
    };
  }

  void h() {
    boolean foo = true && true && true &&
//                
      new ExpressionComplexityCheckSample() {
        boolean a = true && true && true && false && false;
        boolean a2 = true && true && true;
      }.someThing() &&
      true;
  }

  boolean someThing() {
    return true;
  }

  boolean[] foo = new boolean[] {
    true && true && true && true,
    true && true && true && true && true
  };

  record SD(String applicationName, String serverName, String serverClassPath, String serverArgs, String serverVmArgs) { }
  SD sd;
  String s = "ServerDef[applicationName=" + sd.applicationName() +
      " serverName=" + sd.serverName() +
      " serverClassPath=" + sd.serverClassPath() +
      " serverArgs=" + sd. serverArgs() +
      " serverVmArgs=" + sd.serverVmArgs() +
      "]" ;

  record Stuff(boolean b, String ... s) {}
  Stuff meth(){
    return new Stuff(true && false, true ? "":"plop", true ? "":"plop", true ? "":"plop");
  }


  Runnable lambda() {
    Supplier<Boolean> b1 = false ? () -> true && true : () -> true || false;
    Supplier<Boolean> b2 = false ? () -> true && true && false : () -> true || false;
    return () -> {
      boolean c = true || false || true;
      c = true || false || true;
      boolean a = true && true && true && false && false;
      new ExpressionComplexityCheckSample() {
        boolean a = true && true && true && false && false;
        boolean a2 = true && true && true;
      }.someThing();
    };
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass() || true || false || false) {
      return false;
    }

    return true && true && true && false && false;
  }

  boolean afterEquals = true || false || true || false || false;
}

class ExpressionComplexity2 {
  @Override
  public boolean equals(Object o) {
    class Local {
      boolean insideLocal = true || false || true || false || false;
      @Override
      public boolean equals(Object o) {
        return true && true && true && false && false;
      }
    }
    return true && true && true && false && false;
  }
}

enum AbbreviationOfDays{
  VALUE;
  public boolean foo()  {
    return true || false || true || false || false;
  }
}

record ExpressionComplexityRecord() {
  static boolean b = true || false || true || false || false;
}
