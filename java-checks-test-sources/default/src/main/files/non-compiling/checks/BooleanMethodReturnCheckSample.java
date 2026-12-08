package checks;

class BooleanMethodReturnCheckSampleA {
  @UnknownAnnotation
  public Boolean foo() {
    return null;
  }
}
