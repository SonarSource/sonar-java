package checks;

import javax.annotation.Nullable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

public class ConfigurationBeanNamesCheckSample {

  class User {
  }

  @Configuration
  class Config1 {
    @Bean
    public User user() {
      return new User();
    }

    @Bean
    public User user(String name) {

      return new User();
    }
  }

  @Configuration
  class Config2 {
    @Bean
    public User user() {
      return new User();
    }

    @Bean
    public User userWithName(String name) {
      return new User();
    }
  }

  @Configuration
  class Config3 {
    @Bean
    public User user() {
      return new User();
    }
  }

  @Configuration
  class Config4 {
    @Bean
    public User user() {
      return new User();
    }

    @Nullable
    public User user(String name) {
      return new User();
    }
  }

  @Configuration
  class Config5 {
    @Bean
    public User user() {
      return new User();
    }

    @Bean
    public User userWithName(String name) {
      return new User();
    }

    @Bean
    public User user(String name, String password) {
      return new User();
    }

    @Bean
    public User user(String name, String password, boolean enabled) {
      return new User();
    }
  }

  @Configuration
  class Config6 {
  }

  @Configuration
  class Config7 {
    @Bean
    public User user1() {
      return new User();
    }

    @Bean
    public User user1(String name) {
      return new User();
    }

    @Bean
    public User user2() {
      return new User();
    }

    @Bean
    public User user2(String name) {
      return new User();
    }

  }

}
