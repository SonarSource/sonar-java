package checks;

import io.micronaut.http.annotation.Get;
import io.micronaut.core.annotation.Introspected;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.annotation.Id;

class RecordInsteadOfClassCheckPackagePrefixSample {

  final class ClassWithSpringValueAnnotation {
    @Value("${record.sum}")
    private final int sum;

    ClassWithSpringValueAnnotation(int sum) { this.sum = sum; }
    int getSum() { return sum; }
  }

  @ConfigurationProperties("record")
  final class ClassWithConfigurationPropertiesAnnotation {
    private final int sum;

    ClassWithConfigurationPropertiesAnnotation(int sum) { this.sum = sum; }
    int getSum() { return sum; }
  }

  final class ClassWithSpringDataAnnotationField {
    @Id
    private final int sum;

    ClassWithSpringDataAnnotationField(int sum) { this.sum = sum; }
    int getSum() { return sum; }
  }

  @Introspected
  final class ClassWithMicronautCoreAnnotation {
    private final int sum;

    ClassWithMicronautCoreAnnotation(int sum) { this.sum = sum; }
    int getSum() { return sum; }
  }

  @Configuration
  final class ClassWithSpringConfigurationAnnotation {
    private final int sum;

    ClassWithSpringConfigurationAnnotation(int sum) { this.sum = sum; }
    int getSum() { return sum; }
  }

  final class ClassWithMicronautHttpGetter {
    private final int sum;

    ClassWithMicronautHttpGetter(int sum) { this.sum = sum; }

    @Get
    int getSum() { return sum; }
  }
}
