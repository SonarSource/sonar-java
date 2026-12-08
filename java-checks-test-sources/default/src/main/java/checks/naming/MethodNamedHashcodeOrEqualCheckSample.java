package checks.naming;

import javax.persistence.Version;

import org.eclipse.jdt.annotation.NonNull;

class AA {
  int hashcode() {
    return 0;
  }

  int hashcode(int a, int b) {
    return a + b;
  }

  void equal() {

  }

  int equal(Object obj) {
    return 0;
  }

  public boolean equals(Object obj) {
    return false;
  }

  void tostring() {

  }

  public String toString() {
    return "";
  }
}

class C implements I {
  public void hashcode() {
  }

  @Override
  public int foo() {
    return 0;
  }

  @Override
  public int equal() {
    return 0;
  }
}

class D implements I2 {
  public <T> int hashcode() {
    return 0;
  }

  @Override
  public String tostring() {
    return null;
  }
}

interface I {
  void hashcode();

  int foo();
  
  int equal();
}

interface I2 {
  @Version
  @NonNull
  <T> int hashcode();
  String tostring();
}
