package checks.aws;

import java.util.Random;
import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider;
import software.amazon.awssdk.awscore.client.builder.AwsClientBuilder;
import software.amazon.awssdk.core.SdkSystemSetting;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

public class AwsCredentialsShouldBeSetExplicitlyCheckSample {
  public static final AwsClientBuilder BUILDER = S3Client.builder();

  void nonCompliant() {
    S3Client.builder().build();

    S3Client client = S3Client.builder().build();

    S3Client otherClient = S3Client.builder()

      .region(Region.of(System.getenv(SdkSystemSetting.AWS_REGION.environmentVariable())))
      .build();
  }

  void nonCompliantBuilderAsVariable() {
    S3ClientBuilder builder = S3Client.builder();

    builder.build();

    S3ClientBuilder secondBuilder = S3Client.builder();

    secondBuilder.region(Region.of(System.getenv(SdkSystemSetting.AWS_REGION.environmentVariable())));
    secondBuilder.build();

    S3ClientBuilder thirdBuilder = S3Client.builder()

      .region(Region.of(System.getenv(SdkSystemSetting.AWS_REGION.environmentVariable())));
    thirdBuilder.build();
  }

  void compliant(AwsClientBuilder builderArgument) {
    S3Client client = S3Client.builder()
      .credentialsProvider(EnvironmentVariableCredentialsProvider.create())
      .build();

    AwsClientBuilder locallyCraftedBuilder = getABuilder();
    S3Client otherClient = (S3Client) locallyCraftedBuilder.build();

    AwsClientBuilder remotelyCraftedBuilder = AwsRegionShouldBeSetExplicitlyCheckSample.getABuilder();
    S3Client yetAnotherClient = (S3Client) remotelyCraftedBuilder.build();

    AwsClientBuilder remotelyPreCraftedBuilder = AwsRegionShouldBeSetExplicitlyCheckSample.BUILDER;
    S3Client stillAnotherClient = (S3Client) remotelyPreCraftedBuilder.build();

    S3Client sourceDirectlyFromBuilder = (S3Client) AwsRegionShouldBeSetExplicitlyCheckSample.BUILDER.build();

    S3Client clientOutOfNowhere = (S3Client) BUILDER.build();

    S3Client clientFromBuilderArgument = (S3Client) builderArgument.build();

    S3ClientBuilder initializedLater = null;
    initializedLater = S3Client.builder()
      .credentialsProvider(EnvironmentVariableCredentialsProvider.create());
    S3Client someClient = initializedLater.build();

    S3ClientBuilder initializedConditionally;
    if (new Random().nextBoolean()) {
      initializedConditionally = S3Client.builder();
      S3Client someOtherClient = initializedConditionally.build();
    }
  }

  static AwsClientBuilder getABuilder() {
    return S3Client.builder();
  }

  void s3asyncClient() {
    var credentialsProvider = EnvironmentVariableCredentialsProvider.create();
    try (var client = S3AsyncClient.crtBuilder()
      .region(Region.EU_CENTRAL_1)
      .credentialsProvider(credentialsProvider)
      .build()) {
      client.waiter();
    }
  }
}
