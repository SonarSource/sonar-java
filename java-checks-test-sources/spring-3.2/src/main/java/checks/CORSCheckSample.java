package checks;

import java.util.Arrays;
import java.util.List;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

public class CORSCheckSample {

  private void additional_Spring_5_3_methods() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("*"));
    configuration.setAllowedOrigins(List.of("*"));
    configuration.setAllowedOrigins(List.of("com.mycompany"));
    configuration.setAllowedOriginPatterns(List.of("*"));

    CorsRegistration registration = new CorsRegistration("");
    registration.allowedOrigins("*");
    registration.allowedOriginPatterns("*");
    registration.allowedOriginPatterns("com.mycompany/*"); // Complaint

    CorsRegistry registry = new CorsRegistry();
    registry.addMapping("*");
    registry.addMapping("com.mycompany");
    registry.addMapping("com.mycompany/*"); // Complaint
  }

  private void coverage() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("com.mycompany", "*", "com.yourcompany"));
    configuration.setAllowedOrigins(List.of("com.mycompany", "com.yourcompany"));
    configuration.setAllowedOrigins(List.of());
    configuration.setAllowedOrigins(getList());
    var list = List.of("com.mycompany", "*", "com.yourcompany");
    configuration.setAllowedOrigins(list);

    CorsRegistration registration = new CorsRegistration("");
    registration.allowedOrigins("com.mycompany", "*", "com.yourcompany");
    registration.allowedOrigins("com.mycompany", "com.yourcompany");
    registration.allowedOrigins();
  }

  private static List<String> getList() {
    return List.of("com.mycompany", "*", "com.yourcompany");
  }
}
