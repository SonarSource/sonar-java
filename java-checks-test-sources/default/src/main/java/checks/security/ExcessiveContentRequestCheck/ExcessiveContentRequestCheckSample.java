package checks.security.ExcessiveContentRequestCheck;

import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

/**
 * 8 MB = 8388608 bytes
 */
public class ExcessiveContentRequestCheckSample {

  private static final int MAX_SIZE_COMPLIANT = 8_388_608;
  private static final int MAX_SIZE_NON_COMPLIANT = 8_388_609;
  private static final long MAX_SIZE_COMPLIANT_LONG = 8_388_608L;
  private static final long MAX_SIZE_NON_COMPLIANT_LONG = 8_388_609L;
  private static final String MAX_SIZE_COMPLIANT_STRING = "8388608";
  private static final String MAX_SIZE_NON_COMPLIANT_STRING = "8388609";

  void springCommonsMultipartResolver() {
    CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver();
    multipartResolver.setMaxUploadSize(8388609);

    multipartResolver.setMaxUploadSize(8388609l);
    multipartResolver.setMaxUploadSize(8388609L);
    multipartResolver.setMaxUploadSize(10);
    multipartResolver.setMaxUploadSize(8388608);
    multipartResolver.setMaxUploadSize(8388608l);
    multipartResolver.setMaxUploadSize(8388608L);
  }

  void springMultipartConfigFactory() {
    MultipartConfigFactory factory = new MultipartConfigFactory();

    // 2.0.2
    factory.setMaxFileSize(8388609);
    factory.setMaxFileSize(8388609l);
    factory.setMaxFileSize(8388609L);
    factory.setMaxFileSize(8388608);
    factory.setMaxFileSize(8388608l);
    factory.setMaxFileSize(8388608L);

    factory.setMaxFileSize("8388609");
    factory.setMaxFileSize("9MB");
    factory.setMaxFileSize("9Mb");
    factory.setMaxFileSize("9000KB");
    factory.setMaxFileSize("8193KB");

    factory.setMaxFileSize("8000KB");
    factory.setMaxFileSize("8001KB");
    factory.setMaxFileSize("8192KB");
    factory.setMaxFileSize("900KB");
    factory.setMaxFileSize("9KB");
    factory.setMaxFileSize("8388608");
    factory.setMaxFileSize("8MB");
    factory.setMaxFileSize("8Mb");

    factory.setMaxFileSize(MAX_SIZE_NON_COMPLIANT);
    factory.setMaxFileSize(MAX_SIZE_NON_COMPLIANT_STRING);
    factory.setMaxFileSize(MAX_SIZE_NON_COMPLIANT_LONG);
    factory.setMaxFileSize(MAX_SIZE_COMPLIANT);
    factory.setMaxFileSize(MAX_SIZE_COMPLIANT_STRING);
    factory.setMaxFileSize(MAX_SIZE_COMPLIANT_LONG);

    factory.setMaxFileSize("SomethingElse");

    factory.setMaxFileSize("80000KB123");

    factory.setMaxRequestSize(8388609);
    factory.setMaxRequestSize("8388609");
    factory.setMaxRequestSize(8388608);
    factory.setMaxRequestSize("8388608");

    String s = new String("9000KB");
  }

}
