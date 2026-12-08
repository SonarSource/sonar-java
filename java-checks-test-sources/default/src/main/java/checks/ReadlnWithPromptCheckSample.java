package checks;

public class ReadlnWithPromptCheckSample {

  private static final String text = IO.readln("Enter your name: ");

  void nonCompliant() {
    IO.print("Enter your name: ");
    String name = IO.readln();

    IO.print(name);

    IO.println("Enter your age: ");
    String age = IO.readln();

    IO.print(age);

    IO.print("Enter city: ");
    IO.readln();

  }

  void compliant() {
    IO.readln();

    String name = IO.readln("Enter your name: ");

    IO.println("Welcome!");
    String input = IO.readln("Please state your name:");

    IO.println();
    IO.readln();

    IO.print("Enter email: ");
    int x = 5;
    String email = IO.readln();
  }
}
