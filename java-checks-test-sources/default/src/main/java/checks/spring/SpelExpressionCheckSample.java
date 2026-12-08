package checks.spring;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

public class SpelExpressionCheckSample {

  private static final String UNCLOSED = "${1 + 2 + 3";
  private static final String INVALID_SPEL = "#{1 * * 2}";
  private static final String INVALID_PROPERTY_PLACEHOLDER = "${foo.bar[}";
  private static final String VALID_PROPERTY_PLACEHOLDER = "${foo.bar}";


  @Value(UNCLOSED)

  private String complexArgument1;

  @Value(INVALID_SPEL)

  private String complexArgument2;

  @Value(INVALID_PROPERTY_PLACEHOLDER)

  private String complexArgument3;

  @Value(value = UNCLOSED)

  private String complexArgument4;

  @Value(value = INVALID_SPEL)

  private String complexArgument5;

  @Value(value = INVALID_PROPERTY_PLACEHOLDER)

  private String complexArgument6;

  @Value(value = "${1 + 2 + 3")

  private String complexArgument7;

  @Value(value = "#{1 * * 2}")

  private String complexArgument8;

  @Value(value = "${foo.bar[}")

  private String complexArgument9;

  @Value(value = "#{1 + 2 + 3}")
  private String complexArgument10;

  @Value(value = VALID_PROPERTY_PLACEHOLDER)
  private String complexArgument11;

  @Value("#{systemProperties['user.region'}")

  private String region1;

  @Value("#{systemProperties['user.region']}")
  private String region2;

  @Value("${user.region}")
  private String region3;

  @Value("${user.2region}")
  private String region4;

  @Value("${user.region:defaultRegion}")
  private String default1;

  @Value("${user.region::defaultRegion}")
  private String default2;

  @Value("${:user.region:defaultRegion}")
  private String default3;

  @Value("${user.region:defaultRegion:}")
  private String default4;

  @Value("${  user.region  : defaultRegion  }")
  private String default5;

  @Value("${user.region:#{null}}")
  private String default6;

  @Value("${user.region:#{  null  }}")
  private String default7;

  @Value("${user.region:#{  null + 3 }}")
  private String default8;

  @Value("${user.region:#{  null + * 3 }}")

  private String default9;

  @Value("${user.region:#{'D'+'E'}}")
  private String default10;

  @Value("${user.region:#{null}:#{null}:foo.bar}")
  private String default11;

  @Value("${user.region:#{null}:#{4**4}:foo.bar}")

  private String default12;

  @Value("${user.region:#{4**4}:#{null}:foo.bar}")

  private String default13;

  @Value("${user.2region:default-region}")
  private String default14;

  @Value("${:defaultRegion}")
  private String default15;

  @Value("${user.region:}")
  private String emptyDefaultValue;

  @Value("${foo.bar:0 0 * 8 b c}")
  private String defaultValueStringContents;

  @Value("${server.error.path:${error.path}}")
  private String nestedPropertyValue1;

  @Value("${server.error.path:${error.path}    }")
  private String checkTrimEMptyEnd;

  @Value("${server.error.path:${error.path:defaultErrorValue}}")
  private String nestedPropertyValue2;

  @Value("#{'${listOfValues}' split(',')}")

  private List<String> valuesListNc;

  @Value("#{'${listOfValues}'.split(',')}")
  private List<String> valuesListC;

  @Value("#{T(java.lang.Math).random() * 64h}")

  private Double randPercentNc;

  @Value("#{T(java.lang.Math).random() * 100.0}")
  private Double randPercentC;

  static class User {
    String status;
  }

  static class Customer {
    String firstname;
    String name;
  }

  interface Repo {

    @Query("select u from User u where u.age = ?#{[0]}")
    List<User> findUsersByAge1(int age);

    @Query("select u from User u where u.age = ?#{[0}")

    List<User> findUsersByAge2(int age);

    @Query("select u from User u where u.age = ?#{[0]")

    List<User> findUsersByAge3(int age);

