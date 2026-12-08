package checks;

class OneDeclarationPerLineCheckSample {

  int i = 0, j[] = null, k[][] = new int[0][0];

  // fix@qf_indentation1 {{Declare on separated lines}}



  int one, two;


  int no; int spaceBefore;

  // fix@qf_indentation2 {{Declare on separated lines}}


  int arr1[] = null, arr2[] = null;

  // fix@qf_indentation3 {{Declare on separated lines}}


  public int three, four;

  // fix@qf_indentation4 {{Declare on separated lines}}


}
