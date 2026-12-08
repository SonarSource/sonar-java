package checks;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import javax.annotation.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

class OptionalAsParameterCheckSample {

  @GetMapping("/{id}")
  ResponseEntity<Foo> getFoo(@PathVariable Optional<Long> id, @RequestParam(value = "name") Optional<String> name, @RequestParam(value = "bar") Optional<Integer> bar) {
    return new ResponseEntity<>(new Foo(), HttpStatus.OK);
  }

  void foo(@Nullable OptionalAsParameterCheckSample a) {}

  void foo(Optional<OptionalAsParameterCheckSample> a) {}

  void bar(Optional o) {}


  void foo(com.google.common.base.Optional<OptionalAsParameterCheckSample> a) {}

  void bar(com.google.common.base.Optional o) {}


  void foo(OptionalInt i) {}

  void foo(OptionalLong l) {}

  void foo(OptionalDouble d) {}

}

class Child extends OptionalAsParameterCheckSample {
  @Override
  void foo(Optional<OptionalAsParameterCheckSample> a) {}

  void bar(Optional o) {}
}
