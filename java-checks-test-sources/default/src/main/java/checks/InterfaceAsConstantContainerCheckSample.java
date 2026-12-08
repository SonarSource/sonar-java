package checks;

interface InterfaceAsConstantContainerCheckSample {
}

interface InterfaceAsConstantContainerCheckSampleA {

  int a = 0;

  int b = 0;

}

interface InterfaceAsConstantContainerCheckSampleB {
  void f();
}

interface InterfaceAsConstantContainerCheckSampleC {
  int a = 0;
  void f();
}

interface InterfaceAsConstantContainerCheckSampleD {
  void f();
  int a = 0;
}

interface InterfaceAsConstantContainerCheckSampleE {
  int f();
  void g();
}

interface InterfaceAsConstantContainerCheckSampleF {
  int f();

  interface InterfaceAsConstantContainerCheckSampleG {
    void f();
    int a = 0;
  }

  interface InterfaceAsConstantContainerCheckSampleH {
    int a = 0;
    ;
    int b = 0;
  }
}

interface InterfaceAsConstantContainerCheckSampleI {
  ;
}

interface InterfaceAsConstantContainerCheckSampleWithParent extends InterfaceAsConstantContainerCheckSampleB {
  // If the interface has a parent, you will be forced to implement methods, the interface represents more than a set of constants, it is therefore a legitimate use case.
  int a = 0;
}
