package checks;

import javax.crypto.spec.GCMParameterSpec;

class CounterModeIVParameters {
  static final GCMParameterSpec PARAMETERS = new GCMParameterSpec(128, new byte[12]);
}
