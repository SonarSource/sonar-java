package checks;

class RunFinalizersCheckSample {
  void foo(){
    Runtime.runFinalizersOnExit(true);

    System.runFinalizersOnExit(false);
  }
}
