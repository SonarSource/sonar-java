class HardCodedCredentialsShouldNotBeUsedCheckSample {

  void test_unknow_identifier() {

    byte[] knownIdentifier = new byte[]{0xC, 0xA};

    org.h2.security.SHA256.getHMAC(knownIdentifier, message);
    org.h2.security.SHA256.getHMAC(unknownIdentifier, message);

    int obj1, obj2;
    obj1 = obj2;
    obj2 = obj1;
    new Pbkdf2PasswordEncoder("", obj1);
  }
}
