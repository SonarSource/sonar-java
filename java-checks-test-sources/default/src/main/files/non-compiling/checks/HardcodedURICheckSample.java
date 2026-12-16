package checks;

public class HardcodedURICheckSample {

  String path = "/home/path/to/my/file.txt"; // Noncompliant

  String unresolvedPath = unknownDirectory + "/" + "file.txt"; // Noncompliant {{Remove this hard-coded path-delimiter.}}

  String aVarPath = "/home/path/to/my/file.txt"; // FN, missing semantics
  @MyAnnotation(aVarPath = "")
  int x = 0;
}
