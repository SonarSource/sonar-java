import java.io.IO;

void main() {
  IO.println("");
  IO.print("");
  f();
  new A().f();
}

void f() {
  IO.println("");
  IO.print("");
}

class A {
  void f() {
    IO.println("");
    IO.print("");
  }
}
