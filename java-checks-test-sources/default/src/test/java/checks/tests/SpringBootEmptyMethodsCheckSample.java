package checks.tests;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SpringBootSanityTest {

  @Test
  void contextLoads() {}


  @Test
  void unnecessarySecondEmptyMethod() {
  }
}

@SpringBootTest
class OtherSpringBootTest {

  @Test
  void unnecessaryThirdEmptyMethod() {
  }
}
