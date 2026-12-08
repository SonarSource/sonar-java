package checks;

import java.util.List;

class ArrayDesignatorAfterTypeCheckSample {

  public int getVector()[] { return new int[0]; }

  // fix@qf1 {{Move [] to the return type}}



  public List<String> getList()[] { return null; }

  // fix@qf2 {{Move [] to the return type}}



  public int[] getVectorCompliant() { return new int[0]; }

  public int[] getMatrix()[] { return new int[0][]; }

  public int[][] getMatrixCompliant() { return new int[0][]; }

  public int foo()[][][][] { return new int[0][][][]; }

  // fix@qf3 {{Move [][][][] to the return type}}



  public int
    bar()[] { return new int[0]; }

  public int
    qix()
    [] { return new int[0]; }

  public int[]
    goo() { return new int[0]; }

  interface B {
    int foo()[];
    int[] bar();
  }

}
