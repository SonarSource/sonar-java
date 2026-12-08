package checks.spring;

import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.PrototypeBean1;
import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.PrototypeBean2;
import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.PrototypeBean3;
import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.PrototypeBean4;
import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.PrototypeBean5;
import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.RequestBean1;
import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.RequestBean2;
import checks.spring.NonSingletonAutowiredInSingletonCheckSampleNonSingletonBeansDefinition.SessionBean1;
import javax.inject.Inject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;

import static org.springframework.context.annotation.ScopedProxyMode.TARGET_CLASS;

public class NonSingletonAutowiredInSingletonCheckSample {

  private static final String SINGLETON_SCOPE = "singleton";

  public class SingletonBean {
    @Autowired
    private RequestBean1 requestBean1;
    @Autowired
    private PrototypeBean1 prototypeBean1;
    @Autowired
    private PrototypeBean2 prototypeBean2;
    @Autowired
    private PrototypeBean3 prototypeBean3;
    @Autowired
    private PrototypeBean4 prototypeBean4;

    @Autowired
    public SingletonBean(RequestBean1 requestBean1) {
    }

    @Autowired
    public SingletonBean(PrototypeBean2 prototypeBean2) {
    }

    @Autowired
    public SingletonBean(RequestBean1 requestBean1,
      PrototypeBean1 prototypeBean1,
      PrototypeBean2 prototypeBean2,
      PrototypeBean3 prototypeBean3) {
    }

    @Autowired
    public void setRequestBean1(RequestBean1 requestBean1) {
      this.requestBean1 = requestBean1;
    }

    public void setPrototypeBean1(@Autowired PrototypeBean1 prototypeBean1) {

      this.prototypeBean1 = prototypeBean1;
    }

    @Autowired
    private void setPrototypeBean2(@Autowired PrototypeBean2 prototypeBean2) {
      this.prototypeBean2 = prototypeBean2;
    }

    public void method(@Autowired RequestBean1 requestBean1) {
      // ...
    }
  }

  @Scope(value = "singleton")
  public class SingletonBean2 {
    @Autowired
    private SingletonBean singletonBean;
    @Autowired
    private RequestBean1 requestBean1;
    @Autowired
    private PrototypeBean1 prototypeBean1;

    @Autowired
    private SingletonBean2(@Autowired SingletonBean singletonBean) {
      this.singletonBean = singletonBean;
    }

    @Autowired
    public SingletonBean2(RequestBean1 requestBean1) {
      this.requestBean1 = requestBean1;
    }
  }

  @Scope(scopeName = "singleton")
  public class SingletonBean3 {
    @Autowired
    private SingletonBean singletonBean;
    @Autowired
    private RequestBean1 requestBean1;
    @Autowired
    private PrototypeBean1 prototypeBean1;

    @Autowired
    public SingletonBean3(@Autowired RequestBean1 requestBean1) {
    }
  }

  @Scope(proxyMode = TARGET_CLASS)
  public class SingletonBean4 {
    @Autowired
    private SingletonBean singletonBean;
    @Autowired
    private RequestBean1 requestBean1;
    @Autowired
    private PrototypeBean1 prototypeBean1;
  }

  @Scope(value = SINGLETON_SCOPE, scopeName = "singleton")
  public class SingletonBean5 {
    @Autowired
    private SingletonBean singletonBean;
    @Autowired
    private RequestBean1 requestBean1;
    @Autowired
    private PrototypeBean1 prototypeBean1;
  }

  @Scope("singleton")
  public class SingletonBean6 {
    @Inject
    private SingletonBean5 singletonBean5;
    @Inject
    private RequestBean1 requestBean1;
    private PrototypeBean1 prototypeBean1;
    private PrototypeBean2 prototypeBean2;

    public SingletonBean6(PrototypeBean1 prototypeBean1) {
      this.prototypeBean1 = prototypeBean1;
    }

    @Inject
    public SingletonBean6(PrototypeBean1 prototypeBean1,
      PrototypeBean2 prototypeBean2) {
      this.prototypeBean1 = prototypeBean1;
      this.prototypeBean2 = prototypeBean2;
    }

    @Inject
    public void setPrototypeBean2(PrototypeBean2 prototypeBean2) {
      this.prototypeBean2 = prototypeBean2;
    }
  }

  public class SingletonBean7 {
    @jakarta.inject.Inject
    private SingletonBean5 singletonBean5;
    @jakarta.inject.Inject
    private RequestBean1 requestBean1;
    private PrototypeBean1 prototypeBean1;
    private PrototypeBean2 prototypeBean2;

    public SingletonBean7(PrototypeBean1 prototypeBean1) {
      this.prototypeBean1 = prototypeBean1;
    }

    @jakarta.inject.Inject
    public SingletonBean7(PrototypeBean1 prototypeBean1,
      PrototypeBean2 prototypeBean2) {
      this.prototypeBean1 = prototypeBean1;
      this.prototypeBean2 = prototypeBean2;
    }

    @jakarta.inject.Inject
    public void setPrototypeBean2(PrototypeBean2 prototypeBean2) {
      this.prototypeBean2 = prototypeBean2;
    }
  }

  @Scope(value = "custom", scopeName = "custom", proxyMode = TARGET_CLASS)
  public class CustomBean {
    @Autowired
    private SingletonBean singletonBean;
    @Autowired
    private SingletonBean5 singletonBean5;
    @Autowired
    public PrototypeBean1 prototypeBean1;
  }

  public class SingletonBean11 {
    @Autowired
    private CustomBean customBean;

    @Autowired
    public SingletonBean11(CustomBean customBean) {
      this.customBean = customBean;
    }

    @Autowired
    public void setCustomBean(CustomBean customBean) {
      this.customBean = customBean;
    }

    @Autowired
    public void method(CustomBean customBean) {
      // ...
    }

    public void method2(@Autowired CustomBean customBean) {
      // ...
    }
  }

  public class SingletonBeanWithRequestAndSessionBeans {
    @Autowired
    private RequestBean2 requestBean2;


    @Autowired
    private SessionBean1 sessionBean1;

    @Autowired
    public void setRequestBean2(RequestBean2 requestBean2) {

      this.requestBean2 = requestBean2;
    }

    public SingletonBeanWithRequestAndSessionBeans(RequestBean2 requestBean2) {
      this.requestBean2 = requestBean2;
    }
  }

  @Autowired
  public @interface customAutowired {
  }
}
