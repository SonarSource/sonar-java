import java.util.function.IntUnaryOperator;

class BadLocalVariableName {

  // Instance/class fields are not checked by this rule at all, regardless of underscores
  int _instanceField;
  static int _staticField;

  BadLocalVariableName(
    int godParam,
    int BAD_CONSTRUCTOR_PARAM,

    int _goodConstructorParam

  ) {}

  void method(
    int goodParam,
    int BAD_FORMAL_PARAMETER,

    int _goodParam

  ) {
    int BAD;
    int good;
    int _good;
    int good_;
    int __myVar__;
    int _BAD;

    int BAD_;


    for (int I = 0; I < 10; I++) {
      int D;
    }

    for (good = 0; good < 10; good++) {
    }

    try (Closeable BAD_RESOURCE = open()) {
    } catch (IOException BAD_EXCEPTION) {
    } catch (IllegalStateException E) {
    } catch (Exception EX) {
    }
  }

  Object FIELD_SHOULD_NOT_BE_CHECKED = new Object(){
    {
      int BAD;
    }
  };

  void forEachMethod() {
    int MY_CONSTANT_IS_NOT_A_CONSTANT = 21;
    final int MY_LOCAL_CONSTANT = 42;
    final String MY_OTHER_LOCAL_CONSTANT = "42";
    final Integer MY_ALTERNATE_CONSTANT = Integer.valueOf(42);
    for (byte C : "".getBytes()) {
      int D;
    }
  }

  void foo() {
    IntUnaryOperator f1 = (int _) -> 0;
    IntUnaryOperator f2 = _ -> 0;
    IntUnaryOperator f3 = _good -> 0;
    IntUnaryOperator f4 = good_ -> 0;
    IntUnaryOperator f5 = _BAD -> 0;

  }

  // Method names are not checked by this rule
  void _underscoreMethod() {
    int good;
  }
}
