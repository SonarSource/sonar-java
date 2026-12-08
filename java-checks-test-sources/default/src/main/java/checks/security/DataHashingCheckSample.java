package checks.security;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.util.Properties;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.authentication.encoding.Md5PasswordEncoder;
import org.springframework.security.authentication.encoding.ShaPasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.LdapShaPasswordEncoder;
import org.springframework.security.crypto.password.Md4PasswordEncoder;
import org.springframework.security.crypto.password.MessageDigestPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.StandardPasswordEncoder;

import static org.apache.commons.codec.digest.DigestUtils.md5Hex;

class HashMethodsCheck {

  private static final String ALGORITHM = "MD2";

  void myMethod(String algorithm, Provider provider, Properties props) throws NoSuchAlgorithmException, NoSuchProviderException {
    MessageDigest md = null;
    md = MessageDigest.getInstance("MD2");

    md = MessageDigest.getInstance("MD4");
    md = MessageDigest.getInstance("MD6");
    md = MessageDigest.getInstance("MD5");

    md = MessageDigest.getInstance("HAVAL-128");
    md = MessageDigest.getInstance("HMAC-MD5");
    md = MessageDigest.getInstance("RIPEMD");
    md = MessageDigest.getInstance("RIPEMD-128");
    md = MessageDigest.getInstance("RIPEMD160");
    md = MessageDigest.getInstance("HMACRIPEMD160");
    md = MessageDigest.getInstance("SHA");
    md = MessageDigest.getInstance("SHA-0");
    md = MessageDigest.getInstance("SHA-1");
    md = MessageDigest.getInstance("SHA-224");
    md = MessageDigest.getInstance("SHA-256");
    md = MessageDigest.getInstance("SHA-384");
    md = MessageDigest.getInstance("SHA-512");
    md = DigestUtils.getDigest("MD2");
    md = DigestUtils.getDigest("MD5");
    md = DigestUtils.getDigest("SHA-1");
    md = DigestUtils.getDigest("SHA-256");
    md = DigestUtils.getMd5Digest();
    md = DigestUtils.getShaDigest();
    md = DigestUtils.getSha1Digest();
    md = DigestUtils.getSha256Digest();
    DigestUtils.md2("");
    DigestUtils.md2Hex("");
    DigestUtils.md5("");
    DigestUtils.md5Hex("");
    DigestUtils.sha1("");
    DigestUtils.sha1Hex("");
    DigestUtils.sha("");
    DigestUtils.shaHex("");
    DigestUtils.sha256("");
    DigestUtils.sha256Hex("");
    md = MessageDigest.getInstance(algorithm);
    md = DigestUtils.getDigest(algorithm);
    md5Hex("");
    com.google.common.hash.Hashing.md5();
    com.google.common.hash.Hashing.sha1();
    com.google.common.hash.Hashing.sha256();
    md = MessageDigest.getInstance("MD5", provider);
    md = MessageDigest.getInstance("SHA1", "provider");
    md = MessageDigest.getInstance("sha-1", "provider");

    String myAlgo = props.getProperty("myCoolAlgo", "SHA1");

    md = MessageDigest.getInstance(myAlgo, provider);
    md = MessageDigest.getInstance(getAlgo(), provider);
    md = DigestUtils.getDigest(props.getProperty("mySuperOtherAlgo", "SHA-1"));
    md = DigestUtils.getDigest(props.getProperty("mySuperOtherAlgo"));

    md = MessageDigest.getInstance(ALGORITHM);
  }

  private String getAlgo() {
    return null;
  }

}

class ExtendedFile extends java.io.File {
  public ExtendedFile(@NotNull String pathname) {
    super(pathname);
  }

  void myMethod() throws NoSuchAlgorithmException {
    MessageDigest md = null;
    md = MessageDigest.getInstance(separator);
  }
}

class CryptoAPIs {

  void mac() throws NoSuchAlgorithmException {
    javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacMD5");
    mac = javax.crypto.Mac.getInstance("HmacSHA1");
    mac = javax.crypto.Mac.getInstance("HmacSHA256");
  }

  void signature() throws NoSuchAlgorithmException {
    java.security.Signature signature = java.security.Signature.getInstance("SHA1withDSA");
    signature = java.security.Signature.getInstance("SHA1withRSA");
    signature = java.security.Signature.getInstance("MD2withRSA");
    signature = java.security.Signature.getInstance("MD5withRSA");
    signature = java.security.Signature.getInstance("SHA256withRSA");
  }

