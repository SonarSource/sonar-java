package checks.spring;

import javax.persistence.Entity;
import javax.persistence.Id;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

class PersistentEntityUsedAsRequestParameterCheckSample {
  @Entity
  public class Foo {
    private Long id;

    public void setId(Long id) {
      this.id = id;
    }

    @Id
    public Long getId() {
      return id;
    }
  }

  @Document
  public class Doc {
  }

  @org.springframework.data.elasticsearch.annotations.Document(indexName = "")
  public class ElasticsearchDoc {

  }

  public class Bar {
  }

  @Component
  public class Baz {
  }

  @jakarta.persistence.Entity
  public class JakartaFoo {
    private Long id;

    public void setId(Long id) {
      this.id = id;
    }

    @jakarta.persistence.Id
    public Long getId() {
      return id;
    }
  }

  @Controller
  class FooController {

    @Entity
    abstract class User implements UserDetails {
      String username;
      // ...
    }
    @GetMapping("/greet")
    public void greet(@org.springframework.security.core.annotation.AuthenticationPrincipal User user) {
      // do something with User
    }

    @RequestMapping(path = "/foo", method = RequestMethod.POST)
    public void foo1(Foo foo) {

    }

    @GetMapping
    public void foo2(Foo foo) {
    }

    @PostMapping
    public void foo3(Foo foo) {
    }

    @PostMapping
    public void foo31(@PathVariable("id") Foo foo) {
    }

    @RequestMapping
    public void foo32(
      @PathVariable Foo foo,
      Doc doc) {
    }

    @PostMapping
    public void foo33(@PathVariable final Foo foo) {
    }

    @PutMapping
    public void foo4(ElasticsearchDoc doc) {
    }

    @DeleteMapping
    public void foo5(Foo foo) {
    }

    @PatchMapping
    public void foo6(Doc Doc) {
    }

    @RequestMapping
    public void foo7(
      String x,
      Foo foo,
      Doc doc) {
    }

    @PostMapping
    public void jakartaFoo1(JakartaFoo jakartaFoo) {
    }

    @GetMapping
    public void jakartaFoo2(JakartaFoo jakartaFoo) {
    }

    @PostMapping
    public void jakartaFoo3(@PathVariable("id") final JakartaFoo jakartaFoo) {
    }

    @PostMapping
    public Foo ok1(String s) {
      Foo foo = new Foo();
      return foo; // it is ok to return
    }

    public void ok2(Foo foo) {
    }

    public void ok3(Doc doc) {
    }

    @PostMapping
    public void ok4(Bar bar, Baz baz) {
    }

    @DeleteMapping
    public void ok5(Bar bar) {
    }
  }

  @Entity
  class Wish {
    @Id
    private Long id;

    @JsonCreator
    public static Wish fromJsonNode() {
      return null;
    }

    public void setId(Long id) {
      this.id = id;
    }

    public Long getId() {
      return id;
    }
  }

  @Entity
  class WishConstruct {
    @Id
    private Long id;

    @JsonCreator
    public WishConstruct() {
    }

    public void setId(Long id) {
      this.id = id;
    }

    public Long getId() {
      return id;
    }
  }

  @Controller
  class WishListController {
    @PostMapping(path = "/saveForLater")
    public String saveForLater(Wish wish) {
      return "";
    }

    @PostMapping(path = "/saveForLater2")
    public String saveForLater2(WishConstruct wish) {
      return "";
    }
  }

  @interface PartnerCampaign {
  }

  @Controller
  class CustomAnnotationController {
    @GetMapping("/campaign")
    public void campaign(@PartnerCampaign Foo foo) {
    }
  }
}
