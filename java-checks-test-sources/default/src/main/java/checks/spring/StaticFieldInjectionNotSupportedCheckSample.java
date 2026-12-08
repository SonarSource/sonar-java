package checks.spring;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.inject.Inject;
import org.springframework.beans.factory.annotation.Value;

public class StaticFieldInjectionNotSupportedCheckSample {

  @Target({ElementType.FIELD})
  @interface AnAnnotation {

  }

  @Target({ElementType.FIELD})
  @Autowired
  @interface MyAutowired {}

  @Component
  public class StaticInjectComponent {

    @Inject
    StaticInjectComponent(String s){}

    @Autowired
    StaticInjectComponent(String s, String v){}

    @javax.inject.Inject

    private static Integer staticInject1;

    @Value("aValue")
    private static Integer staticValue;

    @Inject
    public static String staticInject2;

    @Autowired
    static String staticAutowired;

    @Autowired
    @Value("aValue")
    static String staticTwoAnnotation;

    @Value("aValue")
    @AnAnnotation
    static String unrelatedAnnotation;

    @MyAutowired // FN, for now we don't handle transitive annotations, it affects @Autowired and @Value
    static String staticMyAutowired;

    @Value("aValue")
    public String instanceValue;

    @Inject
    public String instanceInject;

    @Autowired
    public String instanceAutowired;

    @Inject

    static void staticInjectMethod(String s){}

    @Autowired
    static void staticAutowiredMethod(String s){}

    @Value("aValue")
    static void staticValueMethod(String s){}

    @Inject
    void instanceInjectMethod(String s){}

    @Autowired
    void instanceAutowiredMethod(String s){}

    @Value("aValue")
    void instanceValueMethod(String s){}

    static void staticValueParameter(@Value("aValue") String s){}

    static void staticAutowiredParameter(@Autowired String s){}

    void instanceValueParameter(@Value("aValue") String s){}
  }


}
