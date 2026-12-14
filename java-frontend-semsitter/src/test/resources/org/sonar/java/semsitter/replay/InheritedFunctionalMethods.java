public class InheritedFunctionalMethods {
  interface JsonWriter {
    StringBuilder getStringBuilder();
  }

  interface Event {
    String getName();
  }

  @FunctionalInterface
  interface TemplateResolver<V> {
    default boolean isResolvable(V value) {
      return true;
    }

    void resolve(V value, JsonWriter jsonWriter);

    default void resolve(V value, JsonWriter jsonWriter, boolean succeedingEntry) {
      resolve(value, jsonWriter);
    }
  }

  interface EventResolver extends TemplateResolver<Event> { }

  static final EventResolver INHERITED = (event, jsonWriter) -> {
    StringBuilder buffer = jsonWriter.getStringBuilder();
    String name = event.getName();
    buffer.append(name);
  };

  static final TemplateResolver<Event> DIRECT = (event, jsonWriter) -> {
    StringBuilder buffer = jsonWriter.getStringBuilder();
    String name = event.getName();
    buffer.append(name);
  };
}
