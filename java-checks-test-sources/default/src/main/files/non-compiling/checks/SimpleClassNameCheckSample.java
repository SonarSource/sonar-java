package foo.bar;
import java.util.List;
import java.util.ArrayList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList;
import java.awt.ActiveEvent;
import java.nio.charset.Charset;
import B;
import java.util.List1;
;
class A {
  foo.bar.A field;
  ;
  void notWildcardImport() {
    var r = new java.util.ArrayList<String>();
    com.google.common.collect.ImmutableList list;
    com.google.common.collect.ImmutableList.Builder<Object> builder =
      com.google.common.collect.ImmutableList.builder();
    System.out.println(com.google.common.collect.ImmutableList.class);

    ImmutableList.builder();
    ImmutableList anotherList;
  }

  void wildcardImport() {
    java.util.List<String> myList =
      new java.util.ArrayList<String>();

    com.google.common.collect.ImmutableMap map;

    java.awt.image.ImageProducer x; // OK
    java.nio.charset.Charset.defaultCharset().name();
  }
}
;
