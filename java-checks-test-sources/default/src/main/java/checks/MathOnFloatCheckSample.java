package checks;

class MathOnFloatCheckSample {
  
  void myMethod() {
    float a = 16777216.0f;
    float b = 1.0f;
    float c = a + b;


    double d1 = a + b;
    double d2 = a - b;
    double d3 = a * b;
    double d4 = a / b;
    double d5 = a / b + b;

    
    double d6 = a + d1;
    
    int i = 16777216;
    int j = 1;
    int k = i + j;
    System.out.println("[Max time to retrieve connection:"+(a/1000f/1000f)+" ms.");
    System.out.println("[Max time to retrieve connection:"+a/1000f/1000f);
    float foo = 12 + a/1000f/1000f;
  }

}
