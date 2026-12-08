package checks;

import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.Stateful;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceUnit;
import javax.xml.ws.WebServiceRef;

@Stateless
class StatelessWithMutableFields {
  private int requestCount;

  private String lastClientId;
  private Object cachedResult = null;
  public int publicField;
  protected int protectedField;
}

@Stateless
class StatelessWithSafeFields {
  private static final int MAX_RETRIES = 3;
  private static int sharedCounter;
  private final String name = "service";

  @EJB
  private StatelessWithSafeFields ejbRef;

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
class StatefulWithMutableFields {
  private int requestCount;
  private String lastClientId;
}

@Singleton
class SingletonWithMutableFields {
  private int requestCount;
}

class PlainClassWithMutableFields {
  private int requestCount;
}
