class ConstructorOverrides {
  static class Failure extends RuntimeException {
    public Failure(String message) {
      super(message);
    }

    protected Failure(String message, Throwable cause) {
      super(message, cause);
    }

    Failure(int code) {
      super("code " + code);
    }
  }

  static class Same extends Failure {
    public Same(String message) {
      super(message);
    }

    public Same(String message, Throwable cause) {
      super(message, cause);
    }

    Same(int code) {
      super(code);
    }
  }

  static class Narrower extends RuntimeException {
    protected Narrower(String message) {
      super(message);
    }

    public Narrower(Throwable cause, String message) {
      super(message, cause);
    }
  }
}
