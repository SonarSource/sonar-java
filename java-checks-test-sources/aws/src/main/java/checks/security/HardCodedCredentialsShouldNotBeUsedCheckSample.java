package checks.security;

import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.models.KeyVaultSecret;
import com.google.api.client.json.Json;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.TextCodec;
import io.jsonwebtoken.security.Keys;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.Base64;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import org.h2.security.SHA256;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import static java.lang.System.getProperty;

public class HardCodedCredentialsShouldNotBeUsedCheckSample {
  static final String FINAL_SECRET_STRING = "hunter2";
  static final String FINAL_SECRET_STRING_2 = "xvxf6_gaa";

  static final byte[] FINAL_SECRET_BYTE_ARRAY = FINAL_SECRET_STRING_2.getBytes(StandardCharsets.UTF_8);

  private static String secretStringField = "hunter2";
  private static byte[] secretByteArrayField = new byte[]{0xC, 0xA, 0xF, 0xE};
  private static char[] secretCharArrayField = new char[]{0xC, 0xA, 0xF, 0xE};
  private static CharSequence secretCharSequenceField = "Hello, World!".subSequence(0, 12);

  public static void nonCompliant(byte[] message, boolean condition, Charset encoding, SignatureAlgorithm paremSignatureAlgorithm) throws ServletException, KeyStoreException, UnrecoverableKeyException, NoSuchAlgorithmException, UnsupportedEncodingException, jakarta.servlet.ServletException {
    // byte array based
    SHA256.getHMAC(FINAL_SECRET_BYTE_ARRAY, message);


    String effectivelyConstantString = "s3cr37";

    byte[] key = effectivelyConstantString.getBytes();

    SHA256.getHMAC(key, message);

    SHA256.getHMAC(effectivelyConstantString.getBytes(), message);
    SHA256.getHMAC("anotherS3cr37".getBytes(), message);
    // FINAL_SECRET_STRING.getBytes() cannot be resolved to the value "hunter2" that should be filtered -> FPs
    SHA256.getHMAC(FINAL_SECRET_STRING.getBytes(), message);
    SHA256.getHMAC(FINAL_SECRET_STRING.getBytes(StandardCharsets.UTF_8), message);
    SHA256.getHMAC(FINAL_SECRET_STRING.getBytes("UTF-8"), message);
    SHA256.getHMAC((FINAL_SECRET_STRING).getBytes("UTF-8"), message);
    // FP should be filtered as short string value
    SHA256.getHMAC(new byte[]{(byte) 0xC, (byte) 0xA, (byte) 0xF, (byte) 0xE}, message);

    // String based
    HttpServletRequest request = new HttpServletRequestWrapper(null);
    request.login("user", "password");
    request.login("user", "xvxf6_gaa");
    request.login("user", effectivelyConstantString);

    request.login("user", FINAL_SECRET_STRING);
    request.login("user", FINAL_SECRET_STRING_2);

    String plainTextSecret = new String("BOOM");
    String plainTextSecret2 = new String("BOOMBOOM");

    request.login("user", plainTextSecret2);

    request.login("user", new String("secret"));
    request.login("user", new String(FINAL_SECRET_BYTE_ARRAY, 0, 7));



    request.login("user", new String(FINAL_SECRET_BYTE_ARRAY, encoding));




    String conditionalButPredictable = condition ? FINAL_SECRET_STRING_2 : plainTextSecret2;

    request.login("user", conditionalButPredictable);



    request.login("user", Json.MEDIA_TYPE);

    String concatenatedPassword = "abc" + true + ":" + 12 + ":" + 43L + ":" + 'a' + ":" + 0.2f + ":" + 0.2d;

    request.login("user", concatenatedPassword);


    jakarta.servlet.http.HttpServletRequest requestJakarta = new jakarta.servlet.http.HttpServletRequestWrapper(null);
    requestJakarta.login("user", "password");
    requestJakarta.login("user", "xvxf6_gaa");
    KeyStore store = KeyStore.getInstance(null);

    store.getKey("", new char[]{0xC, 0xA, 0xF, 0xE});

    char[] password = new char[]{0xC, 0xA, 0xF, 0xE};

    store.getKey("", password);


    String passwordAsString = "hunter2";
    store.getKey("", passwordAsString.toCharArray());


    char[] reassignedArray;

    reassignedArray = new char[]{'a', 'b', 'c', 'd', 'e', 'f'};
    reassignedArray = new char[]{'a', 'b', 'c', 'd', 'e', 'f'};
    store.getKey("", reassignedArray);


    Encryptors.delux(effectivelyConstantString.subSequence(0, effectivelyConstantString.length()), effectivelyConstantString);

    // "password".subSequence(0, 0) cannot be resolved to the value "password" that should be filtered -> FPs
    Encryptors.delux("password".subSequence(0, 0), "salt");
    // TP
    Encryptors.delux("xvxf6_gaa".subSequence(0, 0), "salt");

    new Pbkdf2PasswordEncoder("secret");
    new Pbkdf2PasswordEncoder("xvxf6_gaa");
    new Pbkdf2PasswordEncoder(("xvxf6_gaa"));
    

    String notInitialized;
    notInitialized = "abc";
    new Pbkdf2PasswordEncoder(notInitialized);

    String notInitialized2;
    notInitialized2 = "xvxf6_gaa";
    new Pbkdf2PasswordEncoder(notInitialized2);

    String longString = "abcdefghiklmnop";
    // longString.substring(2) cannot be resolved to the value "abcdefghiklmnop" that should be filtered -> FPs
    new Pbkdf2PasswordEncoder(longString.substring(2));
    String longString2 = "67uLmZeieGxDtp!cUm324D*7vji294";
    new Pbkdf2PasswordEncoder(longString2.substring(2));
    new Pbkdf2PasswordEncoder(longString2.substring(0, 2));
    new Pbkdf2PasswordEncoder(longString2.trim());
    new Pbkdf2PasswordEncoder(longString2.strip());
    new Pbkdf2PasswordEncoder(longString2.stripIndent());
    new Pbkdf2PasswordEncoder(longString2.stripLeading());
    new Pbkdf2PasswordEncoder(longString2.stripTrailing());
    new Pbkdf2PasswordEncoder(longString2.translateEscapes());
    new Pbkdf2PasswordEncoder(longString2.intern());
    new Pbkdf2PasswordEncoder(longString2.toLowerCase());
    new Pbkdf2PasswordEncoder(longString2.toLowerCase(Locale.ROOT));
    new Pbkdf2PasswordEncoder(longString2.toUpperCase());
    new Pbkdf2PasswordEncoder(longString2.toUpperCase(Locale.ROOT));
    new Pbkdf2PasswordEncoder(longString2.toString());

    Object stringAsObject = "abc";
    new Pbkdf2PasswordEncoder(stringAsObject.toString());

    java.util.function.Consumer<String> lambda = (arg) -> {
      new Pbkdf2PasswordEncoder(arg);
      String variableWithNullOwner = "abc";
      new Pbkdf2PasswordEncoder(variableWithNullOwner);
      String variableWithNullOwner2 = "xvxf6_gaa";
      new Pbkdf2PasswordEncoder(variableWithNullOwner2);
    };

    byte[] secretBytes = FINAL_SECRET_STRING.getBytes("UTF-8");

    Keys.hmacShaKeyFor(secretBytes);

    Jwts.builder()
      .signWith(SignatureAlgorithm.HS256, secretBytes);

    Jwts.builder()
      .signWith(paremSignatureAlgorithm, secretBytes);

    Jwts.builder()
      .signWith(SignatureAlgorithm.HS256, FINAL_SECRET_STRING);

    Jwts.builder()
      .signWith(SignatureAlgorithm.HS256, TextCodec.BASE64.encode(FINAL_SECRET_STRING));

    Jwts.builder()
      .signWith(SignatureAlgorithm.HS256,TextCodec.BASE64.encode(secretBytes));

    String jwtsKey = Base64.getEncoder().encodeToString(secretBytes);
    Jwts.parser()
      .setSigningKey(jwtsKey)
      .parseClaimsJws("01234567890123456789");

    Jwts.parser()
      .setSigningKey(FINAL_SECRET_STRING.getBytes(Charset.defaultCharset()))
      .parseClaimsJws("01234567890123456789");

    Jwts.parser()
      .setSigningKey(Base64.getEncoder().encode(secretBytes))
      .parseClaimsJws("01234567890123456789");

  }

