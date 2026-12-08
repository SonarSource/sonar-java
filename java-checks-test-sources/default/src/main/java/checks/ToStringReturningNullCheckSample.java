package checks;

class ToStringReturningNullCheckSample {
  public String toString() {
    return "";
  }
  public String toString(int x) {
    return null;
  }
  public String notToString() {
    return null;
  }
}

class ToStringReturningNullCheckSampleB {
  public String toString() {
    return null;
  }  
}

class ToStringReturningNullCheckSampleC {
  public String toString() {
    return (null);

  }
}

class ToStringReturningNullCheckSampleD {
  protected Object clone() {
    return null;

  }
}

class ToStringReturningNullCheckSampleE {
  public String toString() {
    java.util.List.of("foo").forEach(s -> {return;});
    return "bar";
  }
}

class QuickFixesA{
  public String toString() {
    return (null);

    // fix@qf1 {{Replace null with an empty string}}

  }
}
class QuickFixesB{
  public String toString() {
    return null;

    // fix@qf2 {{Replace null with an empty string}}

  }
}
class QuickFixesC{
  public String toString() {
    if(someCondition()) {
      return null;

      // fix@qf3 {{Replace null with an empty string}}

    }
    return "";
  }
  boolean someCondition() {return false;}
}
