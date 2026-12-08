package checks;

import org.sonar.api.Properties;

class LeftCurlyBraceStartLineCheckSample {


  class Gul
  {
  }

  class
  Doo {
  }

  class Koo
  {
    void koo() {
    }
  }

  class Bar
  {
    void bar()
    {
    }
  }

  @Properties({
  })
  class Exceptions
  {
    int[] numbers = new int[] { 0, 1 };
  }
  public @interface Resolver
  {
    String codeRuleId();
  }
}

