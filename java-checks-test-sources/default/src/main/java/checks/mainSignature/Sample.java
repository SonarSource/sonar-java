package checks.mainSignature;

public class Sample {
  public static class Traditional {
    public static void main(String[] args) {
      System.out.println("traditional");
    }
  }

  public static class NoArg {
    public static void main() {
      System.out.println("no arg");
    }
  }

  public static class Instance {
    void main(String[] args) {
      System.out.println("instance");
    }
  }

  public static class Wrong {
    public static void main(String[] args) {
      System.out.println(new Wrong().main(42));
    }

    int main(int x) {

      return x * x;
    }

    String main(String x, String y) {

      return "";
    }
  }

  public static class WrongReturn {
    public static int main(String[] args) {

      return 1;
    }
  }

  @interface MyAnnotation {
    String main() default "";

  }

  enum MyEnum {
    A, B;

    void main(int x) {

    }
  }

  record MyRecord(int value) {
    void main(int x) {

    }

    static void main(String[] args) {
    }
  }
}