  public static void compliant(String message, String secretParameter, byte[] secretByteArrayParameter, char[] secretCharArrayParameter, CharSequence charSequenceParameter, char character)
    throws ServletException, KeyStoreException, UnrecoverableKeyException, NoSuchAlgorithmException {
    final byte[] messageAsBytes = message.getBytes(StandardCharsets.UTF_8);
    String secretReassginedVariable = "s3cr37";
    secretReassginedVariable = "very" + secretReassginedVariable;
    byte[] secretReassignedAsBytesVariable = secretReassginedVariable.getBytes(StandardCharsets.UTF_8);
    secretReassignedAsBytesVariable = message.getBytes(StandardCharsets.UTF_8);

    SHA256.getHMAC(secretByteArrayParameter, messageAsBytes);
    SHA256.getHMAC(secretReassignedAsBytesVariable, messageAsBytes);
    SHA256.getHMAC(secretByteArrayField, messageAsBytes);
    SHA256.getHMAC(convertToByteArray(secretParameter), messageAsBytes);
    SHA256.getHMAC(new byte[1], messageAsBytes);
    SHA256.getHMAC(new byte[]{(byte) 0xC, (byte) 0xA, (byte) 0xF, (byte) character}, messageAsBytes);
    SHA256.getHMAC(Thread.currentThread().getName().getBytes(), messageAsBytes);

    HttpServletRequest request = new HttpServletRequestWrapper(null);
    request.login("user", secretParameter);
    request.login("user", secretStringField);
    request.login("user", getAString());
    request.login("user", new String());
    request.login("user", getProperty("hope"));
    request.login("user", "");
    String concatenatedPassword = "abc" + secretParameter;
    request.login("user", concatenatedPassword);
    request.login("user", concatenatedPassword + "abc");
    request.login("user", "abc" + concatenatedPassword);
    final String emptyString = "";
    request.login("user", emptyString);
    String[] allPasswords = { "abc" };
    request.login("user", allPasswords[0]); // false-negative, limitation, we don't follow values at each index of the array
    request.login("user", new Object().toString());

    KeyStore store = KeyStore.getInstance(null);
    store.getKey("", secretCharArrayParameter);
    store.getKey("", secretCharArrayField);
    store.getKey("", convertToCharArray(secretParameter));
    store.getKey("", new char[0]);

    Encryptors.delux(charSequenceParameter, "salt");
    Encryptors.delux(secretCharSequenceField, "salt");
    Encryptors.delux(convertToCharSequence("password"), "salt");

    CharSequence stringHiddenInACharSequence = "abc";
    // method matcher doesn't resolve the "String" runtime type but only the CharSequence type
    Encryptors.delux(stringHiddenInACharSequence.subSequence(0, 3), "salt");

    StringBuilder constantStringBuilder = new StringBuilder(3);
    constantStringBuilder.append("abc"); // limitation, we don't analyze all "append(...)" of mutable object
    Encryptors.delux(constantStringBuilder, "salt");

    StringBuilder nonConstantStringBuilder = new StringBuilder(3);
    nonConstantStringBuilder.append(secretParameter);
    Encryptors.delux(nonConstantStringBuilder, "salt");

    Jwts.builder()
      .signWith(SignatureAlgorithm.HS256, secretParameter);

    Jwts.parser()
      .setSigningKey(secretParameter)
      .parseClaimsJws("01234567890123456789");
  }

