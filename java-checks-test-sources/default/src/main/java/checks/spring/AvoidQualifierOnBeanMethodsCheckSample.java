package checks.spring;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

public class AvoidQualifierOnBeanMethodsCheckSample {

  private static final String FOO = "foo";
  private static final String CAPITALIZED_FOO = "Foo";

  @Configuration
  class Configuration1 {
    @Bean
    @Qualifier("foo")

    // fix@qf1 {{Remove "@Qualifier"}}

    public String foo() {
      return "foo";
    }

    @Bean
    @Qualifier(value = "bar")
    public String bar() {
      return "bar";
    }

    @Bean
    public String foobar() {
      return "foobar";
    }
  }

  @Component
  class Component1 {
    @Bean("foo")
    @Qualifier(CAPITALIZED_FOO)
    public String foo() {
      return "foo";
    }

    @Bean(name = "bar")
    @Qualifier(value = "Bar")
    public String bar() {
      return "bar";
    }

    @Bean("foobar")
    public String foobar() {
      return "foobar";
    }
  }

  class Class1 {
    @Bean("foo")
    @Qualifier(FOO)
    public String foo() {
      return "foo";
    }

    @Bean(name = "bar")
    @Qualifier

    // fix@qf3 {{Remove "@Qualifier"}}

    public String bar() {
      return "bar";
    }

    @Bean("foobar")
    public String foobar() {
      return "foobar";
    }
  }

}
