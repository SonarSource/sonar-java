package checks;

class SillyStringOperationsCheckSample {
  void f(String str, String other, int from, int to) {    
    
    "".contains("str");
    "".contains("");
    str.contains(str);
    str.contains(other);

    "".compareTo("str");
    "".compareTo("");
    str.compareTo(str);
    str.compareTo(other);

    "".compareToIgnoreCase("str");
    "".compareToIgnoreCase("");
    str.compareToIgnoreCase(str);
    str.compareToIgnoreCase(other);

    "".endsWith("str");
    "".endsWith("");
    str.endsWith(str);
    str.endsWith(other);

    "".indexOf("str");
    "".indexOf("");
    str.indexOf(str);
    str.indexOf(other);

    "".indexOf("str", from);
    "".indexOf("", from);
    str.indexOf(str, from);
    str.indexOf(other, from);

    "".lastIndexOf("str");
    "".lastIndexOf("");
    str.lastIndexOf(str);
    str.lastIndexOf(other);

    "".lastIndexOf("str", from);
    "".lastIndexOf("", from);
    str.lastIndexOf(str, from);
    str.lastIndexOf(other, from);

    "".matches("str");
    "".matches("");
    str.matches(str);
    str.matches(other);

    "".split("str");
    "".split("");
    str.split(str);
    str.split(other);

    "".startsWith("str");
    "".startsWith("");
    str.startsWith(str);
    str.startsWith(other);

    "".replaceFirst("str", "");
    "".replaceFirst("", "str");
    "".replaceFirst("str", "str");
    "".replaceFirst(other, other);
    "".replaceFirst("str", "");
    str.replaceFirst(str, "str");
    str.replaceFirst("str", "str");
    str.replaceFirst(other, other);

    "".substring(0);
    "".substring(from);
    "".substring("".length());
    "".substring(other.length());
    str.substring(0);
    str.substring(from);
    str.substring(str.length());
    str.substring(other.length());

    "".substring(0, "".length());
    "".substring(0, other.length());
    "".substring(1, to);
    "".substring("".length(), to);
    "".substring(from, "".length());
    str.substring(0, str.length());
    str.substring(0, other.length());
    str.substring(1, to);
    str.substring(str.length(), to);
    str.substring(from, str.length());
  }
}
