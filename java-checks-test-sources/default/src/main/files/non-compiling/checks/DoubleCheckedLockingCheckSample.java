package checks;

class DoubleCheckedLockingCheckSample {

  private UnknownType unknownType;

  public UnknownType unknownType() {
   if (unknownType == null) {

     synchronized (Helper.class) {

       if (unknownType == null) {

         this.unknownType = new UnknownType();
       }
     }
   }
  }

  public UnknownType unknownTypeNegated() {
   if (!(unknownType != null)) {

     synchronized (Helper.class) {

       if (!(unknownType != null)) {

         this.unknownType = new UnknownType();
       }
     }
   }
  }

  class Helper  { }
}
