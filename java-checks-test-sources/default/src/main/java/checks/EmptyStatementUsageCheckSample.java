package checks;

import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

;

// fix@qf1 {{Remove this empty statement}}

;
// fix@qf2 {{Remove this empty statement}}


abstract class EmptyStatementUsageCheckSample {
  int a;
  int b;;
  ;

  public EmptyStatementUsageCheckSample() {
    ;
  }

  void foo(boolean condition) {
    for (int i = 0; i < 42; i++)
      ;
    int i = 0;;
    ;

    int a = 0;
    a = 42;

    for (;;) {
      ;

        // fix@qf3 {{Remove this empty statement}}

      break;
    }

    if (i == 0)
      ;
    else
      ;

    if (a == 0)
      ;

    class myInnerClass {};

    do ; while (condition);

    while (condition)
      ;

    for (Object object : getCollection())
      ;

    return;
  }

  abstract void tul();

  Collection getCollection() {
    return new ArrayList();
  };

  class Bar {
  }

  void somethingAfter() {
    ;tul();

    // fix@qf4 {{Remove this empty statement}}

  }
}

class EmptyStatementUsageCheckSampleBar {
  public enum MyEnum { APPLICATION, HANDLER };

  Closeable c = new Closeable() {
    @Override
    public void close() throws IOException {
    };
  };

  void foo (MyEnum scope) {
    switch (scope) {
      case APPLICATION:
        break;
      default:
        ;
    }
  };
}

;

enum EmptyEnum {
  // This is my empty enum full of emptyness
  ;

  boolean foo() {
    return false;
  }

  ;
}

// fix@qf_last_statement {{Remove this empty statement}}

;
