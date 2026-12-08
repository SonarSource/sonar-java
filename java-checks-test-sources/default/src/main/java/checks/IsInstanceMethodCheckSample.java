package checks;

public class IsInstanceMethodCheckSample {
  int noncompliant1(Object o) {
    if (String.class.isInstance(o)) {

      return 42;
    }
    return 0;
  }

  int noncompliant2(Number n) {
    if (String.class.isInstance("ABC".substring(0, 12))) {
      
    }    
    
    if ("ABC".substring(0, 12) instanceof String) {
      
    }
    
    if (String.class.isInstance(n)) {
      return 42;
    }
    return 0;
  }

  int compliant1(Object o) {
    if (o instanceof String) {
      return 42;
    }
    return 0;
  }

  boolean compliant3(Object o, String c) throws ClassNotFoundException
  {
    Utility.clazz.isInstance(o);
    (Utility.clazz).isInstance(o);
    (Utility.clazz).getClass().isInstance(o);
    
    
    int[].class.isInstance(o);
    int[][].class.isInstance(o);
    int[][][].class.isInstance(o);

    boolean b = o instanceof int[];

    if (o instanceof Utility) {
      return false;
    }
    
    checks.Utility.class.isInstance(0);
    
    return Class.forName(c).isInstance(o);
  }
  
  
}


class Utility {
  
   static Class clazz = String.class;
  
}
