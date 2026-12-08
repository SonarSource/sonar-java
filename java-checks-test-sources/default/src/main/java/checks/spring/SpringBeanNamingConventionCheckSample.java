package checks.spring;


import org.springframework.beans.factory.annotation.Autowire;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

class SomeTestClass {
  void NO_camel_case() {}
}

@interface MyAnnotationWithValue {
  String value();
}

public class SpringBeanNamingConventionCheckSample {

  @Bean("my_bean")

  SomeTestClass myBean1() {
    return null;
  }

  @Bean(name = "MyBean")
  SomeTestClass myBean2() {
    return null;
  }

  @Bean(autowire = Autowire.NO, initMethod = "toString", name = "my_bean", destroyMethod = "toString")

  SomeTestClass myBean3() {
    return null;
  }

  @Bean(initMethod = "NO_camel_case", value = "my_bean")
  SomeTestClass myBean5() {
    return null;
  }

  @Bean("1bean")
  SomeTestClass myBean8() {
    return null;
  }

  public final static String MY_BEAN = "my_bean";
  @Bean(MY_BEAN)
  SomeTestClass myBean10() {
    return null;
  }

  @Bean(initMethod = "NO_camel_case")
  SomeTestClass myBean4() {
    return null;
  }

  @Bean(initMethod = "NO_camel_case", name = "myBean")
  SomeTestClass myBean6() {
    return null;
  }

  @Bean("a")
  SomeTestClass myBean7() {
    return null;
  }

  @Bean
  SomeTestClass myBean9() {
    return null;
  }

  public final static String MY_BEAN2 = "myBean";
  @Bean(MY_BEAN2)
  SomeTestClass myBean11() {
    return null;
  }
}

@Configuration("my_config")
class MyConfig1 {}

@Configuration(value = "my_Config")
class MyConfig3 {}

@Configuration("myConfig")
class MyConfig2 {}

@Configuration(value = "myConfig")
class MyConfig4 {}

@Controller("my_controller")
class MyController1 {}

@Controller("myController")
class MyController2 {}

@Component("my_component")
class MyComponent1 {}

@Component("myComponent")
class MyComponent2 {}

@Qualifier("my_qualifier")
class MyQualifier1 {}

@Qualifier("myQualifier")
class MyQualifier2 {}

@Component("my_component")
@Qualifier("my_qualifier")
class MyComponentAndQualifier1 {}

@Repository("my_repository")
class MyRepository1 {}

@Repository("myRepository")
class MyRepository2 {}

@Service("my_service")
class MyService1 {}

@Service("myService")
class MyService2 {}

@RestController("my_rest_controller")
class MyRestController1 {}

@RestController("myRestController")
class MyRestController2 {}

@MyAnnotationWithValue("my_value")
class MyValue1 {}
