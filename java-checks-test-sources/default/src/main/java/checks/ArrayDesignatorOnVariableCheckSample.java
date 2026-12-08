package checks;

class ArrayDesignatorOnVariableCheckSample {
  int[] a,
        b,
        c[][][][][],

        d[],

        e,
        f

        [];

  interface B {
    int a[] = null;

    // fix@qf1 {{Move [] to the variable type}}


    int[] b = null;
  }

  class C {
    private void foo(
      int[] a,
      int b[]) {

      // fix@qf2 {{Move [] to the variable type}}



      for (String c[] : new String[0][]) {

        // fix@qf3 {{Move [] to the variable type}}


      }

      for (String d[] = new String[0];;) {

        // fix@qf4 {{Move [] to the variable type}}


        break;
      }

      for (String[] f : new String[0][]) {
      }

      {
        int g;
        int h[];

        // fix@qf5 {{Move [] to the variable type}}


        int i;
        bar();
        int l[], m;

        int[] n[][];

        // fix@qf6 {{Move [][] to the variable type}}


        int[] o[][][];

        // fix@qf7 {{Move [][][] to the variable type}}


      }
    }

    private int bar()[] {
      return new int[0];
    }

    private int lum(int... a) {
      return 0;
    }

  }
}
