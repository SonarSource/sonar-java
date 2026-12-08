package checks;

public class UseIsEmptyToTestEmptinessOfStringBuilderCheckSample {

  void noncompliantStringBuilder() {
    StringBuilder sb = new StringBuilder();

    if ("".equals(sb.toString())) {

      System.out.println("Empty StringBuilder");
    }

    if (sb.toString().isEmpty()) {
      // fix@qf1 {{Replace with "isEmpty()"}}

      System.out.println("Empty StringBuilder");
    }

    if (sb.toString().length() == 0) {

      System.out.println("Empty StringBuilder");
    }


    if (sb.toString().length() > 0) { // FN
    }

    if (sb.toString().length() < 1) { // FN
    }

    if (!"".equals(sb.toString())) {
      System.out.println("Non-empty StringBuilder");
    }

    boolean inExpression = "".equals(sb.toString());

    if (sb.toString().equals("")) {

      System.out.println("Empty StringBuilder using equals reversed");
    }

    if (!sb.toString().equals("")) {
      System.out.println("Non-empty StringBuilder using equals reversed");
    }

  }

  void quickFix(){
    StringBuilder sb = new StringBuilder();
    var x = sb.toString().isEmpty() && false;
    // fix@qf2 {{Replace with "isEmpty()"}}


  }

  void consume(String s) {
  }

  void noncompliantStringBuffer() {
    StringBuffer sb = new StringBuffer();

    if ("".equals(sb.toString())) {
      System.out.println("Empty StringBuffer");
    }

    if (sb.toString().isEmpty()) {
      System.out.println("Empty StringBuffer");
    }
  }

  void compliantStringBuilder() {
    StringBuilder sb = new StringBuilder();

    if (sb.isEmpty()) {
      System.out.println("Empty StringBuilder");
    }

    if (!sb.isEmpty()) {
      System.out.println("Non-empty StringBuilder");
    }

    boolean expression = sb.isEmpty();

    if (sb.length() == 0) {
      System.out.println("Empty StringBuilder");
    }

    boolean isName = "name".equals(sb.toString());
    boolean singleLetter = sb.toString().length() == 1;
    boolean greaterThan = sb.toString().length() > 1;
    String substring = sb.toString().substring(0, 1);

    String sbString = sb.toString();
    if ("".equals(sbString)) {
      System.out.println("Empty string");
    }

    if (sb.isEmpty()) {
      System.out.println("Empty string");
    }
  }

  void compliantStringBuffer() {
    StringBuffer sb = new StringBuffer();

    if (sb.isEmpty()) {
      System.out.println("Empty StringBuffer");
    }

    if (!sb.isEmpty()) {
      System.out.println("Non-empty StringBuffer");
    }
  }

  void complexExpressions() {
    if (getStringBuilder().toString().isEmpty()) {
      System.out.println("Empty");
    }

    if ("".equals(getStringBuilder().toString())) {
      System.out.println("Empty");
    }

    StringBuilder sb = new StringBuilder();

    if (sb.append("hello").toString().isEmpty()) {
      System.out.println("Empty after append");
    }

    if ((1 == 2 ? sb : new StringBuilder()).toString().isEmpty()) {
      System.out.println("Empty after append");
    }

    if (getStringBuilder().isEmpty()) {
      System.out.println("Empty");
    }
  }

  StringBuilder getStringBuilder() {
    return new StringBuilder("test");
  }
}
