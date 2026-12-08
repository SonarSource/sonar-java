package checks;

class BooleanLiteralCheckSample {

  public void f(boolean var, boolean foo) {
    boolean[] tests = {
    var == false,

    var == true,
    var != false,
    var != true,
    false == var,
    true == var,
    false != var,
    true != var,
    !true,

    // fix@qf_negation_true {{Simplify the expression}}

    !false,

    // fix@qf_negation_false {{Simplify the expression}}

    false && foo(),
    foo() || true,
    true || false,


    var == foo(true),
    !foo,
    foo() && bar()
    };

    boolean exp = foo();
    var = foo() ? true :

      false;

    // fix@qf_cond1 {{Simplify the expression}}

    var = foo() ? false : true;

    // fix@qf_cond2 {{Simplify the expression}}


    var = foo() ? true : exp;

    // fix@qf_cond3 {{Simplify the expression}}

    var = foo() ? false : exp;

    // fix@qf_cond4 {{Simplify the expression}}


    var = foo() ? exp : true;

    // fix@qf_cond5 {{Simplify the expression}}



    var = foo() ? exp : false;

    // fix@qf_cond6 {{Simplify the expression}}



    // The following are reported but we do not suggest a quick fix as it looks more like a bug (see S3923)
    var = foo() ? true : true;

    var = foo() ? false : false;


    Boolean b1 = foo() ? true : null;
    Boolean b2 = foo() ? exp : null;
    Boolean b3 = foo() ? null : false;
    Boolean b4 = foo() ? null : exp;

    var = foo();
    var = foo() || exp;
    var = !foo() && exp;
    var = !foo() || exp;
    var = foo() && exp;
  }

  void quickFixForEquality(boolean var) {
    boolean b;
    b = var == false;

    // fix@qf_equal1 {{Simplify the expression}}


    b = var == true;

    // fix@qf_equal2 {{Simplify the expression}}

    b = var != false;

    // fix@qf_equal3 {{Simplify the expression}}

    b = var != true;

    // fix@qf_equal4 {{Simplify the expression}}



    b = false == var;

    // fix@qf_equal5 {{Simplify the expression}}

    b = true == var;

    // fix@qf_equal6 {{Simplify the expression}}

    b = false != var;

    // fix@qf_equal7 {{Simplify the expression}}

    b = true != var;

    // fix@qf_equal8 {{Simplify the expression}}


    b = true == true;

    // fix@qf_equal9 {{Simplify the expression}}

    b = false == false;

    // fix@qf_equal10 {{Simplify the expression}}

    b = false == true;

    // fix@qf_equal11 {{Simplify the expression}}

    b = true == false;

    // fix@qf_equal12 {{Simplify the expression}}


    b = true != true;

    // fix@qf_equal13 {{Simplify the expression}}

    b = false != false;

    // fix@qf_equal14 {{Simplify the expression}}

    b = false != true;

    // fix@qf_equal15 {{Simplify the expression}}

    b = true != false;

    // fix@qf_equal16 {{Simplify the expression}}

  }

  void quickFixForAndAndOr(boolean var, boolean var2) {
    boolean b;
    b = f() || false;

    // fix@qf_and_or1 {{Simplify the expression}}

    b = f() && true;

    // fix@qf_and_or2 {{Simplify the expression}}


    // When the expression can have side effects, it is not always possible to simply fix the issue.
    // We are not suggesting a quick fix when it would require to extract the side effects.
    b = f() || true;

    b = f() && false;

    // However, the same expression without side effect can be replaced safely
    b = var || true;

    // fix@qf_and_or3 {{Simplify the expression}}

    b = var && false;

    // fix@qf_and_or4 {{Simplify the expression}}


    b = true || f();

    // fix@qf_and_or5 {{Simplify the expression}}

    b = false || f();

    // fix@qf_and_or6 {{Simplify the expression}}

    b = true && f();

    // fix@qf_and_or7 {{Simplify the expression}}

    b = false && f();

    // fix@qf_and_or8 {{Simplify the expression}}


    b = true || true;

    // fix@qf_and_or9 {{Simplify the expression}}

    b = false || true;

    // fix@qf_and_or10 {{Simplify the expression}}

    b = true || false;

    // fix@qf_and_or11 {{Simplify the expression}}

    b = false || false;

    // fix@qf_and_or12 {{Simplify the expression}}


    b = true && true;

    // fix@qf_and_or13 {{Simplify the expression}}

    b = false && true;

    // fix@qf_and_or14 {{Simplify the expression}}

    b = true && false;

    // fix@qf_and_or15 {{Simplify the expression}}

    b = false && false;

    // fix@qf_and_or16 {{Simplify the expression}}


    // Side effect can be nested into a more complex expression
    b = (b ? var : bar()) || true;

    b = (b ? var : var2) || true;

    // fix@qf_side_effect {{Simplify the expression}}


  }

  boolean isNotNull(Object s, boolean exp) {
    boolean result;
    result = s == null ? false : exp;

 // result = s != null && exp;
    // fix@qf_proper_fix {{Simplify the expression}}


    return result;
  }

  boolean externalConditionisFalse(boolean externalCondition, boolean exp) {
    boolean result;
    result = externalCondition ? false : exp;

 // result = !externalCondition && exp;
    // fix@regular_fix {{Simplify the expression}}


    return result;
  }

  boolean doesNotStartWithA(String s, boolean exp) {
    return (s != null) && s.startsWith("a") ? false : exp;

 // return ((s == null) || !s.startsWith("a")) && exp;
    // fix@complex_fix {{Simplify the expression}}






  }

  boolean isNotADuck(String s, boolean exp) {
    return s != null && s.startsWith("d") && s.endsWith("uck") ? false : exp;

 // return (s == null || !s.startsWith("d") || !s.endsWith("uck")) && exp;
    // fix@duck_fix {{Simplify the expression}}








  }

  boolean isADuck(String s, boolean exp) {
    return !isNotADuck(s, exp);
  }

  boolean doesNotHaveWings(String s, boolean isMammal, boolean exp) {
    return isADuck(s, exp) || (isMammal && s != null && s.equals("bat")) ? false : exp;

 // return !isADuck(s, exp) && (!isMammal || s == null || !s.equals("bat")) && exp;
    // fix@wings_qf {{Simplify the expression}}








  }

  boolean foo()          { return true; }
  boolean foo(boolean b) { return b;    }
  boolean bar()          { return true; }
  boolean f()          { return true; }
}
