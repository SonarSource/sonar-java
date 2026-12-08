package checks.security;

import com.samskivert.mustache.Escapers;
import com.samskivert.mustache.Mustache;
import java.util.Locale;

import static com.samskivert.mustache.Escapers.HTML;
import static com.samskivert.mustache.Escapers.NONE;
import static com.samskivert.mustache.Escapers.simple;
import static freemarker.template.Configuration.DISABLE_AUTO_ESCAPING_POLICY;
import static freemarker.template.Configuration.ENABLE_IF_DEFAULT_AUTO_ESCAPING_POLICY;
import static freemarker.template.Configuration.ENABLE_IF_SUPPORTED_AUTO_ESCAPING_POLICY;

public class DisableAutoEscapingCheckSample {
  private String template = "{{foo}}";
  private Object context = new Object() {
    String foo = "<bar>";
  };

  /**
   * https://github.com/samskivert/jmustache
   */
  public void jMustache(boolean arg) {
    Mustache.compiler()
      .escapeHTML(false)

      .compile(template)
      .execute(context);

    Mustache.compiler()
      .escapeHTML(true)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .escapeHTML(arg)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(Escapers.NONE)

      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(NONE)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(com.samskivert.mustache.Escapers.NONE)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(MyConstant.NONE)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(Escapers.HTML)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(HTML)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(com.samskivert.mustache.Escapers.HTML)
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(Escapers.simple())
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(simple())
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(com.samskivert.mustache.Escapers.simple())
      .compile(template)
      .execute(context);

    String[][] escapes = {{"[", "[["}, {"]", "]]"}};
    Mustache.compiler()
      .withEscaper(Escapers.simple(escapes))
                                              // is explicitly listing what he wants to escape or not.
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(new MyEscaper())
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(MyConstant.mySimple())
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(MyConstant.mySimple("a"))
      .compile(template)
      .execute(context);

    Mustache.compiler()
      .compile(template)
      .execute(context);
  }

  /**
   * https://freemarker.apache.org/
   */
  public void freemarker(freemarker.template.Configuration config) {
    config.setAutoEscapingPolicy(DISABLE_AUTO_ESCAPING_POLICY);

    config.setAutoEscapingPolicy(freemarker.template.Configuration.DISABLE_AUTO_ESCAPING_POLICY);
    config.setAutoEscapingPolicy(MyConstant.DISABLE_AUTO_ESCAPING_POLICY);
    config.setAutoEscapingPolicy(ENABLE_IF_SUPPORTED_AUTO_ESCAPING_POLICY);
    config.setAutoEscapingPolicy(ENABLE_IF_DEFAULT_AUTO_ESCAPING_POLICY);
    config.setAutoEscapingPolicy(42);
    config.setAutoEscapingPolicy(20);
    config.setLocale(Locale.ENGLISH);
  }

  static class MyConstant {
    static final Mustache.Escaper NONE = null;
    static final int DISABLE_AUTO_ESCAPING_POLICY = 20;

    static Mustache.Escaper mySimple() {
      return new MyEscaper();
    }

    static Mustache.Escaper mySimple(String s) {
      return new MyEscaper();
    }

  }

  static class MyEscaper implements Mustache.Escaper {

    @Override
    public String escape(String s) {
      return s;
    }
  }
}
