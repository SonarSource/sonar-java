package checks;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.commons.lang.math.JVMRandom;
import org.apache.commons.lang.math.RandomUtils;
import org.apache.commons.lang.RandomStringUtils;

import static org.apache.commons.lang.RandomStringUtils.random;

class PseudoRandomCheckSample {
  void fun() {
    int i = nextInt();

    // Non static class, report only constructor
    // java.util.Random
    Random random = new Random();

    byte[] bytes = new byte[20];
    random.nextBytes(bytes);

    // org.apache.commons.lang.math.JVMRandom
    JVMRandom jvmRandom = new JVMRandom();
    double rand3 = jvmRandom.nextDouble();

    // Static class, don't report constructor, only usage
    // java.lang.Math. Report only Math.random()
    double rand1 = Math.random();

    double abs = Math.abs(12);

    // java.util.concurrent.ThreadLocalRandom
    int rand2 = ThreadLocalRandom.current().nextInt();


    // org.apache.commons.lang.math.RandomUtils
    RandomUtils randomUtils = new RandomUtils();
    float rand4 = randomUtils.nextFloat();
    float rand5 = RandomUtils.nextFloat();

    // org.apache.commons.lang3.RandomUtils
    org.apache.commons.lang3.RandomUtils randomUtils2 = new org.apache.commons.lang3.RandomUtils();
    float rand6 = randomUtils2.nextFloat();
    float rand7 = org.apache.commons.lang3.RandomUtils.nextFloat();

    // org.apache.commons.lang.RandomStringUtils
    RandomStringUtils randomStringUtils = new RandomStringUtils();
    String rand8 = randomStringUtils.random(1);
    String rand9 = RandomStringUtils.random(1);
    rand9 = random(1);
    rand9 = RandomStringUtils.random(1, 0, 0, false, false, null);

    // Here we should raise an issue only on the `new Random`, not on the call to `random` itself
    rand9 = RandomStringUtils.random(1, 0, 0, false, false, null, new Random());

    // Here there should be no issue because `random` will use the supplied secure source of randomness
    rand9 = RandomStringUtils.random(1, 0, 0, false, false, null, new SecureRandom());

    // org.apache.commons.lang3.RandomStringUtils
    org.apache.commons.lang3.RandomStringUtils randomStringUtils2 = new org.apache.commons.lang3.RandomStringUtils();
    String rand10 = randomStringUtils.random(1);
    String rand11 = org.apache.commons.lang3.RandomStringUtils.random(1);
    rand11 = org.apache.commons.lang3.RandomStringUtils.random(1, 0, 0, false, false, null);

    // Here we should raise an issue only on the `new Random`, not on the call to `random` itself
    rand11 = org.apache.commons.lang3.RandomStringUtils.random(1, 0, 0, false, false, null, new Random());

    // Here there should be no issue because `random` will use the supplied secure source of randomness
    rand11 = org.apache.commons.lang3.RandomStringUtils.random(1, 0, 0, false, false, null, new SecureRandom());

    String rand12 = random(42).toLowerCase(Locale.ROOT);

  }

  static String randomStringUtilsInstances(int value) {
    return switch (value) {
      case 0 -> org.apache.commons.lang3.RandomStringUtils.secureStrong().next(42);
      case 42 -> org.apache.commons.lang3.RandomStringUtils.secure().next(42);
      default -> org.apache.commons.lang3.RandomStringUtils.insecure().next(42);

    };
  }

  int nextInt() {
    return 42;
  }
}
