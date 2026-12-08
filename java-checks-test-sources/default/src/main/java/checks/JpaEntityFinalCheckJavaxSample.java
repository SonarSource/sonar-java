package checks;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.MappedSuperclass;

@Entity
final class JpaEntityFinalCheckJavaxFinalEntity {

  @Id
  private Long id;

  public Long getId() {
    return id;
  }
}

@MappedSuperclass
final class JpaEntityFinalCheckJavaxFinalMappedSuperclass {

  @Id
  private Long id;
}

@Entity
class JpaEntityFinalCheckJavaxEntityWithFinalMethod {
  @Id
  private Long id;

  public final Long getId() {

    return id;
  }

  private final Long getIdPrivate() {
    return id;
  }

  public static final Long getIdStatic() {
    return 0L;
  }
}

interface JpaEntityFinalCheckJavaxEntityInterface {
  Long getId();
}

@Entity
final class JpaEntityFinalCheckJavaxFinalEntityWithInterface implements JpaEntityFinalCheckJavaxEntityInterface {
  @Id
  private Long id;

  @Override
  public Long getId() {
    return id;
  }
}

@Entity
class JpaEntityFinalCheckJavaxCompliantEntity {
  @Id
  private Long id;

  public Long getId() {
    return id;
  }
}
