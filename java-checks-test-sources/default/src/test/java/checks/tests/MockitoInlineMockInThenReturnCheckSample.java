package checks.tests;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MockitoInlineMockInThenReturnCheckSample {

  interface Foo {
    String method();
  }

  class MyClass {
    Foo foo() {
      return null;
    }
  }

  @Test
  void noncompliantInlineMock() {
    MyClass myMock = mock(MyClass.class);
    when(myMock.foo()).thenReturn(mock(Foo.class));

  }

  @Test
  void compliantExtractedMock() {
    MyClass myMock = mock(MyClass.class);
    Foo fooMock = mock(Foo.class);
    when(myMock.foo()).thenReturn(fooMock);
  }

  @Test
  void compliantLiteralArg() {
    MyClass myMock = mock(MyClass.class);
    when(myMock.foo()).thenReturn(null);
  }
}
