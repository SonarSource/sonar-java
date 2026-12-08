package checks.tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class JUnitCompatibleAnnotationsCheckSample {

  @Test

  @RepeatedTest(2)

  void test() {

  }

  @RepeatedTest(4)
  void test2() {
  }

  @ParameterizedTest
  @Test
  @MethodSource("methodSource")
  void test3(int argument) {
  }

}
