package checks;

public class SimpleStringLiteralForSingleLineStringsCheckSample {
  
  public void str() {
    String question = """
              What's the point, really?""";

    String question1 = "What's the point, really?";

    String question2 = """
              What's the point, really
              ?""";

    String question3 = """
              What's the point, really\n?""";

  }
}
