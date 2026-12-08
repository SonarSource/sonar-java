package checks;

import java.util.List;

import org.eclipse.draw2d.geometry.Vector;

class ReturnEmptyArrayNotNullCheckSample {

  public ReturnEmptyArrayNotNullCheckSample() {
    return null;
  }

  public int f11() {
    return null;
  }
}

class ReturnEmptyArrayNotNullCheckSampleB {
  @Unknown
  public int[] gul() {
    return null;
  }
}

class ReturnEmptyArrayNotNullCheckSampleC implements SomethingUnknown {
  @Override
  public List<String> process(Integer integer) throws Exception {
    return Collections.emptyList();
  }

  @Override
  public Integer[] process(Integer a) {
    return null;
  }

  public int[] f2() {
    return null;
  }

  public UnknownType[] f3() {
    return null;
  }

  public UnknownList<Object> f4() {
    return null;
  }
}

class ReturnEmptyArrayNotNullCheckSampleD implements ItemProcessor<Integer, List<String>> {
  @Override
  public List<String> process(Integer i) {
    return null;
  }

  public List<String> process2(Integer i) {
    return null;
  }
}

class ReturnUnknownVector {
  public Vector returnNull() {
    return null;
  }

  public unknown.origin.Vector returnNull2() {
    return null;
  }

  public java.util.Vector<Object> returnNull3() {
    return null;
  }

}
