package checks;

import org.apache.commons.lang.math.JVMRandom;

import java.security.SecureRandom;
import java.util.Random;
import java.util.stream.IntStream;

public class ReuseRandomCheckSample {

  static Random staticField = new Random();
  static IntStream staticFieldChain = new Random().ints(100);
  Random field = new Random();
  IntStream fieldChain = new Random().ints(100);

  ReuseRandomCheckSample() {
    Random localVar = new Random();
    new Random();
  }

  void func(long seed, Random param) {
    Random localVar1 = new Random();

    Random localVar2 = new Random(seed);
    Object localVar3 = new Object();

    SecureRandom secureRandom = new SecureRandom();
    JVMRandom jvmRandom = new JVMRandom();

    staticField = new Random();
    field = new Random();
    this.field = new Random();
    field = new SecureRandom();

    field = localVar1 = new Random();
    field = (localVar1 = new Random());
    localVar1 = localVar2 = new Random();
    localVar1 = (localVar2 = new Random());
    Random localVar4 = field = new Random();
    Random localVar5 = localVar4 = new Random();
    new Random();

    param = new Random();

    func(12, new Random());
    func(12, localVar1 = new Random());
    int usedDirectly = new Random().nextInt();

    (new Random()).nextInt();
    (new SecureRandom()).nextInt();
  }

  public static void main(String[] args) {
    Random localVar = new Random();
  }

  public class B {
    /*not static*/ void main() {
      Random localVar = new Random();
    }
  }

}

class StaticFieldInitializerRandomInts {
  static IntStream randomInts = new Random().ints(100);
}

class InstanceFieldInitializerRandomInts {
  IntStream randomInts = new Random().ints(100);
}
