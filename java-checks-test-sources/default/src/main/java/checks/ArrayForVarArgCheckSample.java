package checks;

import java.io.IOException;

class ArrayForVarArgCheckSampleBar {}
class ArrayForVarArgCheckSampleFoo extends ArrayForVarArgCheckSampleBar {}
class ArrayForVarArgCheckSample {
  ArrayForVarArgCheckSampleFoo foo = new ArrayForVarArgCheckSampleFoo();

  ArrayForVarArgCheckSample(String ... params) { }
  <X> ArrayForVarArgCheckSample(int i, X ... xs) { }
  public void callTheThing(String s) throws IOException {
    doTrickyThing(new String[][]{new String[]{"hello", "world"}});
    doTrickyThing(new String[]{"hello", "world"});

    doTrickyThing(new ArrayForVarArgCheckSampleFoo[][]{new ArrayForVarArgCheckSampleFoo[]{foo, foo}});
    doTrickyThing(new ArrayForVarArgCheckSampleFoo[]{foo, foo});

    doTheThing(new String[] { "s1", "s2"});

    doTheThing(new String[12]);
    doTheThing(new String[0]);
    doTheThing(new String[] {});
    doTheThing("s1", "s2");
    doTheThing("s1");
    doTheThing2(new ArrayForVarArgCheckSampleFoo[] {foo, foo});
    doTheThing2(new ArrayForVarArgCheckSampleFoo[12]);
    doTheThing2(new ArrayForVarArgCheckSampleFoo[0]);
    doTheThing2(new ArrayForVarArgCheckSampleFoo(), new ArrayForVarArgCheckSampleBar());
    callTheThing("");
    new ArrayForVarArgCheckSample();
    new ArrayForVarArgCheckSample(new String[0]);
    new ArrayForVarArgCheckSample(new String[1 - 1]);
    new ArrayForVarArgCheckSample(new String[12]);
    new ArrayForVarArgCheckSample(new String[] { "s1", "s2"});

    java.util.List<String> items = java.util.Arrays.asList(new String[]{"hello", "world"});
    foo(new String[]{"hello", "world"});

    new ArrayForVarArgCheckSample(14, new String[]{"hello", "world"});

    arrayThenVarargs(new int[0]);
    arrayThenVarargs(new int[]{1,2,3});
    arrayThenVarargs(new int[]{1,2,3}, "s1", "s2");
    arrayThenVarargs(new int[]{1,2,3}, new String[]{"hello", "world"});
    arrayThenVarargs(new int[]{1,2,3}, new String[0]);

    java.nio.file.Files.write(java.nio.file.Paths.get("myPath"), new byte[0]);
    java.nio.file.Files.write(java.nio.file.Paths.get("myPath"), new byte[] {' ', 'A', 'B', 'C'});


    ambiguous(new String[] {});
    ambiguous(new String[0]);
    ambiguous(new String[12]);
    ambiguous(new String[] {"A", "B"});
  }

  public void doTrickyThing(String[]... args) {
  }
  public void doTrickyThing(ArrayForVarArgCheckSampleBar[]... args) {
  }
  public void doTheThing (String ... args) {
  }
  public void doTheThing2 (ArrayForVarArgCheckSampleBar... args) {
  }
  public void arrayThenVarargs (int[] array, String... args) {
  }

  public static <T> void foo(T... ts) {
    return;
  }

  public void ambiguous(Object...obj) {
    return;
  }
}

class Overload{
  Overload(int i) {
    this(i, new String[0]);
  }
  Overload(int i, String ... params) {
  }

  void useFun() {
    fun(12, new String[0]);
  }


  void fun(int i) {
    fun(i, new String[0]);
  }
  void fun(int i, String ... params) {
  }
}

class ParametrizedType<U> {
  public <T> ParametrizedType(U u, T ... t) { }

  static void foo(Object o) {
    new ParametrizedType<>(o, new String[] {"hello", "world"});
  }
}
