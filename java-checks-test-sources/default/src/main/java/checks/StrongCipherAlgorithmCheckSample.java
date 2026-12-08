package checks;

import javax.crypto.Cipher;
import javax.crypto.NullCipher;
import javax.crypto.NoSuchPaddingException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

class MyCipher extends Cipher {
  public MyCipher() {
    super(null, null, "");
  }
}

class StrongCipherAlgorithmCheckSample {
  private final static String DES = "DES";

  void foo() throws NoSuchAlgorithmException, NoSuchPaddingException, NoSuchProviderException {
    Cipher.getInstance("DESede/ECB/PKCS5Padding");

    Cipher.getInstance("DES/ECB/PKCS5Padding");
    Cipher.getInstance("RC2/ECB/PKCS5Padding");
    Cipher.getInstance("AES/GCM/NoPadding");
    new NullCipher();

    new javax.crypto.NullCipher();
    new MyCipher();

    // DES
    Cipher.getInstance("DES");
    Cipher.getInstance(DES);
    Cipher.getInstance("DES/ECB");
    Cipher.getInstance("DES/ECB/PKCS5Padding");
    Cipher.getInstance("DES/GCM");
    Cipher.getInstance("DES/GCM/NoPadding");
    Cipher.getInstance("DES/GCM/PKCS5Padding");

    // 3DES
    Cipher.getInstance("DESede");
    Cipher.getInstance("DESede/ECB");
    Cipher.getInstance("DESede/ECB/PKCS5Padding");
    Cipher.getInstance("DESede/GCM");
    Cipher.getInstance("DESede/GCM/NoPadding");
    Cipher.getInstance("DESede/GCM/PKCS5Padding");

    // DESedeWrap
    Cipher.getInstance("DESedeWrap");
    Cipher.getInstance("DESedeWrap/GCM/PKCS5Padding");

    // RC2
    Cipher.getInstance("RC2");
    Cipher.getInstance("RC2/ECB");
    Cipher.getInstance("RC2/ECB/PKCS5Padding");
    Cipher.getInstance("RC2/GCM");
    Cipher.getInstance("RC2/GCM/NoPadding");
    Cipher.getInstance("RC2/GCM/PKCS5Padding");

    // ARC2 (alias of RC2, not officially supported)
    Cipher.getInstance("ARC2");
    Cipher.getInstance("ARC2/GCM/PKCS5Padding");

    // RC4
    Cipher.getInstance("RC4");
    Cipher.getInstance("RC4/ECB");
    Cipher.getInstance("RC4/ECB/PKCS5Padding");
    Cipher.getInstance("RC4/GCM");
    Cipher.getInstance("RC4/GCM/NoPadding");
    Cipher.getInstance("RC4/GCM/PKCS5Padding");

    // ARC4
    Cipher.getInstance("ARC4");
    Cipher.getInstance("ARC4/GCM/PKCS5Padding");

    // ARCFOUR
    Cipher.getInstance("ARCFOUR");
    Cipher.getInstance("ARCFOUR/GCM/PKCS5Padding", "IAIK");

    // Blowfish
    Cipher.getInstance("Blowfish");
    Cipher.getInstance("Blowfish/ECB");
    Cipher.getInstance("Blowfish/ECB/PKCS5Padding");
    Cipher.getInstance("Blowfish/GCM");
    Cipher.getInstance("Blowfish/GCM/NoPadding");
    Cipher.getInstance("Blowfish/GCM/PKCS5Padding");

    Cipher.getInstance("AES/GCM/NoPadding");
  }

  void usingJavaUtilProperties(java.util.Properties props, String otherAlgo) throws NoSuchAlgorithmException, NoSuchPaddingException {
    String algo = props.getProperty("myAlgo", "DES/ECB/PKCS5Padding");
    Cipher.getInstance(algo);
    Cipher.getInstance(props.getProperty("myAlgo", "DES/ECB/PKCS5Padding"));
    Cipher.getInstance(getAlgo());
    Cipher.getInstance("/");

    String algo2 = props.getProperty("myAlgo");
    Cipher.getInstance(algo2);

    String algo3 = props.getProperty("myAlgo", "DES/ECB/PKCS5Padding");
    algo3 = "myOtherAlgo";
    Cipher.getInstance(algo3);

    String algo4 = getAlgo();
    Cipher.getInstance(algo4);

    Cipher.getInstance(otherAlgo);

    String algo5 = "myAlgo";
    Cipher.getInstance(algo5);

    String algo6 = props.getProperty("myAlgo", getAlgo());
    Cipher.getInstance(algo6);
  }

  private String getAlgo() {
    return null;
  }
}
