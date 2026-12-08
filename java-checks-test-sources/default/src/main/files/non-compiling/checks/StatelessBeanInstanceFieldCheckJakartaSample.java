package checks;

import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Stateful;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import jakarta.xml.ws.WebServiceRef;

@Stateless
class StatelessWithMutableFieldsJakarta {
  private int requestCount;

  private String lastClientId;
  private Object cachedResult = null;
  public int publicField;
  protected int protectedField;
}

@Stateless
class StatelessWithSafeFieldsJakarta {
  private static final int MAX_RETRIES = 3;
  private static int sharedCounter;
  private final String name = "service";

  @EJB
  private StatelessWithSafeFieldsJakarta ejbRef;

  @Inject
  private Object cdiBean;

  @PersistenceContext
  private EntityManager em;

  @PersistenceUnit
  private EntityManagerFactory emf;

  @Resource
  private javax.sql.DataSource dataSource;

  @WebServiceRef
  private Object wsRef;
}

@Stateful
class StatefulWithMutableFieldsJakarta {
  private int requestCount;
  private String lastClientId;
}

@Singleton
class SingletonWithMutableFieldsJakarta {
  private int requestCount;
}
