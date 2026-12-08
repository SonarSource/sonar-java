package checks;

public class InterfaceOrSuperclassShadowingCheckSample {
  interface Closeable extends java.io.Closeable {}
}

interface MyCloseable extends java.io.Closeable {}
interface Closeable extends java.io.Closeable {}

class MyFile extends java.io.File {
  public MyFile(String pathname) { super(pathname); }
}

class File extends java.io.File {
  public File(String pathname) { super(pathname); }
}

abstract class MySerializable implements java.io.Serializable {}
abstract class Serializable implements java.io.Serializable {}


abstract class MyFlushable implements java.io.Flushable {}
abstract class Flushable extends MyFlushable {}

record Function<T, R> () implements java.util.function.Function {

  @Override public Object apply(Object t) { return null; }
}