  void keys() throws NoSuchAlgorithmException {
    javax.crypto.KeyGenerator keyGenerator = javax.crypto.KeyGenerator.getInstance("HmacSHA1");
    keyGenerator = javax.crypto.KeyGenerator.getInstance("HmacSHA256");
    keyGenerator = javax.crypto.KeyGenerator.getInstance("AES");

    java.security.KeyPairGenerator keyPair = java.security.KeyPairGenerator.getInstance("HmacSHA1");
  }

  void dsa() throws NoSuchAlgorithmException {
    java.security.AlgorithmParameters.getInstance("DSA");
    java.security.AlgorithmParameters.getInstance("DiffieHellman");
    java.security.AlgorithmParameterGenerator.getInstance("DSA");
    java.security.AlgorithmParameterGenerator.getInstance("DiffieHellman");
    java.security.KeyPairGenerator.getInstance("DSA");
    java.security.KeyPairGenerator.getInstance("DiffieHellman");
    java.security.KeyFactory.getInstance("DSA");
    java.security.KeyFactory.getInstance("DiffieHellman");
  }
}

class DeprecatedSpring {
  void foo() {
    new ShaPasswordEncoder();
    new ShaPasswordEncoder(512);
    new Md5PasswordEncoder();
    new LdapShaPasswordEncoder();
    new LdapShaPasswordEncoder(org.springframework.security.crypto.keygen.KeyGenerators.secureRandom());
    new Md4PasswordEncoder();
    new MessageDigestPasswordEncoder("algo");
    NoOpPasswordEncoder.getInstance();
    new StandardPasswordEncoder();
    new StandardPasswordEncoder("foo");
    new BCryptPasswordEncoder();
  }
}

class SpringDigestUtils {

  void digestUtils() throws IOException {
    org.springframework.util.DigestUtils.appendMd5DigestAsHex(new byte[10], new StringBuilder());
    org.springframework.util.DigestUtils.appendMd5DigestAsHex(new FileInputStream(""), new StringBuilder());
    org.springframework.util.DigestUtils.md5Digest(new byte[10]);
    org.springframework.util.DigestUtils.md5Digest(new FileInputStream(""));
    org.springframework.util.DigestUtils.md5DigestAsHex(new byte[10]);
    org.springframework.util.DigestUtils.md5DigestAsHex(new FileInputStream(""));
  }

}

class FileSourcedData {

  void oneShot(java.nio.file.Path path, java.io.File file) throws IOException {
    DigestUtils.md5Hex(java.nio.file.Files.newInputStream(path));
    DigestUtils.sha1Hex(java.nio.file.Files.readAllBytes(path));
    DigestUtils.md5Hex(java.nio.file.Files.readString(path));
    DigestUtils.md5Hex(new java.io.BufferedInputStream(new FileInputStream(file)));
    DigestUtils.md5Hex(org.apache.commons.io.IOUtils.toByteArray(new FileInputStream(file)));
    DigestUtils.md5Hex(org.apache.commons.io.IOUtils.toByteArray(new java.io.FileReader(file)));
    DigestUtils.md5Hex(org.apache.commons.io.FileUtils.readFileToByteArray(file));
    DigestUtils.md5Hex(java.nio.file.Files.newInputStream(path).readAllBytes());
    DigestUtils.md5Hex(com.google.common.io.Files.asByteSource(file).read());
    DigestUtils.md5Hex(java.nio.channels.Channels.newInputStream(java.nio.channels.FileChannel.open(path)));
  }

  void uploads(org.springframework.web.multipart.MultipartFile multipartFile, javax.servlet.http.Part javaxPart, jakarta.servlet.http.Part jakartaPart) throws IOException {
    DigestUtils.md5Hex(multipartFile.getBytes());
    DigestUtils.md5Hex(multipartFile.getInputStream());
    DigestUtils.sha1Hex(javaxPart.getInputStream());
    DigestUtils.sha1Hex(jakartaPart.getInputStream());
  }

  void variables(java.nio.file.Path path) throws IOException {
    try (java.io.InputStream resource = java.nio.file.Files.newInputStream(path)) {
      DigestUtils.sha1Hex(resource);
    }
    byte[] content = java.nio.file.Files.readAllBytes(path);
    DigestUtils.md5Hex(content);
  }

