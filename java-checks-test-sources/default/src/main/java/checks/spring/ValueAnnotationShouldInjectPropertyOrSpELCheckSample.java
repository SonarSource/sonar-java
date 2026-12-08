package checks.spring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

class ValueAnnotationShouldInjectPropertyOrSpELCheckSample {
  private static final String COMPLIANT_CONSTANT = "${catalog.name}";
  private static final String NON_COMPLIANT_CONSTANT = "catalog.name";

  @Value("catalog.name")

  String catalogA;

  @Value("${catalog.name}")
  String catalogB;

  @Value(value = "catalog.name")

  String catalogWithNamedArgumentA;

  @Value(value = "${catalog.name}")
  String catalogWithNamedArgumentB;

  @Value(value = NON_COMPLIANT_CONSTANT)

  String catalogWithNamedArgumentC;

  @Value(value = COMPLIANT_CONSTANT)
  String catalogWithNamedArgumentD;


  @Value("book.topics[0]")
  String topicA;

  @Value("#{book.topics[0]}")
  String topicB;

  @Value("Hello, world!")
  String greetingA;


  String greetingB = "Hello, world!";

  @Value("")
  String empty;

  public void setValue(@Value("xxx") String x){
  }

  @Value("xxx")
  public void setValueA(String x){
  }

  @Value("${a")
  String a;

  @Value("#{a")
  String b;

  @Autowired
  String c;

  @Value("classpath:some.xml")
  String classpath;

  @Value("file:aPath")
  String file;

  @Value("url:anUrl")
  String url;

  @Value("invlalidPrefix:xxxx")
  String notAResource;
}

@Value("${myValue.ok}")
@interface MyValueOk {}
@Value("myValue.not.ok")
@interface MyValueNotOk {}
