package checks;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.commons.lang.math.JVMRandom;
import org.apache.commons.lang.math.RandomUtils;
import org.apache.commons.lang.RandomStringUtils;

// SONARJAVA-6440: no crypto import, no security-keyword identifiers in scope ->
// the security-context heuristic suppresses the issue.
class PseudoRandomCheckNoContextSample {

  void neutralMethod() {
    Random r = new Random();
    int v = r.nextInt();

    JVMRandom j = new JVMRandom();
    double d1 = j.nextDouble();

    double d2 = Math.random();
    int v2 = ThreadLocalRandom.current().nextInt();

    float f1 = RandomUtils.nextFloat();
    String s1 = RandomStringUtils.random(1);
  }

  int doWork(int input) {
    return input + 1;
  }
}
