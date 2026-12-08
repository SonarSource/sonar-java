package checks;

import java.util.Iterator;
import java.util.NoSuchElementException;

class IteratorNextExceptionCheckSampleA implements Iterator<String> {

  public String next() {
    unknownMethod();
    return throwsNoSuchElementException();
  }

  public String throwsNoSuchElementException() throws NoSuchElementException {
    throw new NoSuchElementException();
  }

  @Override
  public boolean hasNext() {
    return false;
  }
}

class IteratorNextExceptionCheckSampleB implements Iterator<String> {

  public String next() {
    if (!hasNext()){
      return null;
    }
    return "x";
  }
  @Override
  public boolean hasNext() {
    return false;
  }
}

class IteratorNextExceptionCheckSampleC implements Unknown {

  public String next() {
    if (!hasNext()){
      return null;
    }
    return "x";
  }
  @Override
  public boolean hasNext() {
    return false;
  }
}

class IteratorNextExceptionCheckSampleD implements Iterator<String> {

  public String next() {
    unknownMethod();
    return "something";
  }

  @Override
  public boolean hasNext() {
    return false;
  }
}

class IteratorNextExceptionCheckSampleD2 implements Iterator<String> {

  Iterator<Unknown> delegate;

  public String next() {
    delegate.next();
    return "something";
  }

  @Override
  public boolean hasNext() {
    return false;
  }
}

class IteratorNextExceptionCheckSampleE implements Iterator<String> {

  public String next() {
    throw new SomethingUnknown();
  }

  @Override
  public boolean hasNext() {
    return false;
  }
}

class IteratorNextExceptionCheckSampleF implements Iterator<String> {

  public String next() {
    foo();
  }

  private String foo() throws UnknownException {

  }

  @Override
  public boolean hasNext() {
    return false;
  }
}
