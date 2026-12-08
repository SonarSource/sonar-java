package checks;

import lombok.val;

public class SillyEqualsCheckSample {

  public void method(Object object) {

    object.equals();
  }

  boolean foo(String x) {
    lombok.val y = "Hello World";
    return x.equals(y);
  }

}

class ExtendsUnknown extends Unknown {
  @Override
  public boolean equals(Object o) {
    if (super.equals(o)) {
      return false;
    }
    return o.toString().equals("abc");
  }

  public void unknownArg(Unknown unknown, Object object, Unknown[] unknownArray) {
    object.equals(unknown);
    unknown.equals(object);

    object.equals(unknownArray);
    unknownArray.equals(object);

    unknownArray.equals(unknown);
    unknown.equals(unknownArray);
  }
}
