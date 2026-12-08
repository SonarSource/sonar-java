import java.util.Map;

abstract class Entry implements Map.Entry {}
class MyMap {
  interface Entry extends Map.Entry {}
  interface Unkonwn extends Unknown {}
}

interface Object {}