    @Query("select u from User u where u.age = ?#{[0*]}")
    List<User> findUsersByAge4(int age);

    @Query("select u from User u where u.firstname = :#{#customer.firstname}")
    List<User> findUsersByCustomersFirstname1(@Param("customer") Customer customer);

    @Query("select u from User u where u.firstname = :#{#customer firstname}")
    List<User> findUsersByCustomersFirstname2(@Param("customer") Customer customer);

    @Query("select u from User u where u.name = :#{#customer.name} and u.firstname = :#{#customer.firstname}")
    List<User> findUsersByCustomersFullName1(@Param("customer") Customer customer);

    @Query("select u from User u where u.name = :#{#customer.name} and u.firstname = :#{#customer.firstname")
    List<User> findUsersByCustomersFullName2(@Param("customer") Customer customer);

    @Query("select u from User u where u.name = :#{#customer.name and u.firstname = :#{#customer.firstname}")
    List<User> findUsersByCustomersFullName3(@Param("customer") Customer customer);

    @Query("select u from User u where u.name = :#{#customer.name and u.firstname} = :#{#*customer.firstname}")
    List<User> findUsersByCustomersFullName4(@Param("customer") Customer customer);

    @Query("select u from User u where u.firstname = :#{#customer.firstname} and u.role=${admin}")
    List<User> findAdminUsersByFirstname1(@Param("customer") Customer customer);

    @Query("select u from User u where u.firstname = :#{#customer.firstname} and u.role=${admin")
    List<User> findAdminUsersByFirstname2(@Param("customer") Customer customer);
  }

  @Controller
  @RequestMapping("#{1+2+3}")
  public static class RequestController1 { }

  @Controller
  @RequestMapping("#{1+2+}")

  public static class RequestController2 { }

  @Value("foo")
  String noTemplate0;

  @Value("foo.bar")
  String noTemplate1;

  @Value("foo[10]")
  String noTemplate2;

  @Value("foo[10][20]")
  String noTemplate3;

  @Value("foo[10].bar")
  String noTemplate4;

  @Value("foo.bar[10][20].baz")
  String noTemplate5;

  @Value("{}")
  String delimiters0;

  @Value("{123")
  String delimiters1;

  @Value("123}")
  String delimiters2;

  @Value("$")
  String delimiters3;

  @Value("$ ")
  String delimiters4;

  @Value("#")
  String delimiters5;

  @Value("# ")
  String delimiters6;

  @Value("$123")
  String delimiters7;

  @Value("$foo")
  String delimiters8;

  @Value("${}")

  String delimiters9;

  @Value("${123")
  String delimiters10;

  @Value("$123}")
  String delimiters11;

  @Value("#{}")
  String delimiters12;

  @Value("#{123")
  String delimiters13;

  @Value("#123}")
  String delimiters14;

  @Value("#{123}}")
  String delimiters15;

  @Value("#{{123}")
  String delimiters16;

  @Value("#{12{}3}")
  String delimiters17;

  @Value("#{{12}3{}")
  String delimiters18;

  @Value("#{{12}3{4{5}6}")
  String delimiters19;

  @Value("{ }")
  String delimiters20;

  @Value("${ }")
  String delimiters21;

  @Value("#{ }")
  String delimiters22;

  @Value("${")

  String delimiters23;

  @Value("${ ")

  String delimiters24;

  @Value("#{ ")

  String delimiters25;

  @Value("#{ " + "")
  String delimiters25_2;

  @Value("$ {")
  String delimiters26;

  @Value("# {")
  String delimiters27;

  @Value("$}")
  String delimiters28;

  @Value("$ }")
  String delimiters29;

  @Value("# }")
  String delimiters30;

  @Value("${3foo}")
  String ncPlaceholder0;

  @Value("${foo bar}")
  String ncPlaceholder1;

  @Value("${foo .bar}")
  String ncPlaceholder2;

  @Value("${foo,bar}")
  String ncPlaceholder3;

  @Value("${foo..bar}")
  String ncPlaceholder4;

  @Value("${foo.}")
  String ncPlaceholder5;

