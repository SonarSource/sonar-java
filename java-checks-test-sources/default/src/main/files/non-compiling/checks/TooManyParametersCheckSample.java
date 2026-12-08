package checks;

class TooManyParametersExtended extends Unknown {

  TooManyParametersExtended(int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8) {

    super(p1, p2, p3, p4, p5, p6, p7, p8);
  }

  void foo(String p1, String p2, String p3, String p4, String p5, String p6, String p7, String p8) {}
}

class MethodsUsingUnknownAnnotation {
  @Unknown
  void foo(String p1, String p2, String p3, String p4, String p5, String p6, String p7, String p8) {}
}

@Unknown
class ClassWithUnkownAnnotation {
  ClassWithUnkownAnnotation(String p1, String p2, String p3, String p4, String p5, String p6, String p7, String p8) {}
}

@Unknown
class ClassWithUnkownAnnotationButMultipleConstructors {
  ClassWithUnkownAnnotationButMultipleConstructors(String p1, String p2, String p3, String p4, String p5, String p6, String p7, String p8) {}
  ClassWithUnkownAnnotationButMultipleConstructors(String p1, String p2, String p3, String p4, String p5, String p6, String p7, String p8, String p9) {}
}
