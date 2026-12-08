package checks;

import java.nio.file.Path;
import java.nio.file.Paths;

class StaticMembersAccessCheckSampleA {
  public static int counter = 0;
  public int nonStaticCounter = 0;
  public StaticMembersAccessCheckSampleC c = new StaticMembersAccessCheckSampleC();
  public StaticMembersAccessCheckSampleD d = new StaticMembersAccessCheckSampleD();
  public class StaticMembersAccessCheckSampleC {
    public int counter = 0;
    public StaticMembersAccessCheckSampleD d = new StaticMembersAccessCheckSampleD();
  }
  public static class StaticMembersAccessCheckSampleD {
    public static int counter = 0;
    public static class StaticMembersAccessCheckSampleE {
      public static int counter = 0;
    }
  }
  public static int method() {
    return 0;
  }
  public StaticMembersAccessCheckSampleD d() {
    return d;
  }
}

class StaticMembersAccessCheckSampleB {
  private StaticMembersAccessCheckSampleA first = new StaticMembersAccessCheckSampleA();
  private StaticMembersAccessCheckSampleA second = new StaticMembersAccessCheckSampleA();
  private StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD third = new StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD();

  public StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD d() {
    return third;
  }

  public void noncompliant() {
    first.counter ++;

    // fix@qf1 {{Replace "first" by "StaticMembersAccessCheckSampleA"}}

    second.counter ++;
    second.method();

    // fix@qf2 {{Replace "second" by "StaticMembersAccessCheckSampleA"}}

    third.counter ++;
    first.d.counter++;
    first.c.d.counter++;

    // fix@qf3 {{Replace the expression by "StaticMembersAccessCheckSampleD"}}

    first.d().counter++;

    // fix@qf4 {{Replace the expression by "StaticMembersAccessCheckSampleD"}}

    d().counter++;


    (
      (StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD) d()
    ).counter++;
    // fix@qf5 {{Replace the expression by "StaticMembersAccessCheckSampleD"}}

    (d()).counter++;
    StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD[] darray = new StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD[1];
    darray[0].counter++;

    // fix@qf6 {{Replace the expression by "StaticMembersAccessCheckSampleD"}}

    Path path = Paths.get("abc");
    char separator = path.toFile().separatorChar;

    // fix@qf7 {{Replace the expression by "File"}}


  }

  public void compliant() {
    StaticMembersAccessCheckSampleA.counter ++;
    StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD.counter ++;
    StaticMembersAccessCheckSampleA.StaticMembersAccessCheckSampleD.StaticMembersAccessCheckSampleE.counter ++;
    first.nonStaticCounter ++;
    first.c.counter ++;
  }
}
abstract class StaticMembersAccessCheckSampleTest {

  void test(java.util.function.Supplier<?> s) {
    this.call(Object::new);
    this.call(() -> new Object());
    this.call(s);
  }

  static void call(java.util.Set<?> o) {}

  abstract void call(java.util.function.Supplier<?> supplier);
}
