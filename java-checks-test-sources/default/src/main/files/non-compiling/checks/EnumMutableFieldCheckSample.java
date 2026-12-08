public enum Continent {

  NORTH_AMERICA(23, 24709000),
  EUROPE(50, 39310000);

  public int countryCount;

  public static int countryCount2;
  private int landMass;
  public final com.google.common.collect.ImmutableList regions;
  private final java.util.Date date;

  Continent(int countryCount, int landMass) {
  }

  public void setLandMass(int landMass) {

    this.landMass = landMass;
  }
  public void setLandMass(int landMass) {
  }
  void setLandMass(int landMass) {

  }
  public void setLandMass() {
    //do something.
  }
  public int landMassCompute(int landMass) {
    //do something.
  }
}
public enum Continent2 {
  NORTH_AMERICA (23, 24709000),
  EUROPE (50, 39310000);

  private int countryCount;
  private int landMass;
  public final java.util.List regions;

  Continent2(int countryCount, int landMass) {

  }
  public abstract void setLandMass(int landMass);

  public abstract void getLandMass(int landMass);
}

public enum Continent3 {
  NORTH_AMERICA (23, 24709000),
  EUROPE (50, 39310000);

  public final int countryCount;
  private int landMass;
  public final String[] regions;
  public final java.util.Date date;
  public static final String[] regions2;

  Continent3(int countryCount, int landMass) {
    this.countryCount = countryCount;
    this.landMass = landMass;
    this.regions = new String[] {"Grazelands", "Molag Amur", "Sheogorad", "West Gash"};
  }
}
