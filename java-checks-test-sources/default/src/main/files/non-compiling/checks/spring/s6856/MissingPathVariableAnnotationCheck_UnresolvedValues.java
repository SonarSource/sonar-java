package checks.spring.s6856;

import com.unknown.Constants;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

class MissingPathVariableAnnotationCheck_UnresolvedValues {

  @GetMapping(Constants.PATH + "/{id}")
  void concatenatedPath(@PathVariable("id") String id) {
  }

  @GetMapping({Constants.PATH, "/{id}"})
  void mixedValues() {
  }

  @GetMapping(path = {"/{id}", Constants.PATH})
  void mixedPaths() {
  }

  @GetMapping("/{id}")
  void unresolvedValue(@PathVariable(Constants.NAME) String other) {
  }

  @GetMapping("/{id}")
  void unresolvedName(@PathVariable(name = Constants.NAME) String other) {
  }

  @GetMapping("/{id}") // Noncompliant {{Bind template variable "id" to a method parameter.}}
  void resolvedMapping() {
  }

  @RequestMapping(path = {Constants.PATH, "/prefix"})
  static class UnresolvedClassMapping {

    @GetMapping("/{id}")
    void mappingWithUnresolvedPrefix() {
    }
  }

  static class ModelController {

    @ModelAttribute("model")
    String addModelAttribute(@PathVariable(Constants.NAME) String other) {
      return other;
    }

    @GetMapping("/{id}")
    void mappingWithUnresolvedModelBinding() {
    }
  }

  static class InheritedModelController extends ModelController {

    @GetMapping("/{id}")
    void mappingWithInheritedModelBinding(@PathVariable String extra) { // Noncompliant {{Bind method parameter "extra" to a template variable.}}
    }
  }
}
