package checks;

class NonStaticClassInitializerCheckSample {
  static {
  }

  static class Inner {
    {
    }
  }

  {

    System.out.println();
  }

  public NonStaticClassInitializerCheckSample() {
    System.out.println();

    new Runnable() {

      {
        System.out.println();
      }

      @Override
      public void run() {
      }
    };
  }
}
