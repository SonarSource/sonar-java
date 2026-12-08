package checks;

public class DepthOfInheritanceTreeCheckSample extends One {

  void foo() {
    Object o = new DepthOfInheritanceTreeCheckSample() {};
  }
}

class One extends Two {}
class Two {}

enum Any {
  enumConst {

    class Dit2 extends One {}

    @Override
    public String getString() {
      return "string";
    }
  };

  public abstract String getString();
}
