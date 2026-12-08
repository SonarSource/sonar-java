package checks;

interface InnerClassInInterfaceCheckSample {

  Result compute(Unknown unknown);

  Unknown.Result unknownQualified();

  class Result extends UnknownParent {}

  class UnknownSuperclass extends UnknownParent implements InnerClassInInterfaceCheckSample {

  }

  class UnknownSuperinterface implements UnknownInterface {}

}
