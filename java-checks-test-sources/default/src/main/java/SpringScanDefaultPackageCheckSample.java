import java.util.Map;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

class SpringScanDefaultPackageCheckSample {
  @Configuration
  @ComponentScan

  @SpringBootApplication

  @ServletComponentScan

  class SomeApp {}

  @ComponentScan("")

  @ComponentScan("org.company")
  @ComponentScan({
    "",

    "org.company",
    ""
  })
  @ComponentScan(value = "")

  @ComponentScan(value = {""})

  @ComponentScan(lazyInit = true, basePackages = "")

  @ComponentScan(basePackages = {""})
  @ComponentScan(basePackageClasses = {Map.class, java.util.Map.class})
  @ComponentScan(basePackageClasses = App.class)

  @ComponentScan(basePackageClasses = {
    App.class,

    Map.class,
    Controller.class,
  })

  @SpringBootApplication(scanBasePackages = "")
  class SomeApp2 {}
  @SpringBootApplication(scanBasePackageClasses = App.class)
  class SomeApp3 {}

  @ServletComponentScan("")
  class SomeApp4 {}
  @ServletComponentScan(value = "")
  class SomeApp5 {}
  @ServletComponentScan(basePackages = {""})
  class SomeApp6 {}
  @ServletComponentScan(basePackageClasses = App.class)
  class SomeApp7 {}

  public class App {

    public static final Class CLS = App.class;

    @ComponentScan()
    @ComponentScan(basePackageClasses = ChildClass.class)
    public static class ChildClass {
    }

  }

  class Controller {
  }
}
