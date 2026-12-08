package checks.spring;

import javax.annotation.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public class AutowiredOnConstructorWhenMultipleConstructorsCheckSample {

  public AutowiredOnConstructorWhenMultipleConstructorsCheckSample() {
  }

  public AutowiredOnConstructorWhenMultipleConstructorsCheckSample(int i) {
  }

  public AutowiredOnConstructorWhenMultipleConstructorsCheckSample(String s) {
  }

  @Component
  class SpringComponent {


    public SpringComponent() {
    }

    public SpringComponent(int i) {
    }

    public SpringComponent(String s) {
    }
  }

  @Component
  class CompliantSpringComponent {

    @Autowired
    public CompliantSpringComponent() {
    }

    public CompliantSpringComponent(int i) {
    }

    public CompliantSpringComponent(String s) {
    }
  }

  @Component
  class ComponentWithJavaxInjectConstructor {

    @javax.inject.Inject
    public ComponentWithJavaxInjectConstructor() {
    }

    public ComponentWithJavaxInjectConstructor(int i) {
    }
  }

  @Component
  class ComponentWithJakartaInjectConstructor {

    @jakarta.inject.Inject
    public ComponentWithJakartaInjectConstructor() {
    }

    public ComponentWithJakartaInjectConstructor(int i) {
    }
  }

  @Component
  class ComponentWithInjectField {


    @javax.inject.Inject
    private String dependency;

    public ComponentWithInjectField() {
    }

    public ComponentWithInjectField(int i) {
    }
  }

  @Component
  class ComponentWithOtherAnnotations {

    public ComponentWithOtherAnnotations() {
    }

    public ComponentWithOtherAnnotations(int i) {
    }

    @Deprecated
    public ComponentWithOtherAnnotations(String s) {
    }
  }

  @Component
  class ComponentWithOneConstructorWithAutowired {

    public ComponentWithOneConstructorWithAutowired() {
    }
  }

  @Nullable
  class ClassWithSomeOtherAnnotation {

    public ClassWithSomeOtherAnnotation() {
    }

    public ClassWithSomeOtherAnnotation(int i) {
    }

    public ClassWithSomeOtherAnnotation(String s) {
    }
  }

  @Nullable
  @Component
  class ClassWithTwoAnnotations {

    public ClassWithTwoAnnotations() {
    }

    public ClassWithTwoAnnotations(int i) {
    }

    public ClassWithTwoAnnotations(String s) {
    }
  }

}
