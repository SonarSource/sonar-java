package checks;

import javax.annotation.ManagedBean;
import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.MessageDriven;
import javax.ejb.Singleton;
import javax.ejb.Stateful;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.jws.WebService;
import javax.servlet.annotation.WebFilter;
import javax.servlet.annotation.WebServlet;
import lombok.Builder;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.codehaus.plexus.component.annotations.Configuration;
import org.codehaus.plexus.component.annotations.Requirement;
import org.springframework.beans.factory.annotation.Value;

class WithoutConstructor {

  private int field;

}

class WitConstructor {
  private int field;

  WitConstructor() {
    field = 0;
  }
}

class CreateObject {
  public int field;
  private static int field2;
  void foo() {
    Object o = new Object() {
      private int field;
    };
  }
}

enum Enum {

  A;
  private int field;

}

abstract class AbstractD {
  private int field;
}

class Initialized {
  private int field = 5;
}

class myEJB  {
  @EJB
  private Object foo; // injection via EJB
  @Resource
  private Object foo2; // injection via EJB
}

class MyService {}

class Inject1 {
  @Inject
  private MyService myService;
}
class Inject2 {

  @Inject
  private MyService myService;
  private MyService myService2;

}

class ABuilder {
  private int field;

  public ABuilder withField(int field) {
    this.field = field;
    return this;
  }
}

abstract class AbstractMojo {}

@Mojo(name = "myMojo")
class MyMojo extends AbstractMojo {
  @Parameter(property = "project", readonly = true, required = true)
  private Object project;
  private int field;
}

class MyMojo2 extends AbstractMojo { // Compilant, skip autowired fileds
  @Parameter(property = "project", readonly = true, required = true)
  private Object project;
  @org.apache.maven.plugins.annotations.Component( role = Object.class)
  private Object component;
}

interface MyComponent {}
@org.codehaus.plexus.component.annotations.Component( role = Object.class, hint = "hint-value" )
class MyComponentImplementation implements MyComponent {
  @Requirement
  private boolean InjectedComponent;
  private int field;
}

class MyComponentImplementation2 implements MyComponent {
  @Requirement
  private boolean InjectedComponent;
  @Configuration("test")
  private String config;
}

@ManagedBean
class MyManagedBean {
  private Object field;
}

@MessageDriven
class MyMessageDriven {
  private Object field;
}

@Singleton
class MySingleton {
  private Object field;
}

@Stateful
class MyStateful {
  private Object field;
}

@Stateless
class MyStateless {
  private Object field;
}

@WebService
class MyWebService {
  private Object field;
}

@WebFilter
class MyWebFilter {
  private Object field;
}

@WebServlet
class MyWebServlet {
  private Object field;
}

@Builder
class MyLombok {
  private int field;

  public int getField(){return field;}
}

class WithValueAnnotation {
  @Value("${app.field}")
  private int field;
}

class WithValueAnnotationDefault {
  @Value("${app.field:10}")
  private int field;
}
