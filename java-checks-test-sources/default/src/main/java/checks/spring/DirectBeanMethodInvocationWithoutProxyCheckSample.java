package checks.spring;

import java.util.Random;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static java.lang.System.lineSeparator;

public class DirectBeanMethodInvocationWithoutProxyCheckSample {
  @Configuration(proxyBeanMethods = false)
  static class NonCompliantConfiguration {
    @Bean
    public SimpleBean simpleBean() {
      return new SimpleBean();
    }

    @Bean
    public CompositeBean compositeBean() {
      return new CompositeBean(simpleBean());

    }

    @Bean
    @Scope("Singleton")
    public SimpleBean anotherSimpleBean() {
      return new SimpleBean();
    }

    @Bean
    public CompositeBean anotherCompositeBean() {
      return new CompositeBean(anotherSimpleBean());

    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
    public SimpleBean yetAnotherSimpleBean() {
      return new SimpleBean();
    }

    @Bean
    public CompositeBean yetAnotherCompositeBean() {
      return new CompositeBean(yetAnotherSimpleBean());

    }
  }

  @Configuration(proxyBeanMethods = false)
  static class CompliantConfiguration {
    @Bean
    public SimpleBean simpleBean() {
      return new SimpleBean();
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public PrototypeBean prototypeBean() {
      return new PrototypeBean();
    }

    @Bean
    public CompositeBean compositeBean(SimpleBean simpleBean) {
      return new CompositeBean(simpleBean);
    }

    @Bean
    public CompositeBean compositeBeanWithPrototypeDependency() {
      return new CompositeBean(prototypeBean());
    }
    @Bean
    public NamedBean namedBean() {
      return new NamedBean(lineSeparator());
    }

    public NamedBean anotherNamedBean() {
      return new NamedBean(getAString());
    }
  }

  @Configuration(proxyBeanMethods = true)
  static class ProxyBeanMethodsEnabledExplicitly {
    @Bean
    public SimpleBean simpleBean() {
      return new SimpleBean();
    }

    @Bean
    public CompositeBean compositeBean() {
      return new CompositeBean(simpleBean());
    }
  }

  @Configuration(value = "nothingToSeeHere")
  static class ProxyBeanMethodsEnabledImplicitly {
    @Bean
    public SimpleBean simpleBean() {
      return new SimpleBean();
    }

    @Bean
    public CompositeBean compositeBean() {
      return new CompositeBean(simpleBean());
    }
  }

  @Configuration(proxyBeanMethods = false)
  static class InvokeNonBeanMethod {
    public SimpleBean simpleBean() {
      return new SimpleBean();
    }

    @Bean
    public CompositeBean compositeBean() {
      return new CompositeBean(simpleBean());
    }
  }


  static class SimpleBean {
    // ...
  }

  static class CompositeBean {
    public CompositeBean(SimpleBean simpleBean) {
      // ...
    }
  }
  static class PrototypeBean extends SimpleBean {
    // ...
  }

  static class NamedBean {
    private String name;

    public NamedBean(String name) {
      this.name = name;
    }
  }

  @Component
  abstract class AnnotatedClassWithoutAConfigurationAnnotation {
    @Bean
    public SimpleBean simpleBean() {
      return new SimpleBean();
    }

    @Bean
    public CompositeBean compositeBean() {
      return new CompositeBean(simpleBean());
    }
  }


  private static String getAString() {
    return (new Random(42)).nextBoolean() ? "Nothing" : "Something";
  }
}
