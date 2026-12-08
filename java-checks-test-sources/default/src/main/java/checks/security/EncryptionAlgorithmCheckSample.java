package checks.security;

import javax.crypto.Cipher;

import static java.io.File.separator;

abstract class EncryptionAlgorithmCheckSample {

  static final String RSA = "RSA";
  static final String NO_PADDING = "/NONE/NoPadding";
  static final String RSA_NO_PADDING = RSA + NO_PADDING;

  static final String AES_WRAP = "AESWrap";

  public void foo(java.util.Properties props) {
    /*
    should complain:
    - everytime ECB mode is used
       - By default without specifying operation mode ECB is chosen
    - when CBC mode is used with padding different from "NoPadding"
    - when RSA is used without OAEPWithSHA-1AndMGF1Padding or OAEPWITHSHA-256ANDMGF1PADDING padding scheme
    */

    try {

      Cipher.getInstance(RSA_NO_PADDING);


      // First case
      Cipher.getInstance("AES");


      Cipher.getInstance("AES/ECB/NoPadding");
      Cipher.getInstance("AES" + "/ECB/NoPadding");
      Cipher.getInstance("AES/ECB/NoPadding", getProvider());
      Cipher.getInstance("AES/ECB/NoPadding", "someProvider");

      Cipher.getInstance("Blowfish/ECB/PKCS5Padding");
      Cipher.getInstance("DES/ECB/PKCS5Padding");

      Cipher.getInstance("AES/GCM/NoPadding");

      // Second case
      Cipher.getInstance("AES/CBC/PKCS5Padding");
      Cipher.getInstance("Blowfish/CBC/PKCS5Padding");
      Cipher.getInstance("DES/CBC/PKCS5Padding");
      Cipher.getInstance("AES/CBC/PKCS7Padding");
      Cipher.getInstance("Blowfish/CBC/PKCS7Padding");
      Cipher.getInstance("DES/CBC/PKCS7Padding");
      Cipher.getInstance("DES/CBC/NoPadding");
      Cipher.getInstance("AES/GCM/NoPadding");
      Cipher.getInstance("Blowfish/GCM/NoPadding");

      // Third case
      Cipher.getInstance("RSA/NONE/NoPadding");
      Cipher.getInstance("RSA/GCM/NoPadding");
      Cipher.getInstance("RSA/ECB/NoPadding");

      // SUN Security Provider (default for openjdk 11 for example) treats ECB as None
      Cipher.getInstance("RSA/ECB/OAEPWithSHA-1AndMGF1Padding");
      Cipher.getInstance("RSA/NONE/OAEPWithSHA-1AndMGF1Padding");
      Cipher.getInstance("RSA/NONE/OAEPWITHSHA-256ANDMGF1PADDING");
      Cipher.getInstance("RSA/None/OAEPWITHSHA-384ANDMGF1PADDING");
      Cipher.getInstance("RSA/None/OAEPWITHSHA-512ANDMGF1PADDING");

      // Other
      Cipher.getInstance(null);
      Cipher.getInstance("");
      String algo = props.getProperty("myAlgo", "AES/ECB/PKCS5Padding");

      Cipher.getInstance(algo);

      String s = "RSA/NONE/NoPadding";

      Cipher.getInstance(s);


      String sPlus = "RSA" + "/NONE/NoPadding";

      Cipher.getInstance(sPlus);



      Cipher.getInstance(separator);

      // Case is ignored
      Cipher.getInstance("rsa/None/NoPadding");
      Cipher.getInstance("AES/ecb/NoPadding");
      Cipher.getInstance("aes/GCM/NoPadding");
      Cipher.getInstance("DES/CBC/NOPADDING");
      Cipher.getInstance("RSA/NONE/OAEPWITHSHA-1AndMGF1Padding");
      String algoUpperCase = props.getProperty("myAlgo", "AES/ECB/PKCS5PADDING");

      Cipher.getInstance(algoUpperCase);


      Cipher.getInstance("AESWrap");
      Cipher.getInstance(AES_WRAP);
      Cipher.getInstance("AESWrap_128");
      Cipher.getInstance("AESWrap_192");
      Cipher.getInstance("AESWrap_256");
      Cipher.getInstance("AESWrapPad");
      Cipher.getInstance("AESWrapPad_128");
      Cipher.getInstance("AESWrapPad_192");
      Cipher.getInstance("AESWrapPad_256");
      Cipher.getInstance("AES/KW/NoPadding");
      Cipher.getInstance("AES/KWP/NoPadding");
      Cipher.getInstance("aeswrap");
      Cipher.getInstance("AESWRAP_128");
      Cipher.getInstance("aesWrapPad_256");
      Cipher.getInstance("AESWrap/ECB/NoPadding");
      Cipher.getInstance("aeswrap/ecb/nopadding");
      Cipher.getInstance("AESWrapPad/KWP/NoPadding");
      Cipher.getInstance("AESWrap_64");
      Cipher.getInstance("AESWrap_64/ECB/NoPadding");

    } catch (Exception  e) {
    }
  }

  abstract java.security.Provider getProvider();

}
