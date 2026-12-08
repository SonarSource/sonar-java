package checks.aws;

import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.auth.BasicSessionCredentials;

public class AwsLongTermAccessKeysCheckSample {
  void noncompliant() {
    BasicAWSCredentials foo = new BasicAWSCredentials("", "");

  }

  void compliant() {
    BasicAWSCredentials foo = null;
    BasicSessionCredentials sessionCredentials = new BasicSessionCredentials(
      "session_creds.getAccessKeyId()",
      "session_creds.getSecretAccessKey()",
      "session_creds.getSessionToken()");
  }
}
