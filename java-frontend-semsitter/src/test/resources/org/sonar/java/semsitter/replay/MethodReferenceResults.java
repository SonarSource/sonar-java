import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

class MethodReferenceResults {
  List<String> boundToParameterizedVariable(List<String> names, Collection<Integer> indexes) {
    return indexes.stream().map(names::get).collect(Collectors.toList());
  }

  List<String> boundToClassLiteral(Collection<Object> values) {
    return values.stream().filter(String.class::isInstance).map(String.class::cast).collect(Collectors.toList());
  }

  List<Object> boundToWildcardReceiver(List<?> items, Collection<Integer> indexes) {
    return indexes.stream().map(items::get).collect(Collectors.toList());
  }
}
