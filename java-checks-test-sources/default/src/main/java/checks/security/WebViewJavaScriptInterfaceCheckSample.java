package checks.security;

import android.annotation.JavascriptInterface;
import android.webkit.WebView;
import java.util.function.Consumer;

public class WebViewJavaScriptInterfaceCheckSample {
  private WebView webViewProperty = new WebView();

  public static class JsObject {
    @JavascriptInterface
    @Override
    public String toString() {
      return "injectedObject";
    }
  }

  public static class NotAWebView {
    public void addJavascriptInterface(Object obj, String name) {
    }
  }

  public static class WebViewChild extends WebView {
    public WebViewChild() {
    }
  }

  public static class WebViewGrandChild extends WebViewChild {
    @Override
    public void addJavascriptInterface(Object obj, String name) {
    }
  }

  public void nonCompliantScenarios(WebView webViewParam) {
    webViewParam.addJavascriptInterface(new JsObject(), "injectedObject");

    new WebView().addJavascriptInterface(new JsObject(), "injectedObject");
    webViewProperty.addJavascriptInterface(new JsObject(), "injectedObject");
    WebView webViewLocal = new WebView();
    webViewLocal.addJavascriptInterface(new JsObject(), "injectedObject");
    final WebView finalWebViewLocal = new WebView();
    finalWebViewLocal.addJavascriptInterface(new JsObject(), "injectedObject");

    JsObject jsObjectLocal = new JsObject();
    webViewParam.addJavascriptInterface(jsObjectLocal, "injectedObject");
    final String finalInjectedName = "injectedObject";
    webViewParam.addJavascriptInterface(new JsObject(), finalInjectedName);
    webViewParam.addJavascriptInterface(jsObjectLocal, finalInjectedName);

    WebView webViewClosure = new WebView();
    String injectedNameClosure = "injectedObject";
    JsObject jsObjectLocalClosure = new JsObject();
    Runnable closure = () -> webViewClosure.addJavascriptInterface(jsObjectLocalClosure, injectedNameClosure);

    webViewParam.addJavascriptInterface(true ? new JsObject() : new JsObject(), "injectedObject");
    webViewParam.addJavascriptInterface(jsObjectLocal, finalInjectedName.toString());
    webViewParam.addJavascriptInterface(new JsObject(), finalInjectedName + "suffix");
    if (webViewParam != null) {
      webViewParam.addJavascriptInterface(new JsObject(), "injectedObject");
    }
    Runnable fieldClosure = () -> {
      webViewParam.addJavascriptInterface(new JsObject(), "injectedObject");
    };

    WebViewChild derivedFromWebView = new WebViewChild();
    derivedFromWebView.addJavascriptInterface(new JsObject(), "injectedObject");

    WebView derivedFromWebViewBaseType = new WebViewChild();
    derivedFromWebViewBaseType.addJavascriptInterface(new JsObject(), "injectedObject");

    WebViewGrandChild derivedFromWebViewGrandChild = new WebViewGrandChild();
    derivedFromWebViewGrandChild.addJavascriptInterface(new JsObject(), "injectedObject");
  }

  public void compliantScenarios(WebView webView, NotAWebView notAWebView) {
    new WebView();
    webView.hashCode();
    notAWebView.addJavascriptInterface(new JsObject(), "injectedObject");
    Consumer<NotAWebView> consumer = (NotAWebView view) -> {
      view.addJavascriptInterface(new JsObject(), "injectedObject");
    };
  }
}
