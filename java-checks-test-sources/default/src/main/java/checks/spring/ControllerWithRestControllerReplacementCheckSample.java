package checks.spring;

import javax.annotation.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

public class ControllerWithRestControllerReplacementCheckSample {

  @Controller

              // "@ResponseBody" annotations.}}
  // fix@qf2 {{Replace "@Controller" by "@RestController".}}

  class ClassOne {

    @ResponseBody

    // fix@qf1 {{Remove "@ResponseBody" annotations.}}

    public void m() {
    }
  }

  @Controller
  @ResponseBody
  class ClassTwo {

    public void m() {
    }
  }

  @Controller
  class ClassThree {

    @ResponseBody
    public void m() {
    }

    public void m2() {
    }
  }

  @Controller
  class ClassFour {

    public void m() {
    }
  }

  @Controller
  class ClassFive {

    @Nullable
    public void m() {
    }
  }

  @Service
  class ClassSix {

    @ResponseBody
    public void m() {
    }
  }

  @Controller

              // "@ResponseBody" annotations.}}
  // fix@qf4 {{Replace "@Controller" by "@RestController".}}

  class ClassSeven {

    @ResponseBody

    // fix@qf3 {{Remove "@ResponseBody" annotations.}}

    public void m() {
    }

    @ResponseBody

    // fix@qf3 {{Remove "@ResponseBody" annotations.}}

    public void m2() {
    }
  }

  @Controller
  class GetAndResponseBody {
    String foo = "hello";

    @ResponseBody
    @GetMapping
    public void m() {}

    public void n() {}
  }

  @Controller
  class MixedResponseBodyAndGet {
    @GetMapping
    public void m() {}
    @ResponseBody
    public void n() {}
  }

  @Controller
  class MixedResponseBodyAndPost {
    @PostMapping
    public void m() {}
    @PostMapping
    @ResponseBody
    public void n() {}
  }

  @Controller
  class MixedResponseBodyAndRequest {
    @RequestMapping
    public void m() {}
    @ResponseBody
    public void n() {}
  }

  @Controller
  class MixedResponseBodyAndPatch {
    @PatchMapping
    public void m() {}
    @ResponseBody
    public void n() {}
    @ResponseBody
    public void k() {}
  }

  @Controller
  class MixedResponseBodyAndDelete {
    @DeleteMapping
    public void m() {}
    @ResponseBody
    public void n() {}
  }

  @Controller
  class MixedResponseBodyAndPut {
    @PutMapping
    public void m() {}
    @ResponseBody
    public void n() {}
  }

}