  @Value("${.bar}")
  String ncPlaceholder6;

  @Value("${foo[10}")
  String ncPlaceholder7;

  @Value("${foo 10]}")
  String ncPlaceholder8;

  @Value("${foo[10 20]}")
  String ncPlaceholder9;

  @Value("${foo[10.bar]}")
  String ncPlaceholder10;

  @Value("${foo.bar[][20].baz}")
  String ncPlaceholder11;

  @Value("${foo[]}")
  String ncPlaceholder12;

  @Value("${[10]}")
  String ncPlaceholder13;

  @Value("${[[10]}")
  String ncPlaceholder14;

  @Value("${foo + bar}")
  String ncPlaceholder15;

  @Value("${foo}")
  String cPlaceholder0;

  @Value("${foo.bar}")
  String cPlaceholder1;

  @Value("${foo[10]}")
  String cPlaceholder2;

  @Value("${foo[10][20]}")
  String cPlaceholder3;

  @Value("${foo[10].bar}")
  String cPlaceholder4;

  @Value("${foo.bar[10][20].baz}")
  String cPlaceholder5;

  @Value("${foo-bar}")
  String cPlaceholder6;

  @Value("${foo[10].bar.bar-baz}")
  String cPlaceholder7;

  @Value("#{foo bar}")
  String spel0;

  @Value("#{foo .bar}")
  String spel1;

  @Value("#{foo,bar}")
  String spel2;

  @Value("#{foo}")
  String spel3;

  @Value("#{foo.bar}")
  String spel4;

  @Value("#{10 * (20 + foo)}")
  String spel5;

  @Value("#{foo[10].bar}")
  String spel6;

  @Value("#{foo.bar[10][20].baz}")
  String spel7;

  @Value("#(123))")
  String spel8;

  @Value("#())")
  String spel9;

  @Value("#{()})")
  String spel10;

  @Value("#{(42)})")
  String spel11;

  @Value("file:${foo/bar/config}")
  String sonarJava5079PropertyNameContainsSlash;

  @Value("${a:b:c}")
  private String sonarJava5079DefaultValueContainsColon1;

  @Value("${demo.soap.sp.client.ssl.keystore.path:" + MOCKED_SOAP_SP_CLIENT_SSL + "}")
  private String sonarJava5079DefaultValueContainsColon2;

  private static final String MOCKED_SOAP_SP_CLIENT_SSL = "classpath:mocked-soap-sp-client-ssl.jks";

  static class PropertyPlaceHolderInsideSpEL {
    // We want to parse correctly the expression below
    @Value("#{${placeholder}}")
    private Map<String, Integer> placeholderStage1;

    // However, the problem is that Spring evaluates the expression in two stages
    // 1. it parses the property placeholders and substitutes them
    // 2. it parses the SpEL expression and executes it

    // After evaluating the property placeholder, we have the following expression
    @Value("#{{key1: '1', key2: '2', key3: '3'}}")
    private Map<String, Integer> SpELStage1;

    // It is easy to validate that property placeholders are valid, but without the context we cannot validate the spring expression
    // A solution is to use clever values to replace the property placeholders for instance replace "${placeholder}" with  "#aVar"
    @Value("#{${placeholder}}")
    private Integer placeholderStage2;
    @Value("#{#aVar}")
    private Integer SpELStage2;

    // However, it is not possible to find a value that is valid in all the cases.
    // "#aVar" does not work in the case below.
    @Value("#{@${placeholder}}")
    private Integer placeholderStage3;
    // "@#aVar" is not a valid SpEL expression.
    @Value("#{@#aVar}")
    private Integer SpELStage3;

    @Value("#{@${placeholder}}")
    private Integer placeholderStage4;
    @Value("#{@aBean}")
    private Integer SpELStage4;

    @Value("#{${placeholder:10}}")
    private Integer placeholderStage5;
    @Value("#{10}")
    private Integer SpELStage5;


    @Value("#{@${placeholder:10}}")
    private Integer placeholderStage6;
    @Value("#{@10}")
    private Integer SpELStage6;
  }
}
