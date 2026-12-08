package checks.security;

import java.net.HttpCookie;
import java.util.Date;
import javax.servlet.http.Cookie;

class SecureCookieCheckSample {

  Cookie field4;
  HttpCookie field6;
  UnknownCookie field7;

  Cookie servletCookie() {
    field4 = new Cookie("name, value");
    return new Cookie("name", "value");
  }

  HttpCookie getHttpCookie() {
    field6 = new HttpCookie("name, value");
    unknown = new HttpCookie("name, value");
    return new HttpCookie("name", "value");
  }

}

class SecureCookieCheckSampleB extends Cookie {
  public SecureCookieCheckSampleB(String name, String value) {
    super(name, value);
  }

  Date codeCoverage(Cookie cookie) {
    UnknownClass c = new UnknownClass();
    c.setSecure(true);
    return new Date();
  }
}