  void chained(java.nio.file.Path path) throws IOException, NoSuchAlgorithmException {
    MessageDigest.getInstance("MD5").digest(java.nio.file.Files.readAllBytes(path));
    MessageDigest.getInstance("SHA-1").digest(java.nio.file.Files.readAllBytes(path));
    DigestUtils.getMd5Digest().digest(java.nio.file.Files.readAllBytes(path));
    com.google.common.hash.Hashing.md5().hashBytes(java.nio.file.Files.readAllBytes(path));
  }

  void streaming(java.nio.file.Path path) throws IOException, NoSuchAlgorithmException {
    MessageDigest md = MessageDigest.getInstance("MD5");
    try (java.io.InputStream is = new java.security.DigestInputStream(java.nio.file.Files.newInputStream(path), md)) {
      is.transferTo(java.io.OutputStream.nullOutputStream());
    }
    md.digest();
  }

  void updates(java.nio.file.Path first, java.nio.file.Path second) throws IOException, NoSuchAlgorithmException {
    MessageDigest md = MessageDigest.getInstance("SHA-1");
    md.update(java.nio.file.Files.readAllBytes(first));
    md.update(java.nio.file.Files.readAllBytes(second));
    md.digest();
  }

  void mac(java.nio.file.Path path, javax.crypto.SecretKey key) throws IOException, java.security.GeneralSecurityException {
    javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA1");
    mac.init(key);
    mac.doFinal(java.nio.file.Files.readAllBytes(path));
  }

  void guavaByteSource(java.io.File file) throws IOException {
    com.google.common.io.Files.asByteSource(file).hash(com.google.common.hash.Hashing.md5());
  }
}

class NotProvenToBeFileData {

  private final MessageDigest fieldDigest = DigestUtils.getMd5Digest();

  static byte[] concat(byte[] first, byte[] second) {
    return first;
  }

  void consume(MessageDigest digest) {
  }

  void mixedData(java.nio.file.Path path, String password) throws IOException, NoSuchAlgorithmException {
    DigestUtils.md5Hex(concat(java.nio.file.Files.readAllBytes(path), password.getBytes()));
    MessageDigest md = MessageDigest.getInstance("MD5");
    md.update(java.nio.file.Files.readAllBytes(path));
    md.update(password.getBytes());
    md.digest();
  }

  void escapingDigest(java.nio.file.Path path) throws IOException, NoSuchAlgorithmException {
    MessageDigest md = MessageDigest.getInstance("MD5");
    md.update(java.nio.file.Files.readAllBytes(path));
    consume(md);
  }

  void neverFed() throws NoSuchAlgorithmException {
    MessageDigest md = MessageDigest.getInstance("MD5");
    md.digest();
  }

  void notFileData(byte[] bytes, java.io.InputStream stream, java.net.Socket socket) throws IOException {
    DigestUtils.md5Hex(bytes);
    DigestUtils.md5Hex(new java.io.ByteArrayInputStream(bytes));
    DigestUtils.md5Hex(new java.io.BufferedInputStream(stream));
    DigestUtils.md5Hex(org.apache.commons.io.IOUtils.toByteArray(socket.getInputStream()));
    DigestUtils.md5Hex(java.nio.channels.Channels.newInputStream(java.nio.channels.Channels.newChannel(stream)));
    com.google.common.hash.Hashing.md5().hashBytes(bytes);
    com.google.common.io.ByteSource.wrap(bytes).hash(com.google.common.hash.Hashing.md5());
  }

  void arrayOverwritten(java.nio.file.Path path, byte[] secret) throws IOException {
    byte[] data = java.nio.file.Files.readAllBytes(path);
    System.arraycopy(secret, 0, data, 0, secret.length);
    DigestUtils.md5Hex(data);
  }

  void arrayXored(java.nio.file.Path path, byte[] key) throws IOException {
    byte[] data = java.nio.file.Files.readAllBytes(path);
    data[0] ^= key[0];
    DigestUtils.md5Hex(data);
  }

  void arrayMixed(java.nio.file.Path path, byte[] secret) throws IOException {
    byte[] data = java.nio.file.Files.readAllBytes(path);
    concat(data, secret);
    DigestUtils.md5Hex(data);
  }

  void reassigned(java.nio.file.Path path, byte[] bytes) throws IOException {
    java.io.InputStream stream = java.nio.file.Files.newInputStream(path);
    stream = new java.io.ByteArrayInputStream(bytes);
    DigestUtils.md5Hex(stream);
  }

