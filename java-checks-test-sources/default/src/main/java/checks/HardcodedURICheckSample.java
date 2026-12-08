package checks;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;

class HardcodedURICheckSample {

  public static @interface MyAnnotation {
    String stuff() default "none";
    // we cannot name method path otherwise path is detected as an identifier used in annotation
    //, and it creates clashes (FN) with path variables or fields
    String path() default "/";
  }

  static final String PATH_WITH_EXPANSION_PATTERN = "/.*+\\.[a-z0-9]{2,4}$";
  static final String PATH_WITH_PATTERN_WITH_DOLLAR = "/.{2,4}$";
  static final String PATH_WITH_PATTERN_WITH_STAR = "/.*\\.[a-z0-9]";

  String fileName = "//my-network-drive/folder/file.txt";
  String[] stuffs = new String[1];

  @MyAnnotation(stuff = "yolo", path = "/{var}/bulu/stuff")
  void bar(String var) { }

  @MyAnnotation(stuff = "/{var}/bulu/stuff")
  void qix(String var) { }

  @MyAnnotation(path = "/{var}/bulu/stuff")
  void foo(String s, String var) throws URISyntaxException {
    new Object();

    new URI(s);
    new File(s);
    new File("", s);
    new File("", s + "/" + s);

    String path1 = "a" + "/" + "b";

    new URI("http:https");
    new URI("http://www.mywebsite.com");

    new File("/home/path/to/my/file.txt");

    new File(s, "~\\blah\\blah\\blah.txt");

    new File("/Folder/", s);


    String filename;
    String path = "/home/path/to/my/file.txt";

    String fileName = "\\\\blah\\blah\\";
    String fileNAME = s;
    String stuff = "/home/path/to/my/file.txt";
    this.fileName = "/home/path/to/my/file.txt";
    stuffs[0] = "/home/path/to/my/file.txt";

    fileNAME = s + "//" + s;
    fileNAME = s + "\\\\" + s;
    fileNAME = s + "hello" + s;
    fileNAME = "c:\\blah\\blah\\blah.txt";

    int fIleNaMe = 14 - 2;

    String v1 = s + "//" + s;
  }

  @interface MyAnnotation2 {
    String aVar() default "";
  }

  static final String relativePath1 = "/search";
  static final String relativePath2 = "/group/members";
  static final String longRelativePath = "/group/members/list.json";
  static final String urlPath = "https://www.mywebsite.com";
  final String staticIsMissingPath = "/search";
  static String finalIsMissingPath = "/search";

  static final String default_uri_path = "/a-great/path/for-this-example";
  String aVarPath = "/a-great/path/for-this-example";

  @MyAnnotation2(aVar = default_uri_path)
  void annotated(){}

  @MyAnnotation2()
  String endpoint_url_path = "/a-great/path/for-this-example";

  void reachFullCoverage(){
    int path = 0;
    path = 10;
  }

}