  public static void compliantAzure(SecretClient secretClient, String secretName, byte[] message) {
    KeyVaultSecret retrievedSecret = secretClient.getSecret(secretName);
    String secret = retrievedSecret.getValue();

    byte[] key = secret.getBytes();
    SHA256.getHMAC(key, message);
  }

  public static void compliantAws(SecretsManagerClient secretsClient, String secretName, byte[] message) {
    GetSecretValueRequest valueRequest = GetSecretValueRequest.builder()
      .secretId(secretName)
      .build();

    GetSecretValueResponse valueResponse = secretsClient.getSecretValue(valueRequest);
    String secret = valueResponse.secretString();

    byte[] key = secret.getBytes();
    SHA256.getHMAC(key, message);
  }

  public static void compliantFromEnvironment(KeyStore keyStore, InputStream in, String parameter) throws CertificateException, IOException, NoSuchAlgorithmException {
    String defaultKeyStorePassword = getProperty("MY_SECRET");

    char[] passwd = defaultKeyStorePassword.toCharArray();
    keyStore.load(in, passwd);

    String withDefault = getProperty("MY_SECRET", "DEFAULT");
    char[] passwdWithDefaultFallback = withDefault.toCharArray();
    keyStore.load(in, passwdWithDefaultFallback);

    char[] conditionalPasswd = parameter == null ? defaultKeyStorePassword.toCharArray() : parameter.toCharArray();
    keyStore.load(in, conditionalPasswd);
  }

  public static void nonCompliantFromNewObject(String parameterSecret) throws ServletException {
    // String based
    HttpServletRequest request = new HttpServletRequestWrapper(null);
    String secret = new String(parameterSecret);
    request.login("user", secret);
  }

  private static byte[] convertToByteArray(final String string) {
    return string.getBytes(StandardCharsets.UTF_8);
  }

  private static char[] convertToCharArray(final String string) {
    return string.toCharArray();
  }

  private static CharSequence convertToCharSequence(final String string) {
    return string;
  }

  private static String getAString() {
    return "secret";
  }
  
  void fun() {
    char[] chars = "testme".toCharArray();
    byte[] bytes = String.valueOf(chars).getBytes(StandardCharsets.UTF_8);
    SHA256.getHMAC(bytes, bytes);
  }
}
