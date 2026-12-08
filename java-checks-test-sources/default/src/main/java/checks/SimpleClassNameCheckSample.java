package checks;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

class SimpleClass {
 
  void notWildcardImport() {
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

    List<String> myList2 =
      new ArrayList<String>();

    com.google.common.collect.ImmutableMap map;

    ImmutableMap.builder();

    java.awt.image.ImageProducer x; // OK
    java.nio.charset.Charset.defaultCharset().name();
    Charset.defaultCharset().name();
  }
}
;
