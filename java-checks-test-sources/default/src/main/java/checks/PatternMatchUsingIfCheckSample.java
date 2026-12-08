package checks;

import static checks.PatternMatchUsingIfCheckSample.Bar.B3;

public class PatternMatchUsingIfCheckSample {

  private static final Const ZERO = new Const(0);

  sealed interface Expr permits Plus, Minus, Const {
  }

  record Plus(Expr lhs, Expr rhs) implements Expr {
  }

  record Minus(Expr lhs, Expr rhs) implements Expr {
  }

  record Const(int value) implements Expr {
  }

  int goodCompute1(Expr expr) {
    switch (expr) {
      case Plus plus when plus.rhs.equals(ZERO) -> {
        return goodCompute1(plus.lhs);
      }
      case Plus plus -> {
        return goodCompute1(plus.lhs) + goodCompute1(plus.rhs);
      }
      case Minus(var l, Expr r) when r.equals(ZERO) -> {
        return goodCompute1(l);
      }
      case Minus(var l, Expr r) -> {
        return goodCompute1(l) - goodCompute1(r);
      }
      case Const(var i) -> {
        return i;
      }
    }
  }

  int goodCompute2() {

    if (mkExpr() instanceof Plus plus && plus.rhs.equals(ZERO)) {
      return goodCompute1(plus.lhs);
    } else if (mkExpr() instanceof Plus plus) {
      return goodCompute1(plus.lhs) + goodCompute1(plus.rhs);
    } else if (mkExpr() instanceof Minus(var l, Expr r) && r.equals(ZERO)) {
      return goodCompute1(l);
    } else if (mkExpr() instanceof Minus(var l, Expr r)) {
      return goodCompute1(l) - goodCompute1(r);
    } else if (mkExpr() instanceof Const(var i)) {
      return i;
    } else {
      throw new AssertionError();
    }
  }

  int goodCompute3(Expr expr) {
    if (expr instanceof Plus plus && plus.lhs.equals(ZERO) && plus.rhs.equals(ZERO)) {
      return 0;
    } else if (expr instanceof Plus) {
      var plus = (Plus) expr;
      return badCompute(plus.lhs) + badCompute(plus.rhs);
    } else if (expr instanceof Minus(var l, Expr r) && r.equals(ZERO)) {
      return badCompute(l);
    } else if (expr instanceof Minus(var l, Expr r)) {
      return badCompute(l) - badCompute(r);
    } else if (expr instanceof Const(var i)) {
      return i;
    } else {
      throw new AssertionError();
    }
  }

  int goodCompute4(Expr expr){
    if (expr instanceof Plus plus && plus.lhs.equals(ZERO) && plus.rhs.equals(ZERO)) {
      return 0;
    } else if (expr instanceof Plus plus) {
      return goodCompute4(plus.lhs) + goodCompute4(plus.rhs);
    } else if (expr instanceof Minus(var l, Expr r) && r.equals(ZERO)) {
      return goodCompute4(l);
    } else if (expr instanceof Minus(var l, Expr r)) {
      return goodCompute4(l) - goodCompute4(r);
    } else if (expr instanceof Const(var i)) {
      return i;
    }
    throw new AssertionError();
  }

  // fix@qf1 {{Replace the chain of if/else with a switch expression.}}

  int badCompute(Expr expr) {

    if (expr instanceof Plus plus && plus.lhs.equals(ZERO) && plus.rhs.equals(ZERO)) {
      return 0;
    } else if (expr instanceof Plus plus) {
      return badCompute(plus.lhs) + badCompute(plus.rhs);
    } else if (expr instanceof Minus(var l, Expr r) && r.equals(ZERO)) {
      return badCompute(l);
    } else if (expr instanceof Minus(var l, Expr r)) {
      return badCompute(l) - badCompute(r);
    } else if (expr instanceof Const(var i)) {
      return i;
    } else {
      throw new AssertionError();
    }
  }


  int badButAcceptableCompute(Expr expr1, Expr expr2) {
    if (expr1 instanceof Plus plus && plus.lhs.equals(ZERO) && plus.rhs.equals(ZERO)) {
      return 0;
    } else if (expr1 instanceof Plus plus) {
      return badCompute(plus.lhs) + badCompute(plus.rhs);
    } else if (expr2 instanceof Minus(var l, Expr r) && r.equals(ZERO)) {
      return badCompute(l);
    } else if (expr1 instanceof Minus(var l, Expr r)) {
      return badCompute(l) - badCompute(r);
    } else if (expr1 instanceof Const(var i)) {
      return i;
    } else {
      throw new AssertionError();
    }
  }

  private static Expr mkExpr() {
    return new Plus(new Const(10), new Minus(new Const(12), new Const(25)));
  }

