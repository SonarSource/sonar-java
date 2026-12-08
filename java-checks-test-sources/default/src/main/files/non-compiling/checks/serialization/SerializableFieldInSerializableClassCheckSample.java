package checks.serialization;

import java.io.Serializable;
import java.util.Map;

class Address {
}
class Person implements Serializable {
  Address address;

  UnknownField unknownField;
}

class Person7 implements Serializable {
  private Map<String, String> ok;

  void foo() {
    ok = unknown();
  }
}

class Person777 implements Serializable {
  Address address;
  Address address1;

  @Inject
  public Person777(Address _address, Address _address1) {
    int i = 0;
    address = _address;
    address1 = _address1;
    i = 5;
  }

  @Inject
  public Person777(Address _address) {
    int i = 0;
    address = _address;
    i = 5;
  }
}

class JakartaPerson777 implements Serializable {
  Address address;
  Address address1;

  @jakarta.inject.Inject
  public JakartaPerson777(Address _address, Address _address1) {
    int i = 0;
    address = _address;
    address1 = _address1;
    i = 5;
  }

  @jakarta.inject.Inject
  public JakartaPerson777(Address _address) {
    int i = 0;
    address = _address;
    i = 5;
  }
}
