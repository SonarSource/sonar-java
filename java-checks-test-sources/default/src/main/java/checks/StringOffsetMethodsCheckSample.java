package checks;

class StringOffsetMethodsCheckSample {
  String field;
  void test(String str, char char1, int beginIndex, String str2) {
    str.substring(beginIndex).indexOf(char1);

    str.indexOf(char1, beginIndex);
    this.field.indexOf(char1);
    this.fun().indexOf(char1);

    str.substring(beginIndex).indexOf(str2);

    str.indexOf(str2, beginIndex);

    str.substring(beginIndex).lastIndexOf(char1);

    str.lastIndexOf(char1, beginIndex);

    str.substring(beginIndex).lastIndexOf(str2);

    str.lastIndexOf(str2, beginIndex);

    str.substring(beginIndex).startsWith(str2);

    str.startsWith(str2, beginIndex);
  }
  String fun()  {return "";}
}
