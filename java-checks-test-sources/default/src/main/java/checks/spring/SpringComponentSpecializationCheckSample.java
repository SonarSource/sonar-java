package checks.spring;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.web.annotation.ControllerEndpoint;
import org.springframework.boot.actuate.endpoint.web.annotation.RestControllerEndpoint;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.ReactiveHealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

public class SpringComponentSpecializationCheckSample {

  // Service patterns

  @Component
  public class CustomerServiceImpl {
  }

  @Component
  public class OrderService {
  }

  @Component
  public class PaymentServiceFacade {
  }

  // Repository patterns

  @Component
  public class ProductRepository {
  }

  @Component
  public class UserRepositoryImpl {
  }

  @Component
  public class OrderDao {
  }

  @Component
  public class CustomerDao {
  }

  // RestController patterns - with request mapping methods

  @Component
  public class FooBarRestController {
    @GetMapping("/foo")
    public String foo() { return "foo"; }
  }

  @Component
  public class ApiRestController {
    @RequestMapping("/api")
    public String api() { return "api"; }
  }

  @Component
  public class UserRestControllerImpl {
    @PostMapping("/users")
    public void createUser() { }
  }

  // Controller patterns - with request mapping methods

  @Component
  public class HomeController {
    @GetMapping("/home")
    public String home() { return "home"; }
  }

  @Component
  public class LoginControllerImpl {
    @PostMapping("/login")
    public String login() { return "login"; }
  }



  @Component
  public class BatchController {
  }

  @Component
  public class DataProcessingController {
    public void process() { }
  }

  @Component
  public class SchedulerRestController {
    public void runTask() { }
  }



  @Component
  public class StartupController implements ApplicationRunner {
    @Override
    public void run(org.springframework.boot.ApplicationArguments args) { }
  }

  @Component
  public class InitController implements CommandLineRunner {
    @Override
    public void run(String... args) { }
  }


  @Component
  public class HealthCheckController implements HealthIndicator {
    @GetMapping("/health")
    public String healthStatus() { return "UP"; }

    @Override
    public org.springframework.boot.actuate.health.Health health() { return null; }
  }


  @Component
  public class ReactiveHealthCheckController implements ReactiveHealthIndicator {
    @GetMapping("/health/reactive")
    public String reactiveHealthStatus() { return "UP"; }

    @Override
    public reactor.core.publisher.Mono<org.springframework.boot.actuate.health.Health> health() { return null; }
  }


  @Component
  @Endpoint(id = "custom")
  public class CustomEndpointController {
    @GetMapping("/custom")
    public String custom() { return "custom"; }
  }


  @Component
  @RestControllerEndpoint(id = "restEndpoint")
  public class ActuatorRestController {
    @GetMapping("/actuator/rest")
    public String restEndpoint() { return "rest"; }
  }


  @Component
  @ControllerEndpoint(id = "controllerEndpoint")
  public class ActuatorController {
    @GetMapping("/actuator/controller")
    public String controllerEndpoint() { return "controller"; }
  }

  // Controllers with inherited request mapping methods

  public abstract class BaseRestController {
    @GetMapping("/status")
    public String status() { return "ok"; }
  }

  @Component
  public class StatusRestController extends BaseRestController {
  }

  public abstract class BaseController {
    @PostMapping("/submit")
    public String submit() { return "submitted"; }
  }

  @Component
  public class FormController extends BaseController {
  }



  public abstract class BaseProcessController {
    public void process() { }
  }

  @Component
  public class TaskController extends BaseProcessController {
  }



  @Component
  @Service
  public class RedundantServiceAnnotation {
  }

  @Component
  @Controller
  public class RedundantControllerAnnotation {
  }

  @Component
  @RestController
  public class RedundantRestControllerAnnotation {
  }

  @Component
  @Repository
  public class RedundantRepositoryAnnotation {
  }



  @Service
  public class CustomerServiceImplCorrect {
  }

  @Repository
  public class ProductRepositoryCorrect {
  }

  @RestController
  public class FooBarRestControllerCorrect {
  }

  @Controller
  public class HomeControllerCorrect {
  }

  // Generic component names

  @Component
  public class SomeOtherComponent {
  }

  @Component
  public class UtilityHelper {
  }

  @Component
  public class CacheManager {
  }

  @Component
  public class DataProcessor {
  }

  // No annotation

  public class PlainClass {
  }

  // Case variations

  @Component
  public class userservice {
  }

  @Component
  public class USERREPOSITORY {
  }

  @Component
  public class maincontroller {

  }

  @Component
  public class apirestcontroller {

  }

  // Interface patterns

  @Component
  public interface UserRepository {
  }

  @Component
  public interface PaymentService {
  }

  @Component
  public interface ProductDao {
  }



  @Repository
  public interface CategoryRepository {
  }

  @Service
  public interface NotificationService {
  }



  @Component
  public interface EventListener {
  }
}
