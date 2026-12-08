package checks.tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import static org.mockito.Mockito.mock;

public class MockFieldShouldUseMockAnnotationSample {

  interface PaymentService {
    void process();
  }

  interface NotificationService {
    void notify(String msg);
  }

  interface DataSource {
    String getData();
  }

  // ===== JUnit 5 - @ExtendWith(MockitoExtension.class) =====

  @ExtendWith(MockitoExtension.class)
  class JUnit5WithExtendWith {
    private final PaymentService paymentService = mock(PaymentService.class);

    private final NotificationService notificationService = mock(NotificationService.class);


    @Mock
    private DataSource dataSource;

    @Test
    void testProcessOrder() {
      DataSource adHocMock = mock(DataSource.class);
    }
  }

  @ExtendWith(MockitoExtension.class)
  class JUnit5WithStaticImport {
    private PaymentService service = mock(PaymentService.class);
  }

  @ExtendWith(MockitoExtension.class)
  class JUnit5WithQualifiedCall {
    private PaymentService service = Mockito.mock(PaymentService.class);
  }

  @ExtendWith(MockitoExtension.class)
  class JUnit5Compliant {
    @Mock
    private PaymentService service;

    private PaymentService nonMock = new PaymentService() {
      public void process() {}
    };
  }

  // ===== JUnit 4 - @RunWith(MockitoJUnitRunner.class) =====

  @RunWith(MockitoJUnitRunner.class)
  public class JUnit4WithMockitoRunner {
    private final PaymentService paymentService = mock(PaymentService.class);
    private final NotificationService notificationService = mock(NotificationService.class);

    @Mock
    private DataSource dataSource;

    @org.junit.Test
    public void testProcessOrder() {
      DataSource adHocMock = mock(DataSource.class);
    }
  }

  @RunWith(MockitoJUnitRunner.StrictStubs.class)
  public class JUnit4WithStrictStubsRunner {
    private PaymentService service = mock(PaymentService.class);
  }

  @RunWith(MockitoJUnitRunner.Silent.class)
  public class JUnit4WithSilentRunner {
    private PaymentService service = mock(PaymentService.class);
  }

  // ===== Meta-annotations =====

  @MockitoSettings
  class WithMockitoSettings {
    private PaymentService service = mock(PaymentService.class);
  }

  // ===== Compliant - no Mockito runner/extension =====

  class NoAnnotation {
    private PaymentService service = mock(PaymentService.class);
  }

  @RunWith(MockitoJUnitRunner.class)
  public class AnnotatedButNoMockInit {
    @Mock
    private PaymentService service;

    @org.junit.Test
    public void test() {
      PaymentService adHoc = mock(PaymentService.class);
    }
  }

  @ExtendWith(org.junit.jupiter.api.extension.Extension.class)
  class NonMockitoExtension {
    private PaymentService service = mock(PaymentService.class);
  }

  // ===== Multiple extensions =====

  @ExtendWith({MockitoExtension.class, org.junit.jupiter.api.extension.Extension.class})
  class WithMultipleExtensions {
    private PaymentService service = mock(PaymentService.class);
  }
}
