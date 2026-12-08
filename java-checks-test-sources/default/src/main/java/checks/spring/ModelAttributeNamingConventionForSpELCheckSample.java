package checks.spring;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import org.springframework.ui.Model;

class ModelAttributeNamingConventionForSpELCheckSample {

  private static final String MY_LEGAL_CONSTANT = "legalName";
  private static final String MY_ILLEGAL_CONSTANT = "a-b";

  public void foo(org.springframework.ui.Model model) {
    model.addAllAttributes(
      Map.of(" m", 42,
        " a", 22));

    model.addAllAttributes(Map.of(MY_ILLEGAL_CONSTANT, 42));

    model.addAttribute(File.separator, 42);
    model.addAttribute(MY_LEGAL_CONSTANT, 0);
    model.addAttribute(MY_ILLEGAL_CONSTANT, 0);

    model.addAllAttributes(Map.of("m", 42, "a", 22));
    model.addAllAttributes(getMap());

    model.addAllAttributes(Map.of("m", 42, " a", 22));

    model.addAllAttributes(Map.ofEntries(Map.entry("m", 42), Map.entry("a", 22)));
    model.addAllAttributes(getMap());

    model.addAllAttributes(Map.ofEntries(Map.entry(" m", 42), Map.entry(" a", 22)));

    model.addAttribute("", 5);
    model.addAttribute(" a", "");

                                  // followed by letters, digits, underscores, or dollar signs.}}
    model.addAttribute("a-b", "");
    model.addAttribute("1c", 42);

    model.addAttribute("a", 100);
    model.addAttribute("b", 42);
    model.addAttribute("_c", 7);
    model.addAttribute("$d", 8);

    model.addAllAttributes(new HashMap<>());
    model.addAllAttributes(Map.of());


  }

  public void modelAttribute(Model model, String name, Object value) {
    model.addAttribute(name, value);
  }

  private Map getMap() {
    return Map.of("one", "two");
  }

}
