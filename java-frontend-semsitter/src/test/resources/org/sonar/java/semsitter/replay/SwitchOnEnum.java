import java.util.concurrent.TimeUnit;

class SwitchOnEnum {
  int rank(TimeUnit unit) {
    switch (unit) {
      case SECONDS:
        return 1;
      case MINUTES:
        return 2;
      default:
        return 0;
    }
  }
}
