package checks.security;

import com.samskivert.mustache.Mustache;

public class DisableAutoEscapingCheckSample {
  private String template = "{{foo}}";
  private Object context = new Object() {
    String foo = "<bar>";
  };

  /**
   * https://github.com/samskivert/jmustache
   */
  public void jMustache() {
    Mustache.compiler()
      .escapeHTML(false)

      .compile(template)
      .execute(context);

    Mustache.compiler()
      .withEscaper(Unknown.NONE)
      .compile(template)
      .execute(context);
  }
}
