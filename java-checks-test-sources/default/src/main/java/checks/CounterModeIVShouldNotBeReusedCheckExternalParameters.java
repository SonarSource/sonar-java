package checks;

import java.security.Key;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;

import static checks.CounterModeIVParameters.PARAMETERS;

class CounterModeIVShouldNotBeReusedCheckExternalParameters {
  void init(Cipher cipher, Key key, GCMParameterSpec suppliedParameters) throws Exception {
    GCMParameterSpec parameters = PARAMETERS;
    cipher.init(Cipher.ENCRYPT_MODE, key, parameters);
    cipher.init(Cipher.ENCRYPT_MODE, key, PARAMETERS);
    cipher.init(Cipher.ENCRYPT_MODE, key, suppliedParameters);
  }
}
