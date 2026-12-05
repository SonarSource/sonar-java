import java.util.Collections;
import java.util.List;

abstract class Codec {
  abstract static class AbstractBuilder<T, B extends AbstractBuilder<T, B>> {
    private int block;

    B setBlockSize(int size) {
      this.block = size;
      return asThis();
    }

    B asThis() {
      return (B) this;
    }
  }
}

class Base16 extends Codec {
  static class Builder extends AbstractBuilder<Base16, Builder> {
    Builder() {
      setBlockSize(2);
    }

    Builder lowerCase() {
      return setBlockSize(1);
    }
  }

  List<String> none() {
    return Collections.emptyList();
  }
}
