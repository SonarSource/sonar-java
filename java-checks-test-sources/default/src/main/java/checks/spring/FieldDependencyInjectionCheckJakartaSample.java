package checks.spring;

import jakarta.inject.Inject;
import org.springframework.stereotype.Component;

@Component
public class FieldDependencyInjectionCheckJakartaSample {
  @Inject
  private String injected;

  @Inject
  public FieldDependencyInjectionCheckJakartaSample(String injected) {
  }

  @Inject
  public void setInjected(String injected) {
    this.injected = injected;
  }
}
