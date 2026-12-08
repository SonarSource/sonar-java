package checks;

import java.security.MessageDigest;

class MessageDigestInstanceFieldCheckSample {

  private MessageDigest requestDigest;

  private static MessageDigest sharedDigest;

  private final MessageDigest configuredDigest;

  private CustomDigest customDigest;

  private String digest = "SHA-256";
  private ThreadLocal<MessageDigest> threadDigest = new ThreadLocal<>();
  private Object deferredDigest;

  MessageDigestInstanceFieldCheckSample() throws Exception {
    configuredDigest = MessageDigest.getInstance("SHA-256");
    MessageDigest constructorDigest = MessageDigest.getInstance("SHA-256");
  }

  void update(byte[] payload) {
    requestDigest.update(payload);
    sharedDigest.reset();
    this.configuredDigest.digest(payload);
    customDigest.update(payload);
  }

  byte[] hash(byte[] payload) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    digest.update(payload);
    return digest.digest();
  }

  void process(byte[][] payloads) throws Exception {
    PayloadConsumer consumer = payload -> {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      digest.update(payload);
    };
    for (byte[] payload : payloads) {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      consumer.accept(digest.digest(payload));
    }
  }

  void recover() {
    try {
      throw new IllegalArgumentException();
    } catch (IllegalArgumentException exception) {
      MessageDigest digest = null;
    }
  }

  class NestedHasher {
    private MessageDigest digest;


    byte[] hash() {
      return digest.digest();
    }
  }

  static class PrototypeHolder {
    private final MessageDigest prototype;
    private MessageDigest unused;

    PrototypeHolder() throws Exception {
      this.prototype = MessageDigest.getInstance("SHA-256");
    }

    MessageDigest newDigest() throws Exception {
      if (prototype.getDigestLength() > 0) {
        return (MessageDigest) this.prototype.clone();
      }
      return MessageDigest.getInstance(prototype.getAlgorithm());
    }
  }

  static class NonPrivatePrototypeHolder {
    final MessageDigest prototype = null;


    Object newDigest() throws Exception {
      return prototype.clone();
    }
  }

  static class EscapingPrototypeHolder {
    private MessageDigest returnedDigest;

    private MessageDigest passedDigest;

    private MessageDigest aliasedDigest;


    MessageDigest returned() throws Exception {
      returnedDigest.clone();
      return returnedDigest;
    }

    void passed() throws Exception {
      passedDigest.clone();
      consume(passedDigest);
    }

    void aliased() throws Exception {
      aliasedDigest.clone();
      MessageDigest alias = aliasedDigest;
      alias.update(new byte[0]);
    }

    void consume(MessageDigest digest) {
    }
  }

  static class SynchronizedHolder {
    private static final Object LOCK = new Object();
    private static MessageDigest lockedDigest;

    private MessageDigest methodDigest;


    byte[] hash(byte[] payload) throws Exception {
      synchronized (LOCK) {
        lockedDigest.update(payload);
        return lockedDigest.digest();
      }
    }

    synchronized byte[] hashInMethod(byte[] payload) {
      methodDigest.update(payload);
      return methodDigest.digest();
    }
  }

  interface PayloadConsumer {
    void accept(byte[] payload) throws Exception;
  }

  abstract static class CustomDigest extends MessageDigest {
    protected CustomDigest(String algorithm) {
      super(algorithm);
    }
  }
}

interface DigestRegistry {
  MessageDigest DEFAULT_DIGEST = null;

}

record HashHolder(MessageDigest digest) {

}
