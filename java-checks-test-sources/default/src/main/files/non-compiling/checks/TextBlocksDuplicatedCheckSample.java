package checks;

public class StringLiteralDuplicatedCheck {

  public void f() {
    System.out.println("""
      aaaaa""");
    System.out.println("""
      bbbbb""");
    System.out.println("""
      bbbbb""");
    System.out.println("""
      ccccc""");
    System.out.println("""
      ccccc""");
    System.out.println("""
      ccccc""");
    System.out.println("""
      dddd""");
    System.out.println("""
      dddd""");
  }

  interface F {
    default void foo() {
      System.out.println("""
        aaaaa""");
      System.out.println("""
        aaaaa""");
      System.out.println("""
        aaaaa""");

    }
  }
}
class AllConstants {
  private static final String Constant1 = """
    allConstant""";
  private static final String Constant2 = """
    allConstant""";
  private static final String Constant3 = """
          allConstant
      allConstant
        allConstant
       allConstant
    """;

  private static final String Constant4 = """
        allConstant
  
      allConstant
          allConstant
       allConstant
    """;
}
class ConstantAlreadyDefined {

  private static final String A = "constant";
  private static final String B = """
      constant""";
  private static final String C = "constant\nconstant";

  private static final String REPORT_WITHOUT_THRESHOLD = """
                      blabla""";

  void test() {

    System.out.println("""     
      constant""");



    System.out.println("""
      constant""");




    System.out.println("""
      blabla""");


    System.out.println("""
      constant
      constant""");

    System.out.println("blabla");

    System.out.println("""
      blabla""");

    System.out.println("""
      blabla           """);
    System.out.println("""
      blabla           
      """);
    System.out.println("""
      blabla           
""");
  }

  public ConstantAlreadyDefined setProject(Proj project) {
    setFieldValue("""
      projectName""", project.longName());
    setFieldValue("""
      projectKey""", project.key());
    return this;
  }

  private void setFieldValue(String projectName, Object longName) {

  }

  public ConstantAlreadyDefined setProject(String projectKey, String projectName) {
    setFieldValue("""
      projectName""", projectName);
    setFieldValue("""
      projectKey""", projectKey);
    return this;
  }

  private class Proj {
    public Object longName() {
      return null;
    }

    public Object key() {
      return null;
    }
  }
}

class CompleteCoverage {
  private final String notConstant = """
    blablah""";
  private final String notConstant2 = """
    blablah""";
  static String notConstant3 = """
    blablah""";
  String notConstant4;
  int notString = 42;

  private static final String NOT_USED = """
    this constant is not used anywhere""";
}

