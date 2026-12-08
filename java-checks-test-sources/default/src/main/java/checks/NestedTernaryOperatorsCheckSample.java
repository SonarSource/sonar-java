package checks;

class NestedTernaryOperatorsCheckSample {
  void foo(boolean b) {
    String res;
    res = b ? "yo" : "lo";
    res = (b ? b : !b) ? "yo" : "lo";

    res = b ? b ? "yo" : "lo" : "yolo";

    res = b ? "yo" : b ? "lo" : "yolo";

    res = b ? "yo" : "lo" + (b ? "ba" : "lo");


    NestedTernaryOperatorsCheckSample a = b ? new NestedTernaryOperatorsCheckSample() {
      @Override
      void foo(boolean arg0) {
        String res = b ? "yo" : "lo";
        res = b ? "yo" : b ? "lo" : "yolo";
      }
    } : new NestedTernaryOperatorsCheckSample();
  }
}
