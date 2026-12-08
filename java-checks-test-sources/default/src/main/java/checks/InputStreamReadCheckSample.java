package checks;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Supplier;

class InputStreamReadCheckSample extends InputStream {

  public int pos;
  public byte currentByte;
  public String buffer;

  @Override
  public int read() throws IOException {
    Supplier<Byte> mySupplier1 = () -> { return currentByte; };
    Supplier<Byte> mySupplier2 = new Supplier<Byte>() {
      @Override
      public Byte get() {
        return currentByte;
      }
    };
    if (pos == buffer.length()) {
      return -1;
    }
    if (buffer.isEmpty()) {
      return currentByte;
    }
    return buffer.getBytes()[pos++];
  }

  public int read(boolean b) throws IOException {
    return currentByte;
  }
}

class InputStreamReadCheckSampleB extends InputStreamReadCheckSample {
  @Override
  public int read() throws IOException {
    return currentByte & 0xFF;
  }

  @Override
  public int read(boolean b) throws IOException {
    return currentByte;
  }
}

abstract class InputStreamReadCheckSampleC extends InputStream {
  @Override
  public abstract int read();
}