  // fix@qf3 {{Replace the chain of if/else with a switch expression.}}

  String badFoo1(int x, boolean b) {
    if (b){

      if (x == 0 || x == 1) {
        return "binary";
      } else if (x == -1) {
        return "negative";
      } else {
        return "I don't know!";
      }
    }
    return "?";
  }

  // fix@qf2 {{Replace the chain of if/else with a switch expression.}}

  String badFoo2(int x) {

    if (x == 0 || x == 1) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  // fix@qf5 {{Replace the chain of if/else with a switch expression.}}

  String badFoo3(int x) {
    if (x == 0 || x == 1 || x == -1)
      if (x == -1)
        return "negative";
      else if (x == 0)
        return "zero";
      else
        return "one";
    else
      return "Hello world";
  }

  // fix@qf6 {{Replace the chain of if/else with a switch expression.}}

  String badFoo4(int x) {
    if (0 == x || x == 1 || -1 == x || x == 2)
      if (-1 == x)
        return "negative";
      else if (x == 2 || 0 == x)
        return "even";
      else
        return "one";
    else
      return "Hello world";
  }

  // fix@qf12 {{Replace the chain of if/else with a switch expression.}}

  String badFoo5(Integer x) {

    if (x == 0 || x == 1) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo1(int x) {
    switch (x) {
      case 0, 1 -> {
        return "binary";
      }
      case -1 -> {
        return "negative";
      }
      default -> {
        return "I don't know!";
      }
    }
  }

  String goodFoo2(int x, int y){

    if ((x == 0 || x == 1) && y < 10) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo3(int x, int y) {
    if (x == 0 || x == y) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo4(int x, int y) {
    if (x == 0 || x == 1) {
      return "Hello world";
    } else if (x == y) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo5(int x, int y) {
    if (x == 0 || x == 1 || y == 2)
      if (x == -1)
        return "negative";
      else if (x == y)
        return "zero";
      else
        return "one";
    else if (x == 42)
      return "Hello world";
    else
      return "??";
  }

  String goodFoo6(int x, int y) {
    if (x == 0 || x == -y) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo7(int x) {
    if (x > 0) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo8(int x) {
    if (x > 0 || x == -42) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo9(int x) {
    if (x == 0) {
      return "Hello world";
    } else if (x < 0) {
      return "negative";
    } else {
      return "I don't know!";
    }
  }

  String goodFoo10(int x) {
    if (x == 0 || x == 1) {
      return "Hello world";
    } else if (x == -1) {
      return "negative";
    }
    return "I don't know!";
  }

  enum Bar {
    B1, B2, B3, B4, B5
  }

  // fix@qf4 {{Replace the chain of if/else with a switch expression.}}

  static String badBar1(Bar b) {

    if (b == Bar.B1) {
      return "b1";
    } else if (b == Bar.B2 || b == B3 || b == Bar.B4) {
      return "b234";
    } else {
      return "b5";
    }
  }

  // fix@qf9 {{Replace the chain of if/else with a switch expression.}}

  static String badBar2(Bar b) {
    String s;

    if (b == Bar.B1) {
      return "b1";
    } else if (b == Bar.B2 || b == B3 || b == Bar.B4) {
      return "b234";
    } else {
      s = "b5";
    }
    return s;
  }

  // fix@qf11 {{Replace the chain of if/else with a switch expression.}}

  static int badBar3(Bar b){
    String s;

    if (b == Bar.B1){
      var res = 0;
      res += 1;
      return res;
    } else if (b == Bar.B2)
      return 42;
    else {
      return 25;
    }
  }

  // fix@qf10 {{Replace the chain of if/else with a switch expression.}}

  static void doNotLiftVoidReturns(int x){

    if (x == 0){
      return;
    } else if (x == 1){
      return;
    } else {
      return;
    }
  }

  static void doNotProposeSwitchOnDouble(double x){

    if (x == 0){
      return;
    } else if (x == 1){
      return;
    } else {
      return;
    }
  }

  void coverage(int x) {
    if (x == 1 && x*3<10) {
      System.out.println("one");
    } else if (x == 2) {
      System.out.println("two");
    }
  }

  private static final int ONE = 1;

  // fix@qf7 {{Replace the chain of if/else with a switch expression.}}

  void compatingWithConst(int x) {

    if (x == ONE) {
      System.out.println("one");
    } else if (x == 2) {
      System.out.println("two");
    } else {
      System.out.println("??");
    }
  }

  // fix@qf8 {{Replace the chain of if/else with a switch expression.}}

  void compatingWithSillyMath(int x) {

    if (x == 3*3) {
      System.out.println("one");
    } else if (x == 2) {
      System.out.println("two");
    } else {
      System.out.println("??");
    }
  }

}
