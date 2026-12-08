package checks;

import jakarta.persistence.Basic;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.List;
import static jakarta.persistence.FetchType.EAGER;

public class JpaEagerFetchTypeCheckSample {
  private enum CustomFetchType {
    EAGER, LAZY
  }

  @Target(ElementType.FIELD)
  private @interface CustomAnnotation {
    FetchType value() default FetchType.LAZY;
    CustomFetchType fetch() default CustomFetchType.LAZY;

    FetchType foo() default FetchType.LAZY;
  }

  @Basic(fetch = FetchType.EAGER)

  private String foo;

  @javax.persistence.Basic(fetch = javax.persistence.FetchType.EAGER)
  private String foo2;

  @Basic(optional = true, fetch = FetchType.EAGER)
  private String baz;

  @Basic(fetch = EAGER)
  private String baz4;

  @OneToMany(fetch = FetchType.EAGER)
  private List<String> foos;

  @javax.persistence.OneToMany(fetch = javax.persistence.FetchType.EAGER)
  private List<String> foos2;

  @Basic(fetch = FetchType.LAZY)
  private String bar;

  @javax.persistence.Basic(fetch = javax.persistence.FetchType.LAZY)
  private String bar2;

  @OneToMany(fetch = FetchType.LAZY)
  private List<String> bars;

  @javax.persistence.OneToMany(fetch = javax.persistence.FetchType.LAZY)
  private List<String> bars2;

  @Basic
  private String baz2;

  @OneToOne
  private String baz3;

  @CustomAnnotation(fetch = CustomFetchType.EAGER)
  private String custom;

  @CustomAnnotation(EAGER)
  private String customNoAssignment;

  @CustomAnnotation(foo = FetchType.EAGER)
  private String customNoAssignment2;
}
