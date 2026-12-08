package checks.tests;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.testng.annotations.DataProvider;

class TestNGDataProviderReturnTypeCheckSample {

  @DataProvider
  public Object[][] validTwoDimensionalArray() {
    return new Object[][] {{"a", 1}, {"b", 2}};
  }

  @DataProvider
  public Iterator<Object[]> validIterator() {
    return Arrays.asList(new Object[] {"a"}, new Object[] {"b"}).iterator();
  }

  @DataProvider
  public Object[] validOneDimensionalArray() {
    return new Object[] {new Object[] {"a"}, new Object[] {"b"}};
  }

  @DataProvider
  public List<String> returnsList() {

    return Arrays.asList("a", "b");
  }

  @DataProvider
  public Stream<String> returnsStream() {

    return Stream.of("a", "b");
  }

  @DataProvider
  public String[] returnsStringArray() {
    return new String[] {"a", "b"};
  }

  @DataProvider
  public int[][] returnsIntArray2D() {

    return new int[][] {{1, 2}, {3, 4}};
  }

  @DataProvider
  public String[][] returnsStringArray2D() {
    return new String[][] {{"a"}, {"b"}};
  }

  @DataProvider
  public Iterator<String> returnsIteratorOfString() {
    return Arrays.asList("a", "b").iterator();
  }

  @DataProvider
  public Iterator<Object> returnsIteratorOfObject() {
    return Arrays.<Object>asList("a", "b").iterator();
  }

  @DataProvider
  public Object returnsObject() {

    return new Object();
  }

  @DataProvider
  public void returnsVoid() {

  }

  @DataProvider
  public Collection<Object[]> returnsCollection() {

    return Arrays.<Object[]>asList(new Object[] {"a"});
  }

  @DataProvider
  public List<Object[]> returnsListOfObjectArray() {

    return Arrays.<Object[]>asList(new Object[] {"a"});
  }

  public List<String> notAnnotated() {
    return Arrays.asList("a", "b");
  }

  public String[] notAnnotatedArray() {
    return new String[] {"a", "b"};
  }

  @DataProvider
  @SuppressWarnings("rawtypes")
  public Iterator returnsRawIterator() {
    return Arrays.asList(new Object[] {"a"}, new Object[] {"b"}).iterator();
  }
}
