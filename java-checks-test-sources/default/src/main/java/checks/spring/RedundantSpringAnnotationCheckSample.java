package checks.spring;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

// === Stereotype redundancy ===

@Component
@Service
class ComponentWithService {
}

@Component
@Repository
class ComponentWithRepository {
}

@Component
@Controller
class ComponentWithController {
}

@Component
@Configuration
class ComponentWithConfiguration {
}

// === RestController composition ===

@Controller
@RestController
class ControllerWithRestController {
}

@ResponseBody
@RestController
class ResponseBodyWithRestController {
}

// === SpringBootApplication composition ===

@Configuration
@SpringBootApplication
class ConfigurationWithSpringBootApp {
}

@EnableAutoConfiguration
@SpringBootApplication
class EnableAutoConfigWithSpringBootApp {
}

@ComponentScan
@SpringBootApplication
class ComponentScanWithSpringBootApp {
}

@SpringBootConfiguration
@SpringBootApplication
class SpringBootConfigWithSpringBootApp {
}

// === Multiple redundant annotations on same class ===

@Configuration
@EnableAutoConfiguration
@ComponentScan
@SpringBootApplication
class AllRedundantWithSpringBootApp {
}

// === Spring Test redundancy ===

@ExtendWith(SpringExtension.class)
@SpringBootTest
class ExtendWithSpringExtAndSpringBootTest {
  @Test
  void test() {
  }
}

@ExtendWith(SpringExtension.class)
@WebMvcTest
class ExtendWithSpringExtAndWebMvcTest {
}

@ExtendWith(SpringExtension.class)
@DataJpaTest
class ExtendWithSpringExtAndDataJpaTest {
}

@ExtendWith(SpringExtension.class)
@WebFluxTest
class ExtendWithSpringExtAndWebFluxTest {
}

@Transactional
@DataJpaTest
class TransactionalWithDataJpaTest {
}

@ExtendWith(SpringExtension.class)
@Transactional
@DataJpaTest
class MultipleRedundantWithDataJpaTest {
}

// === Compliant cases ===

@Service
class ServiceAlone {
}

@Component
class ComponentAlone {
}

@RestController
class RestControllerAlone {
}

@SpringBootApplication
class SpringBootAppAlone {
}

@Controller
@ResponseBody
class ControllerWithResponseBody {
  @GetMapping("/foo")
  public String get() {
    return "foo";
  }
}

@SpringBootApplication
@ComponentScan(basePackages = "com.example.custom")
class SpringBootAppWithCustomComponentScan {
}

@SpringBootTest
class SpringBootTestAlone {
  @Test
  void test() {
  }
}

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@SpringBootTest
class ExtendWithMockitoAndSpringBootTest {
  @Test
  void test() {
  }
}

@SpringBootTest
@Transactional
class TransactionalWithSpringBootTest {
}

@DataJpaTest
class DataJpaTestAlone {
}

@ExtendWith({SpringExtension.class, org.mockito.junit.jupiter.MockitoExtension.class})
@SpringBootTest
class MixedExtensionsWithSpringBootTest {
}

// === Compliant: @Transactional with custom attributes + @DataJpaTest ===

@Transactional(readOnly = true)
@DataJpaTest
class TransactionalReadOnlyWithDataJpaTest {
}

@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DataJpaTest
class TransactionalNotSupportedWithDataJpaTest {
}

// === Compliant: @ComponentScan with filters/other attributes + @SpringBootApplication ===

@ComponentScan(excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.example.excluded"))
@SpringBootApplication
class ComponentScanWithExcludeFiltersAndSpringBootApp {
}

@ComponentScan(lazyInit = true)
@SpringBootApplication
class ComponentScanWithLazyInitAndSpringBootApp {
}

@ComponentScan(useDefaultFilters = false)
@SpringBootApplication
class ComponentScanWithUseDefaultFiltersAndSpringBootApp {
}

// === Compliant: @Component with explicit attributes (bean name) ===

@Component("orders")
@Service
class ComponentWithBeanNameAndService {
}

// === Compliant: @Controller with explicit attributes (bean name) + @RestController ===

@Controller("myCustomBeanName")
@RestController
class ControllerWithBeanNameAndRestController {
}

// === Compliant: @Configuration with explicit attributes + @SpringBootApplication ===

@Configuration(proxyBeanMethods = false)
@SpringBootApplication
class ConfigurationWithProxyBeanMethodsAndSpringBootApp {
}

// === Compliant: @EnableAutoConfiguration with explicit attributes + @SpringBootApplication ===

@EnableAutoConfiguration(exclude = Configuration.class)
@SpringBootApplication
class EnableAutoConfigWithExcludeAndSpringBootApp {
}

// === Compliant: Repeatable @ExtendWith — only SpringExtension instance reported, not MockitoExtension ===

@ExtendWith(SpringExtension.class)
@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@SpringBootTest
class RepeatableExtendWithSpringBootTest {
}

// === Compliant: Repeatable @ComponentScan with custom attributes — neither reported ===

@ComponentScan("com.example.pkg1")
@ComponentScan("com.example.pkg2")
@SpringBootApplication
class RepeatableComponentScanWithSpringBootApp {
}

// === @ExtendWith with single-element array syntax ===

@ExtendWith({SpringExtension.class})
@SpringBootTest
class ExtendWithArraySingleSpringExtension {
}

@ExtendWith({SpringExtension.class})
@WebMvcTest
class ExtendWithArraySingleSpringExtensionWebMvc {
}

// === Compliant: @ExtendWith with explicit value= attribute (named parameter) ===

@ExtendWith(value = SpringExtension.class)
@SpringBootTest
class ExtendWithNamedValueSpringExtension {
}

// === Compliant: @ExtendWith with single-element array containing non-SpringExtension ===

@ExtendWith({org.mockito.junit.jupiter.MockitoExtension.class})
@SpringBootTest
class ExtendWithArraySingleMockitoExtension {
}

// === Records with redundant annotations ===

@Component
@Service
record OrderServiceRecord(String name) {
}
