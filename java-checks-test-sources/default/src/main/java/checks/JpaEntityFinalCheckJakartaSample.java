package checks;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@Entity
final class JpaEntityFinalCheckJakartaFinalEntity {

  @Id
  private Long id;

  public Long getId() {
    return id;
  }
}

@MappedSuperclass
final class JpaEntityFinalCheckJakartaFinalMappedSuperclass {

  @Id
  private Long id;
}

@Entity
class JpaEntityFinalCheckJakartaEntityWithFinalMethod {
  @Id
  private Long id;

  public final Long getId() {

    return id;
  }

  public Long getIdCompliant() {
    return id;
  }

  private final Long getIdPrivate() {
    return id;
  }

  public static final Long getIdStatic() {
    return 0L;
  }
}

@MappedSuperclass
class JpaEntityFinalCheckJakartaMappedSuperclassWithFinalMethod {
  @Id
  private Long id;

  public final Long getId() {

    return id;
  }
}

interface JpaEntityFinalCheckJakartaEntityInterface {
  Long getId();
}

@Entity
final class JpaEntityFinalCheckJakartaFinalEntityWithInterface implements JpaEntityFinalCheckJakartaEntityInterface {
  @Id
  private Long id;

  @Override
  public Long getId() {
    return id;
  }
}

@Entity
class JpaEntityFinalCheckJakartaCompliantEntity {
  @Id
  private Long id;

  public Long getId() {
    return id;
  }
}

@MappedSuperclass
class JpaEntityFinalCheckJakartaCompliantMappedSuperclass {
  @Id
  private Long id;
}

class JpaEntityFinalCheckJakartaNotAnEntity {
}

final class JpaEntityFinalCheckJakartaFinalNotAnEntity {
}

class JpaEntityFinalCheckJakartaNotAnEntityWithFinalMethod {
  public final void doSomething() {
  }
}
