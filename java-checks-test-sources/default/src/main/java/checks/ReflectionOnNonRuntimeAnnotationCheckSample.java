package checks;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

import static java.lang.annotation.RetentionPolicy.SOURCE;

class ReflectionOnNonRuntimeAnnotationCheckSample {
  private Class<? extends Annotation> annotation;
  void foo(Method m, Class<?> c) {
    m.isAnnotationPresent(Override.class);

    c.isAnnotationPresent(Override.class);
    m.isAnnotationPresent(Deprecated.class);
    m.isAnnotationPresent(bar());
    m.isAnnotationPresent(this.annotation);
  }
  
  Class<? extends Annotation> bar() {
    return null;
  }

  @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  public @interface Expose1 {}
  @java.lang.annotation.Retention(RetentionPolicy.CLASS)
  @Target(ElementType.METHOD)
  public @interface Expose2 {}
  @java.lang.annotation.Retention(SOURCE)
  @Target(ElementType.METHOD)
  public @interface Expose3 {}
  @Target(ElementType.METHOD)
  public @interface Expose4 {}
  private void addMethod(Class<?> c) {
    boolean annotation = c.isAnnotationPresent(Expose1.class);
    boolean annotation2 = c.isAnnotationPresent(Expose2.class);
    boolean annotation3 = c.isAnnotationPresent(Expose3.class);
    boolean annotation4 = c.isAnnotationPresent(Expose4.class);
  }
}