  void otherAlgorithms(java.nio.file.Path path) throws IOException, NoSuchAlgorithmException {
    DigestUtils.md2Hex(java.nio.file.Files.readAllBytes(path));
    MessageDigest.getInstance("MD2").digest(java.nio.file.Files.readAllBytes(path));
  }

  java.util.UUID uuidV5(byte[] namespaceBytes, String name) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    sha1.update(namespaceBytes);
    byte[] hash = sha1.digest(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    hash[6] = (byte) ((hash[6] & 0x0f) | 0x50);
    hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
    return new java.util.UUID(0, 0);
  }

  java.util.UUID uuidV5CompoundAssignment(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] &= 0x0f;
    hash[6] |= 0x50;
    hash[8] &= 0x3f;
    hash[8] |= 0x80;
    return new java.util.UUID(0, 0);
  }

  java.util.UUID uuidV5CastConstant(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] |= (byte) 0x50;
    hash[8] |= (byte) 0x80;
    return new java.util.UUID(0, 0);
  }

  java.util.UUID uuidV5Chained(byte[] data) throws NoSuchAlgorithmException {
    byte[] hash = MessageDigest.getInstance("SHA-1").digest(data);
    hash[6] = (byte) ((hash[6] & 0x0f) | 0x50);
    hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
    return new java.util.UUID(0, 0);
  }

  byte[] sha1ChainedWithoutVersionBits(byte[] data) throws NoSuchAlgorithmException {
    byte[] hash = MessageDigest.getInstance("SHA-1").digest(data);
    return hash;
  }

  byte[] uuidV5ThenPasswordHash(byte[] namespaceBytes, byte[] password) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(namespaceBytes);
    hash[6] = (byte) ((hash[6] & 0x0f) | 0x50);
    hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
    return sha1.digest(password);
  }

  static class FieldDigest {
    private final MessageDigest sha1 = MessageDigest.getInstance("SHA-1");

    FieldDigest() throws NoSuchAlgorithmException {
    }

    java.util.UUID uuidV5(byte[] data) {
      byte[] hash = sha1.digest(data);
      hash[6] = (byte) ((hash[6] & 0x0f) | 0x50);
      hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
      return new java.util.UUID(0, 0);
    }

    byte[] passwordHash(byte[] password) {
      return sha1.digest(password);
    }
  }

  java.util.UUID uuidV5ConstantOnTheLeft(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] = (byte) (0x50 | (hash[6] & 0x0f));
    hash[8] = (byte) (0x80 | (hash[8] & 0x3f));
    return new java.util.UUID(0, 0);
  }

  void uuidV5NonConstantIndex(byte[] data, int i) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[i] = (byte) ((hash[i] & 0x0f) | 0x50);
    hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
  }

  void uuidV5WrongBitValue(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] |= 0x10;
    hash[8] |= 0x80;
  }

  void uuidV5OrWithOtherConstant(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] = (byte) ((hash[6] & 0x0f) | 0x10);
    hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
  }

  void uuidV5NotAnOrExpression(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] = 0x50;
    hash[8] = (byte) (hash[8] & 0x80);
  }

  void uuidV5BitsOnlyRead(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    byte version;
    byte variant;
    version = hash[6];
    variant = hash[8];
  }

  void uuidV5ResetAndUpdate(byte[] namespaceBytes, byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    sha1.reset();
    sha1.update(namespaceBytes);
    byte[] hash = sha1.digest(data);
    hash[6] |= 0x50;
    hash[8] |= 0x80;
  }

  void uuidV5DigestEscapes(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] |= 0x50;
    hash[8] |= 0x80;
    consume(sha1);
  }

  void uuidV5HashReassigned(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    java.util.Arrays.hashCode(hash);
    hash = new byte[16];
    hash[6] = (byte) ((hash[6] & 0x0f) | 0x50);
    hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
  }

  void uuidV5OnlyVersionBits(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[6] = (byte) ((hash[6] & 0x0f) | 0x50);
  }

  void uuidV5OnlyVariantBits(byte[] data) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
  }

  void uuidV5BitsOnUnrelatedArray(byte[] data, byte[] other) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    byte[] hash = sha1.digest(data);
    other[6] = (byte) ((other[6] & 0x0f) | 0x50);
    other[8] = (byte) ((other[8] & 0x3f) | 0x80);
  }

  byte[] sha1WithoutVersionBits(byte[] password) throws NoSuchAlgorithmException {
    MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
    return sha1.digest(password);
  }
}
