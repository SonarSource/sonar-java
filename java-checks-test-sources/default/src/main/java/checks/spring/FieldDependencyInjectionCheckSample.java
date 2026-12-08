package checks.spring;

import io.micronaut.function.aws.MicronautRequestHandler;
import javax.annotation.Nullable;
import javax.inject.Inject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FieldDependencyInjectionCheckSample {
  @Autowired

  private String autowired;

  @Inject
  private String injected;

  @Autowired
  @Nullable
  private String injectedAndNullable;

  @Autowired
  public FieldDependencyInjectionCheckSample() {
  }

  @Inject
  public FieldDependencyInjectionCheckSample(String injected) {
  }

  @Autowired
  public void setAutowired(String autowired) {
    this.autowired = autowired;
  }

  @Inject
  public void setInjected(String injected) {
    this.injected = injected;
  }

  private String notInjected;

  @Nullable
  private String annotatedButNotInjected;

  private class Handler extends MicronautRequestHandler<Object, Object> {
    @Inject
    private String injected;

    public Handler() {
      // Required no-arg constructor for AWS
    }

    @Override
    public Object execute(Object input) {
      return null;
    }
  }
}
