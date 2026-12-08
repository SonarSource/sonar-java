package checks.security;

import android.webkit.WebView;
import android.webkit.WebViewFactoryProvider;
import java.lang.reflect.InvocationTargetException;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;

// Tests for printStackTrace.
// Tests for @EnableWebSecurity are in files/non-compiling/checks/security/DebugFeatureEnabledCheckSample.java
public class DebugFeatureEnabledCheckSample {
  private void f(Throwable e, MyException e1) {
    e.printStackTrace();
    e.printStackTrace(System.out);
    e.getMessage();
    new java.lang.Throwable().printStackTrace();
    String s = e1.printStackTrace[0];
    printStackTrace();
  }

  private void androidWebView(WebViewFactoryProvider.Statics statics) {
    WebView.setWebContentsDebuggingEnabled(true);
    WebView.setWebContentsDebuggingEnabled(false);
    statics.setWebContentsDebuggingEnabled(true);
    statics.setWebContentsDebuggingEnabled(false);
  }

  void printStackTrace() {
  }

  void fun(MyException e) {
    e.printStackTrace();
  }

  void fun(CustomException e) {
    e.printStackTrace();
    DebugFeatureEnabledCheckSample.CustomException.printStackTrace();
  }

  void fun(InvocationTargetException ite) {
    ite.getTargetException().printStackTrace();
  }

  static class CustomException {
    void printStackTrace(Throwable e) {

    }

    static void printStackTrace() {
    }
  }

  static class MyException extends Throwable {
    public String[] printStackTrace;

    @Override
    public void printStackTrace() {
    }

    void fun() {
      MyException ex = new MyException();
      ex.printStackTrace();
    }
  }

  void foo(WebSecurity web, boolean cond){
    web.debug(true);
    web.debug(false);
    web.debug(cond);
  }

  public WebSecurityCustomizer debugCustomizer() {
    return (web) -> web.debug(true);
  }

  public WebSecurityCustomizer nonDebugCustomizer() {
    return (web) -> web.debug(false);
  }

}
