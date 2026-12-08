package checks.aws;

import java.util.Optional;
import software.amazon.awssdk.services.sesv2.model.Body;
import software.amazon.awssdk.services.sesv2.model.Content;
import software.amazon.awssdk.services.sesv2.model.Destination;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.Message;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;

public class AwsConsumerBuilderUsageCheckSample {

  Destination destinationField = Destination.builder()
    .toAddresses("to-email@domain.com")
    .bccAddresses("bcc-email@domain.com")
    .build();

  void test_destination(Destination destination1) {

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(Destination.builder()

        .toAddresses("to-email@domain.com")
        .bccAddresses("bcc-email@domain.com")
        .build())
      .build();

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(d -> d.toAddresses("to-email@domain.com").bccAddresses("bcc-email@domain.com"))
      .build();

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(destination1)
      .build();

    Optional<Destination> optionalDestination = Optional.of(destination1);
    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(optionalDestination.get())
      .build();

    Destination destination2 = Destination.builder()
      .toAddresses("to-email@domain.com")
      .bccAddresses("bcc-email@domain.com")
      .build();

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(destination2)
      .build();

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(destinationField)
      .build();

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination((Destination) null)
      .build();

    Destination destination3 = null;
    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(destination3)
      .build();

    Destination destination4 = null;

    if (true) {
      destination4 = Destination.builder()
        .toAddresses("to-email@domain.com")
        .bccAddresses("bcc-email@domain.com")
        .build();
    }

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .destination(destination4)
      .build();

    software.amazon.awssdk.services.ses.model.SendEmailRequest.builder()
      .destination(software.amazon.awssdk.services.ses.model.Destination.builder()
        .toAddresses("to-email@domain.com")
        .bccAddresses("bcc-email@domain.com")
        .build())
      .build();

    software.amazon.awssdk.services.ses.model.SendEmailRequest.builder()
      .destination(d -> d.toAddresses("to-email@domain.com").bccAddresses("bcc-email@domain.com"))
      .build();

    software.amazon.awssdk.services.pinpointemail.model.SendEmailRequest.builder()
      .destination(software.amazon.awssdk.services.pinpointemail.model.Destination.builder()
        .toAddresses("to-email@domain.com")
        .bccAddresses("bcc-email@domain.com")
        .build())
      .build();

    software.amazon.awssdk.services.pinpointemail.model.SendEmailRequest.builder()
      .destination(d -> d.toAddresses("to-email@domain.com").bccAddresses("bcc-email@domain.com"))
      .build();

  }

  void test_content(EmailContent content) {

    software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder()
      .content(content)
      .build();

    SendEmailRequest sendEmailRequest = SendEmailRequest.builder()
      .content(EmailContent.builder()
        .simple(Message.builder()
          .body(Body.builder()
            .html(Content.builder()
              .data("<html />")
              .build())
            .build())
          .build())
        .build())
      .build();

    // coverage
    sendEmailRequest.equalsBySdkFields(null);
    SendEmailRequest.builder().overrideConfiguration();

    software.amazon.awssdk.http.SdkHttpRequest.builder()
      .appendHeader("", "");
  }

}
