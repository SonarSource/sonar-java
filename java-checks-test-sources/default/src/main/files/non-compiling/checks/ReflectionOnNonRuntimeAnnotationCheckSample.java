package checks;

import java.lang.reflect.Method;

class ReflectionOnNonRuntimeAnnotationCheckSample {
  void foo(Method m, Class<?> c) {
    m.isAnnotationPresent(UnknownAnnotation.class);
    c.isAnnotationPresent(UnknownAnnotation.class);
  }
}
