package checks;

class ArrayForVarArgCheckBar {}
class ArrayForVarArgCheckFoo extends ArrayForVarArgCheckBar {}
class ArrayForVarArgCheckSample {

  public void callTheThing(String s) {
    ArrayForVarArgCheckFoo foo = new ArrayForVarArgCheckFoo();

    doTheThing2(new ArrayForVarArgCheckFoo[] {foo, foo});

    unknown(new ArrayForVarArgCheckFoo[0]);
    doTheThing2(new Unknown[0]);
    takeUnknown(new Unknown[0]);
    takeUnknown(new ArrayForVarArgCheckFoo[0]);
  }

  public void doTheThing2 (ArrayForVarArgCheckBar... args) {
  }

  public void takeUnknown (Unknown... args) {
  }

}
