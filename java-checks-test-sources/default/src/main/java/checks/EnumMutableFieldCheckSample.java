package checks;

enum Continent {

  NORTH_AMERICA(23, 24709000),
  EUROPE(50, 39310000);

  public int countryCount;

  public static int countryCount2;
  private int landMass;
  public final com.google.common.collect.ImmutableList regions = null;
  private final java.util.Date date = null;
  
  Continent(int countryCount, int landMass) {
  }

  public void setLandMass1(int landMass) {

    this.landMass = landMass;
  }
  public void setLandMass2(int landMass) {
  }
  void setLandMass(int landMass) {

  }
  public void setLandMass() {
    //do something.
  }
  public int landMassCompute(int landMass) {
    //do something.
    return 0;
  }
}

enum Continent2 {
  NORTH_AMERICA (23, 24709000),
  EUROPE (50, 39310000);

  private int countryCount;
  private int landMass;
  public final java.util.List regions = null;

  Continent2(int countryCount, int landMass) {

  }
}

enum Continent3 {
  NORTH_AMERICA (23, 24709000),
  EUROPE (50, 39310000);

  public final int countryCount;
  private int landMass;
  public final String[] regions;
  public final java.util.Date date = null;
  public static final String[] regions2 = null;

  Continent3(int countryCount, int landMass) {
    this.countryCount = countryCount;
    this.landMass = landMass;
    this.regions = new String[] {"Grazelands", "Molag Amur", "Sheogorad", "West Gash"};
  }
}
