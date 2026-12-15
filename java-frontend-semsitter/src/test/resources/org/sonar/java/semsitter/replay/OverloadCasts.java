public class OverloadCasts {
  static class Kid { }

  static class Marker extends Kid { }

  static class Node {
    public void insertBefore(Element kid, Object ref) { }

    protected void insertBefore(Kid kid, Object ref) { }
  }

  static class Element extends Node {
    public void insertBefore(Marker marker, Object ref) {
      this.insertBefore((Kid) marker, ref);
    }

    public void append(Marker marker, Object ref) {
      insertBefore((Kid) marker, ref);
    }

    void redundant(Marker marker, Node node) {
      node.insertBefore((Kid) marker, null);
    }
  }
}
