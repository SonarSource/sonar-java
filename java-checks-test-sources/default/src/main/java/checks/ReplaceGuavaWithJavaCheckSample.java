package checks;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.io.Files;
import java.io.IOException;

class ReplaceGuavaWithJavaCheckSample {
  ReplaceGuavaWithJavaCheckSample(com.google.common.base.Predicate p) {}

  ReplaceGuavaWithJavaCheckSample(com.google.common.base.Function f) {}
  ReplaceGuavaWithJavaCheckSample(com.google.common.base.Supplier s) {}
  ReplaceGuavaWithJavaCheckSample(com.google.common.base.Optional o) {}
  ReplaceGuavaWithJavaCheckSample(java.util.function.Predicate p) {}
  ReplaceGuavaWithJavaCheckSample(java.util.function.Function f) {}
  ReplaceGuavaWithJavaCheckSample(java.util.function.Supplier s) {}
  ReplaceGuavaWithJavaCheckSample(java.util.Optional o) {}
  void doX() {
    com.google.common.base.Predicate p;
    com.google.common.base.Function f;
    com.google.common.base.Supplier s;
  }
  void doY(com.google.common.base.Predicate p) {}
  void doY(com.google.common.base.Function f) {}
  void doY(com.google.common.base.Supplier s) {}

  void doZ() {
    com.google.common.io.BaseEncoding.base32();
    com.google.common.io.BaseEncoding.base64();
    com.google.common.io.BaseEncoding.base64Url();

    com.google.common.base.Optional.fromJavaUtil(java.util.Optional.empty());
    com.google.common.base.Optional.absent();
    com.google.common.base.Optional.of(new Object());
    com.google.common.base.Optional.fromNullable(null);

    // Joiner can not always be replaced by Java 8 features, see SONARJAVA-3301
    com.google.common.base.Joiner.on(",");
    com.google.common.base.Joiner.on(',');
  }

  void doWithLambda(B<com.google.common.base.Optional<String>> b) {
    b.foo(o -> o.isPresent());

  }

  static class B<T> {
    void foo(java.util.function.Predicate<T> predicate) {}
  }
  
  void tempDir() throws IOException {
    com.google.common.io.Files.createTempDir();

    Files.createTempDir();


    java.nio.file.Files.createTempDirectory("");
  }

  void immutableCollections() {
    ImmutableSet.of("A", "B", "C");
    ImmutableList.of("A", "B", "C");
    ImmutableMap.of("A", "B", "C", "D");
  }
}
